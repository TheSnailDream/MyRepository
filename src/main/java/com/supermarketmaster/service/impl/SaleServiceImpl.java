package com.supermarketmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarketmaster.common.BusinessException;
import com.supermarketmaster.dto.RefundDTO;
import com.supermarketmaster.dto.SaleDTO;
import com.supermarketmaster.dto.SaleQueryDTO;
import com.supermarketmaster.entity.*;
import com.supermarketmaster.mapper.OrderItemMapper;
import com.supermarketmaster.mapper.OrderMapper;
import com.supermarketmaster.service.*;
import com.supermarketmaster.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SaleServiceImpl extends ServiceImpl<OrderMapper, Order> implements SaleService {

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private InventoryAnalysisService inventoryAnalysisService;

    @Autowired
    private InventoryOperationService inventoryOperationService;

    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createSale(SaleDTO saleDTO, Integer operatorId) {
        log.info("创建销售订单，操作员ID: {}", operatorId);

        // 1. 验证商品和库存
        List<SaleDTO.SaleItemDTO> items = saleDTO.getItems();
        if (CollectionUtils.isEmpty(items)) {
            throw new BusinessException("商品列表不能为空");
        }

        // 验证商品库存并计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (SaleDTO.SaleItemDTO itemDTO : items) {
            // 获取商品信息
            Goods goods = goodsService.getById(itemDTO.getGoodsId());
            if (goods == null || goods.getDeleted() == 1) {
                throw new BusinessException("商品不存在或已删除，商品ID: " + itemDTO.getGoodsId());
            }

            if (goods.getStatus() == 0) {
                throw new BusinessException("商品已下架，商品名称: " + goods.getName());
            }

            // 验证库存
            if (goods.getStock() < itemDTO.getQuantity()) {
                throw new BusinessException("库存不足，商品: " + goods.getName() +
                        "，库存: " + goods.getStock() + "，需求: " + itemDTO.getQuantity());
            }

            // 获取商品价格（如果前端提供了价格则使用，否则使用商品售价）
            BigDecimal price = itemDTO.getPrice() != null ? itemDTO.getPrice() : goods.getSellingPrice();
            if (price == null) {
                throw new BusinessException("商品价格不能为空，商品: " + goods.getName());
            }

            // 计算商品总价
            BigDecimal itemTotal = price.multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            // 创建订单明细
            OrderItem orderItem = new OrderItem();
            orderItem.setGoodsId(goods.getId());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setPrice(price);
            orderItem.setTotalPrice(itemTotal);

            orderItems.add(orderItem);
        }

        // 2. 计算实付金额
        BigDecimal discountAmount = saleDTO.getDiscountAmount() != null ?
                saleDTO.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal payAmount = totalAmount.subtract(discountAmount);

        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("实付金额不能小于0");
        }

        // 3. 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        order.setPayMethod(saleDTO.getPayMethod());
        order.setCustomerName(saleDTO.getCustomerName());
        order.setCustomerPhone(saleDTO.getCustomerPhone());
        order.setOperatorId(operatorId);
        order.setStatus((byte) 1); // 正常订单
        order.setRemark(saleDTO.getRemark());

        // 保存订单
        boolean orderSaved = save(order);
        if (!orderSaved) {
            throw new BusinessException("保存订单失败");
        }

        // 4. 保存订单明细并扣减库存
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());

            // 保存订单明细
            boolean itemSaved = orderItemMapper.insert(orderItem) > 0;
            if (!itemSaved) {
                throw new BusinessException("保存订单明细失败");
            }

            // 扣减库存
            boolean stockUpdated = goodsService.lambdaUpdate()
                    .eq(Goods::getId, orderItem.getGoodsId())
                    .setSql("stock = stock - " + orderItem.getQuantity())
                    .update();

            if (!stockUpdated) {
                throw new BusinessException("扣减库存失败，商品ID: " + orderItem.getGoodsId());
            }

            // 记录库存操作
            createInventoryOperation(orderItem, operatorId);
        }

        log.info("销售订单创建成功，订单号: {}", order.getOrderNo());
        return order;
    }

    @Override
    public Page<SaleVO> getSalePage(Page<Order> page, SaleQueryDTO queryDTO) {
        QueryWrapper<Order> queryWrapper = buildQueryWrapper(queryDTO);

        Page<Order> orderPage = page(page, queryWrapper);

        // 转换为VO
        Page<SaleVO> voPage = new Page<>();
        BeanUtils.copyProperties(orderPage, voPage);

        List<SaleVO> voList = orderPage.getRecords().stream()
                .map(this::convertToSaleVO)
                .collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }


    @Override
    public SaleVO getSaleDetail(Integer orderId) {
        Order order = getById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }

        return convertToSaleVO(order);
    }

    @Override
    public SaleVO getSaleByOrderNo(String orderNo) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_no", orderNo);
        queryWrapper.eq("deleted", 0);

        Order order = getOne(queryWrapper);
        if (order == null) {
            throw new BusinessException("订单不存在，订单号: " + orderNo);
        }

        return convertToSaleVO(order);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean processRefund(RefundDTO refundDTO, Integer operatorId) {
        log.info("处理退货，订单ID: {}，操作员ID: {}", refundDTO.getOrderId(), operatorId);

        // 1. 验证订单
        Order order = getById(refundDTO.getOrderId());
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() == 0) {
            throw new BusinessException("订单已退货，不能重复退货");
        }

        // 2. 验证退货商品
        List<RefundDTO.RefundItemDTO> refundItems = refundDTO.getItems();
        if (CollectionUtils.isEmpty(refundItems)) {
            throw new BusinessException("退货商品不能为空");
        }

        // 查询原订单明细
        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.eq("order_id", order.getId());
        List<OrderItem> originalItems = orderItemMapper.selectList(itemQuery);

        Map<Integer, OrderItem> originalItemMap = originalItems.stream()
                .collect(Collectors.toMap(OrderItem::getGoodsId, item -> item));

        // 3. 验证退货数量和价格
        BigDecimal refundAmount = BigDecimal.ZERO;

        for (RefundDTO.RefundItemDTO refundItem : refundItems) {
            OrderItem originalItem = originalItemMap.get(refundItem.getGoodsId());
            if (originalItem == null) {
                throw new BusinessException("退货商品不属于该订单，商品ID: " + refundItem.getGoodsId());
            }

            if (refundItem.getQuantity() > originalItem.getQuantity()) {
                throw new BusinessException("退货数量不能超过购买数量，商品ID: " + refundItem.getGoodsId());
            }

            // 验证退货价格（不能高于原价）
            if (refundItem.getPrice().compareTo(originalItem.getPrice()) > 0) {
                throw new BusinessException("退货价格不能高于原价，商品ID: " + refundItem.getGoodsId());
            }

            // 计算退货金额
            BigDecimal itemRefundAmount = refundItem.getPrice()
                    .multiply(BigDecimal.valueOf(refundItem.getQuantity()));
            refundAmount = refundAmount.add(itemRefundAmount);

            // 恢复库存
            Goods goods = goodsService.getById(refundItem.getGoodsId());
            if (goods != null) {
                boolean stockUpdated = goodsService.lambdaUpdate()
                        .eq(Goods::getId, refundItem.getGoodsId())
                        .setSql("stock = stock + " + refundItem.getQuantity())
                        .update();

                if (!stockUpdated) {
                    throw new BusinessException("恢复库存失败，商品ID: " + refundItem.getGoodsId());
                }

                // 记录库存操作（退货入库）
                createRefundInventoryOperation(refundItem, goods, operatorId);
            }
        }

        // 4. 更新订单状态和退款金额
        order.setStatus((byte) 0); // 已退货
        order.setRemark(order.getRemark() + " | 退货原因: " + refundDTO.getReason() +
                " | 退货备注: " + refundDTO.getRemark());

        boolean orderUpdated = updateById(order);
        if (!orderUpdated) {
            throw new BusinessException("更新订单状态失败");
        }

        log.info("退货处理成功，订单ID: {}，退款金额: {}", refundDTO.getOrderId(), refundAmount);
        return true;
    }

    @Override
    public DailySalesSummaryVO getTodaySalesSummary() {
        return getDailySalesSummary(LocalDate.now());
    }

    @Override
    public DailySalesSummaryVO getDailySalesSummary(LocalDate date) {
        DailySalesSummaryVO summary = new DailySalesSummaryVO();
        summary.setDate(date);

        // 设置查询时间范围
        LocalDateTime startDateTime = date.atStartOfDay();
        LocalDateTime endDateTime = date.plusDays(1).atStartOfDay();

        // 查询当日订单
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("create_time", startDateTime);
        queryWrapper.lt("create_time", endDateTime);
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);

        List<Order> orders = list(queryWrapper);

        // 统计基础数据
        int orderCount = orders.size();
        BigDecimal totalAmount = orders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 统计商品数量和利润
        int goodsCount = 0;
        BigDecimal totalProfit = BigDecimal.ZERO;

        for (Order order : orders) {
            List<OrderItem> items = getOrderItemsByOrderId(order.getId());
            goodsCount += items.stream().mapToInt(OrderItem::getQuantity).sum();
            totalProfit = totalProfit.add(calculateProfit(items));
        }

        // 统计支付方式
        Map<String, BigDecimal> paymentStats = getPaymentMethodStats(startDateTime, endDateTime);

        // 计算平均订单金额
        BigDecimal avgOrderAmount = orderCount > 0 ?
                totalAmount.divide(BigDecimal.valueOf(orderCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        // 设置结果
        summary.setOrderCount(orderCount);
        summary.setGoodsCount(goodsCount);
        summary.setTotalAmount(totalAmount);
        summary.setTotalProfit(totalProfit);
        summary.setAvgOrderAmount(avgOrderAmount);
        summary.setCashAmount(paymentStats.getOrDefault("cash", BigDecimal.ZERO));
        summary.setWechatAmount(paymentStats.getOrDefault("wechat", BigDecimal.ZERO));
        summary.setAlipayAmount(paymentStats.getOrDefault("alipay", BigDecimal.ZERO));
        summary.setCardAmount(paymentStats.getOrDefault("card", BigDecimal.ZERO));

        return summary;
    }

    @Override
    public List<DailySalesSummaryVO> getSalesTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 7; // 默认近7天
        }

        List<DailySalesSummaryVO> trend = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            DailySalesSummaryVO dailySummary = getDailySalesSummary(date);
            trend.add(dailySummary);
        }

        return trend;
    }

    @Override
    public List<SaleItemVO> getHotGoods(String period) {
        LocalDateTime endDateTime = LocalDateTime.now();
        LocalDateTime startDateTime;

        switch (period) {
            case "week":
                startDateTime = endDateTime.minusWeeks(1);
                break;
            case "month":
                startDateTime = endDateTime.minusMonths(1);
                break;
            default: // today
                startDateTime = LocalDate.now().atStartOfDay();
        }

        // 查询销售明细
        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.select("goods_id", "SUM(quantity) as total_quantity", "SUM(total_price) as total_amount");
        itemQuery.in("order_id", getOrderIdsInPeriod(startDateTime, endDateTime));
        itemQuery.groupBy("goods_id");
        itemQuery.orderByDesc("total_quantity");
        itemQuery.last("LIMIT 10");

        List<Map<String, Object>> hotGoodsData = orderItemMapper.selectMaps(itemQuery);

        List<SaleItemVO> hotGoods = new ArrayList<>();

        for (Map<String, Object> data : hotGoodsData) {
            Integer goodsId = ((Number) data.get("goods_id")).intValue();
            Integer totalQuantity = ((Number) data.get("total_quantity")).intValue();
            BigDecimal totalAmount = data.get("total_amount") != null ?
                    (BigDecimal) data.get("total_amount") : BigDecimal.ZERO;

            Goods goods = goodsService.getById(goodsId);
            if (goods == null) {
                continue;
            }

            SaleItemVO vo = new SaleItemVO();
            vo.setGoodsId(goodsId);
            vo.setGoodsName(goods.getName());
            vo.setBarcode(goods.getBarcode());
            vo.setSpec(goods.getSpec());
            vo.setUnit(goods.getUnit());
            vo.setQuantity(totalQuantity);
            vo.setTotalPrice(totalAmount);

            // 计算平均价格
            if (totalQuantity > 0) {
                BigDecimal avgPrice = totalAmount.divide(BigDecimal.valueOf(totalQuantity), 2, RoundingMode.HALF_UP);
                vo.setPrice(avgPrice);
            }

            hotGoods.add(vo);
        }

        return hotGoods;
    }

    @Override
    public List<CashierPerformanceVO> getCashierPerformance(LocalDate date) {
        List<CashierPerformanceVO> performanceList = new ArrayList<>();

        // 设置查询时间范围
        LocalDateTime startDateTime = date.atStartOfDay();
        LocalDateTime endDateTime = date.plusDays(1).atStartOfDay();

        // 查询当日订单
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("create_time", startDateTime);
        queryWrapper.lt("create_time", endDateTime);
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);
        queryWrapper.isNotNull("operator_id");

        List<Order> orders = list(queryWrapper);

        // 按收银员分组统计
        Map<Integer, List<Order>> ordersByOperator = orders.stream()
                .collect(Collectors.groupingBy(Order::getOperatorId));

        for (Map.Entry<Integer, List<Order>> entry : ordersByOperator.entrySet()) {
            Integer operatorId = entry.getKey();
            List<Order> operatorOrders = entry.getValue();

            int orderCount = operatorOrders.size();
            BigDecimal totalAmount = operatorOrders.stream()
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal avgOrderAmount = orderCount > 0 ?
                    totalAmount.divide(BigDecimal.valueOf(orderCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            // 获取收银员信息
            User operator = userService.getById(operatorId);
            String operatorName = operator != null ? operator.getRealName() : "未知";

            CashierPerformanceVO performance = new CashierPerformanceVO();
            performance.setOperatorId(operatorId);
            performance.setOperatorName(operatorName);
            performance.setOrderCount(orderCount);
            performance.setTotalAmount(totalAmount);
            performance.setAvgOrderAmount(avgOrderAmount);
            performance.setDate(date);

            performanceList.add(performance);
        }

        // 按销售额排序
        performanceList.sort((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()));

        return performanceList;
    }

    @Override
    public Map<String, BigDecimal> getPaymentMethodStats(LocalDateTime start, LocalDateTime end) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("pay_method", "SUM(pay_amount) as total_amount");
        queryWrapper.ge("create_time", start);
        queryWrapper.lt("create_time", end);
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);
        queryWrapper.groupBy("pay_method");

        List<Map<String, Object>> statsData = listMaps(queryWrapper);

        Map<String, BigDecimal> stats = new HashMap<>();
        stats.put("cash", BigDecimal.ZERO);
        stats.put("wechat", BigDecimal.ZERO);
        stats.put("alipay", BigDecimal.ZERO);
        stats.put("card", BigDecimal.ZERO);

        for (Map<String, Object> data : statsData) {
            String payMethod = (String) data.get("pay_method");
            BigDecimal totalAmount = data.get("total_amount") != null ?
                    (BigDecimal) data.get("total_amount") : BigDecimal.ZERO;

            if (payMethod != null) {
                stats.put(payMethod, totalAmount);
            }
        }

        return stats;
    }

    @Override
    public String generateOrderNo() {
        // 格式：年月日时分秒 + 3位随机数
        String timestamp = LocalDateTime.now().format(ORDER_NO_FORMATTER);
        String random = String.format("%03d", new Random().nextInt(1000));
        return timestamp + random;
    }

    // =============== 私有辅助方法 ===============

    private QueryWrapper<Order> buildQueryWrapper(SaleQueryDTO queryDTO) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(queryDTO.getOrderNo())) {
            queryWrapper.like("order_no", queryDTO.getOrderNo());
        }

        if (StringUtils.hasText(queryDTO.getCustomerName())) {
            queryWrapper.like("customer_name", queryDTO.getCustomerName());
        }

        if (StringUtils.hasText(queryDTO.getCustomerPhone())) {
            queryWrapper.like("customer_phone", queryDTO.getCustomerPhone());
        }

        if (StringUtils.hasText(queryDTO.getPayMethod())) {
            queryWrapper.eq("pay_method", queryDTO.getPayMethod());
        }

        if (queryDTO.getStatus() != null) {
            queryWrapper.eq("status", queryDTO.getStatus());
        }

        if (queryDTO.getStartDate() != null) {
            queryWrapper.ge("create_time", queryDTO.getStartDate());
        }

        if (queryDTO.getEndDate() != null) {
            queryWrapper.le("create_time", queryDTO.getEndDate());
        }

        if (queryDTO.getOperatorId() != null) {
            queryWrapper.eq("operator_id", queryDTO.getOperatorId());
        }

        queryWrapper.eq("deleted", 0);

        // 排序
        if (StringUtils.hasText(queryDTO.getOrderBy())) {
            queryWrapper.orderBy(true, Boolean.TRUE.equals(queryDTO.getAsc()),
                    queryDTO.getOrderBy());
        } else {
            queryWrapper.orderByDesc("create_time");
        }

        return queryWrapper;
    }

    private SaleVO convertToSaleVO(Order order) {
        SaleVO vo = new SaleVO();
        BeanUtils.copyProperties(order, vo);

        // 设置支付方式名称
        vo.setPayMethodName(getPayMethodName(order.getPayMethod()));

        // 设置状态描述
        vo.setStatusDesc(order.getStatus() == 1 ? "正常" : "已退货");

        // 设置操作员姓名
        if (order.getOperatorId() != null) {
            User operator = userService.getById(order.getOperatorId());
            vo.setOperatorName(operator != null ? operator.getRealName() : "未知");
        }

        // 获取订单明细
        List<OrderItem> orderItems = getOrderItemsByOrderId(order.getId());
        List<SaleItemVO> itemVOs = orderItems.stream()
                .map(this::convertToSaleItemVO)
                .collect(Collectors.toList());

        vo.setItems(itemVOs);

        return vo;
    }

    private SaleItemVO convertToSaleItemVO(OrderItem orderItem) {
        SaleItemVO vo = new SaleItemVO();
        BeanUtils.copyProperties(orderItem, vo);

        // 获取商品信息
        Goods goods = goodsService.getById(orderItem.getGoodsId());
        if (goods != null) {
            vo.setGoodsName(goods.getName());
            vo.setBarcode(goods.getBarcode());
            vo.setSpec(goods.getSpec());
            vo.setUnit(goods.getUnit());
            vo.setPurchasePrice(goods.getPurchasePrice());

            // 计算利润
            if (goods.getPurchasePrice() != null) {
                BigDecimal profitPerItem = orderItem.getPrice().subtract(goods.getPurchasePrice());
                BigDecimal totalProfit = profitPerItem.multiply(BigDecimal.valueOf(orderItem.getQuantity()));
                vo.setProfit(totalProfit);
            }
        }

        return vo;
    }

    private List<OrderItem> getOrderItemsByOrderId(Integer orderId) {
        QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        return orderItemMapper.selectList(queryWrapper);
    }

    private BigDecimal calculateProfit(List<OrderItem> items) {
        BigDecimal profit = BigDecimal.ZERO;

        for (OrderItem item : items) {
            Goods goods = goodsService.getById(item.getGoodsId());
            if (goods != null && goods.getPurchasePrice() != null) {
                BigDecimal itemProfit = item.getPrice().subtract(goods.getPurchasePrice())
                        .multiply(BigDecimal.valueOf(item.getQuantity()));
                profit = profit.add(itemProfit);
            }
        }

        return profit;
    }

    private List<Integer> getOrderIdsInPeriod(LocalDateTime start, LocalDateTime end) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id");
        queryWrapper.ge("create_time", start);
        queryWrapper.lt("create_time", end);
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);

        return list(queryWrapper).stream()
                .map(Order::getId)
                .collect(Collectors.toList());
    }

    private void createInventoryOperation(OrderItem orderItem, Integer operatorId) {
        try {
            Goods goods = goodsService.getById(orderItem.getGoodsId());
            if (goods == null) {
                return;
            }

            InventoryOperation operation = new InventoryOperation();
            operation.setGoodsId(goods.getId());
            operation.setOperationType("OUT"); // 出库
            operation.setQuantity(-orderItem.getQuantity()); // 负数表示出库
            operation.setBeforeStock(goods.getStock() + orderItem.getQuantity()); // 操作前库存
            operation.setAfterStock(goods.getStock()); // 操作后库存
            operation.setOperatorId(operatorId);
            operation.setRemark("销售出库，订单号: " + getById(orderItem.getOrderId()).getOrderNo());

            inventoryOperationService.save(operation);        } catch (Exception e) {
            log.error("记录库存操作失败，商品ID: {}", orderItem.getGoodsId(), e);
        }
    }

    private void createRefundInventoryOperation(RefundDTO.RefundItemDTO refundItem, Goods goods, Integer operatorId) {
        try {
            InventoryOperation operation = new InventoryOperation();
            operation.setGoodsId(goods.getId());
            operation.setOperationType("IN"); // 入库（退货）
            operation.setQuantity(refundItem.getQuantity()); // 正数表示入库
            operation.setBeforeStock(goods.getStock() - refundItem.getQuantity()); // 操作前库存
            operation.setAfterStock(goods.getStock()); // 操作后库存
            operation.setOperatorId(operatorId);
            operation.setRemark("退货入库");

            inventoryOperationService.save(operation);        } catch (Exception e) {
            log.error("记录退货库存操作失败，商品ID: {}", refundItem.getGoodsId(), e);
        }
    }

    private String getPayMethodName(String payMethod) {
        if (payMethod == null) {
            return "未知";
        }

        switch (payMethod) {
            case "cash":
                return "现金";
            case "wechat":
                return "微信支付";
            case "alipay":
                return "支付宝";
            case "card":
                return "银行卡";
            default:
                return "其他";
        }
    }
}