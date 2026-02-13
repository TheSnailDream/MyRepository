package com.supermarketmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarketmaster.dto.SalesStatDTO;
import com.supermarketmaster.entity.*;
import com.supermarketmaster.mapper.OrderItemMapper;
import com.supermarketmaster.mapper.OrderMapper;
import com.supermarketmaster.service.*;
import com.supermarketmaster.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SalesStatServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements SalesStatService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @Override
    public List<SalesStatVO> getSalesTrend(SalesStatDTO dto) {
        // 设置默认时间范围
        if (dto.getStartDate() == null) {
            dto.setStartDate(DateUtils.addMonths(new Date(), -1));
        }
        if (dto.getEndDate() == null) {
            dto.setEndDate(new Date());
        }

        // 根据统计类型查询
        String statType = StringUtils.hasText(dto.getStatType()) ? dto.getStatType() : "day";

        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("create_time", dto.getStartDate());
        queryWrapper.le("create_time", dto.getEndDate());
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByAsc("create_time");

        List<Order> orders = orderMapper.selectList(queryWrapper);

        // 按时间分组统计
        Map<String, SalesStatVO> statMap = new TreeMap<>();
        SimpleDateFormat sdf;

        switch (statType) {
            case "year":
                sdf = new SimpleDateFormat("yyyy");
                break;
            case "month":
                sdf = new SimpleDateFormat("yyyy-MM");
                break;
            case "week":
                sdf = new SimpleDateFormat("yyyy-w");
                break;
            default:
                sdf = new SimpleDateFormat("yyyy-MM-dd");
        }

        // 初始化时间范围内的所有周期
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dto.getStartDate());
        Date endDate = dto.getEndDate();

        while (!calendar.getTime().after(endDate)) {
            String period = sdf.format(calendar.getTime());
            if (!statMap.containsKey(period)) {
                SalesStatVO vo = new SalesStatVO();
                vo.setTimePeriod(period);
                vo.setDate(calendar.getTime());
                vo.setOrderCount(0);
                vo.setGoodsCount(0);
                vo.setTotalAmount(BigDecimal.ZERO);
                vo.setTotalProfit(BigDecimal.ZERO);
                statMap.put(period, vo);
            }

            switch (statType) {
                case "year":
                    calendar.add(Calendar.YEAR, 1);
                    break;
                case "month":
                    calendar.add(Calendar.MONTH, 1);
                    break;
                case "week":
                    calendar.add(Calendar.WEEK_OF_YEAR, 1);
                    break;
                default:
                    calendar.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        // 统计订单数据
        for (Order order : orders) {
            String period = sdf.format(order.getCreateTime());
            SalesStatVO vo = statMap.get(period);
            if (vo != null) {
                vo.setOrderCount(vo.getOrderCount() + 1);
                vo.setTotalAmount(vo.getTotalAmount().add(order.getPayAmount()));

                // 查询订单明细计算利润
                List<OrderItem> items = getOrderItemsByOrderId(order.getId());
                int goodsCount = items.stream().mapToInt(OrderItem::getQuantity).sum();
                BigDecimal profit = calculateProfit(items);

                vo.setGoodsCount(vo.getGoodsCount() + goodsCount);
                vo.setTotalProfit(vo.getTotalProfit().add(profit));
            }
        }

        // 计算平均订单金额和同比环比
        List<SalesStatVO> result = new ArrayList<>(statMap.values());
        calculateComparisonData(result, statType);

        return result;
    }

    @Override
    public Map<String, Object> getSalesOverview(SalesStatDTO dto) {
        Map<String, Object> result = new HashMap<>();

        // 设置默认时间范围（最近30天）
        if (dto.getStartDate() == null) {
            dto.setStartDate(DateUtils.addDays(new Date(), -30));
        }
        if (dto.getEndDate() == null) {
            dto.setEndDate(new Date());
        }

        // 查询订单数据
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("create_time", dto.getStartDate());
        queryWrapper.le("create_time", dto.getEndDate());
        queryWrapper.eq("status", 1);
        queryWrapper.eq("deleted", 0);

        List<Order> orders = orderMapper.selectList(queryWrapper);

        // 基础统计
        int orderCount = orders.size();
        BigDecimal totalAmount = orders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 统计商品数量和利润
        int totalGoodsCount = 0;
        BigDecimal totalProfit = BigDecimal.ZERO;

        for (Order order : orders) {
            List<OrderItem> items = getOrderItemsByOrderId(order.getId());
            totalGoodsCount += items.stream().mapToInt(OrderItem::getQuantity).sum();
            totalProfit = totalProfit.add(calculateProfit(items));
        }

        // 平均订单金额
        BigDecimal avgOrderAmount = orderCount > 0 ?
                totalAmount.divide(BigDecimal.valueOf(orderCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        // 计算同比环比
        Date lastPeriodStart = DateUtils.addDays(dto.getStartDate(), -30);
        Date lastPeriodEnd = DateUtils.addDays(dto.getEndDate(), -30);

        QueryWrapper<Order> lastPeriodQuery = new QueryWrapper<>();
        lastPeriodQuery.ge("create_time", lastPeriodStart);
        lastPeriodQuery.le("create_time", lastPeriodEnd);
        lastPeriodQuery.eq("status", 1);
        lastPeriodQuery.eq("deleted", 0);

        Long lastOrderCount = orderMapper.selectCount(lastPeriodQuery);
        BigDecimal lastTotalAmount = orderMapper.selectList(lastPeriodQuery).stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal orderGrowth = calculateGrowthRate(orderCount, lastOrderCount);
        BigDecimal amountGrowth = calculateGrowthRate(totalAmount, lastTotalAmount);

        result.put("orderCount", orderCount);
        result.put("totalAmount", totalAmount);
        result.put("totalGoodsCount", totalGoodsCount);
        result.put("totalProfit", totalProfit);
        result.put("avgOrderAmount", avgOrderAmount);
        result.put("profitRate", totalAmount.compareTo(BigDecimal.ZERO) > 0 ?
                totalProfit.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO);
        result.put("orderGrowth", orderGrowth);
        result.put("amountGrowth", amountGrowth);
        result.put("startDate", dto.getStartDate());
        result.put("endDate", dto.getEndDate());

        return result;
    }

    @Override
    public Page<GoodsSalesRankVO> getGoodsSalesRank(Page<?> page, SalesStatDTO dto) {
        // 查询订单数据
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        if (dto.getStartDate() != null) {
            orderQuery.ge("create_time", dto.getStartDate());
        }
        if (dto.getEndDate() != null) {
            orderQuery.le("create_time", dto.getEndDate());
        }
        orderQuery.eq("status", 1);
        orderQuery.eq("deleted", 0);

        List<Integer> orderIds = orderMapper.selectList(orderQuery).stream()
                .map(Order::getId)
                .collect(Collectors.toList());

        if (orderIds.isEmpty()) {
            return new Page<>();
        }

        // 查询订单明细并按商品分组统计
        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.in("order_id", orderIds);
        List<OrderItem> orderItems = list(itemQuery);

        // 按商品分组统计
        Map<Integer, GoodsSalesRankVO> rankMap = new HashMap<>();
        for (OrderItem item : orderItems) {
            Goods goods = goodsService.getById(item.getGoodsId());
            if (goods == null || goods.getDeleted() == 1) {
                continue;
            }

            GoodsSalesRankVO rank = rankMap.computeIfAbsent(item.getGoodsId(), k -> {
                GoodsSalesRankVO vo = new GoodsSalesRankVO();
                vo.setGoodsId(goods.getId());
                vo.setGoodsName(goods.getName());
                vo.setBarcode(goods.getBarcode());

                Category category = categoryService.getById(goods.getCategoryId());
                vo.setCategoryName(category != null ? category.getName() : "未分类");

                vo.setSalesCount(0);
                vo.setSalesAmount(BigDecimal.ZERO);
                vo.setProfit(BigDecimal.ZERO);
                return vo;
            });

            rank.setSalesCount(rank.getSalesCount() + item.getQuantity());
            BigDecimal itemAmount = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            rank.setSalesAmount(rank.getSalesAmount().add(itemAmount));

            // 计算利润
            BigDecimal costPrice = goods.getPurchasePrice() != null ?
                    goods.getPurchasePrice() : BigDecimal.ZERO;
            BigDecimal profitPerItem = item.getPrice().subtract(costPrice);
            BigDecimal itemProfit = profitPerItem.multiply(BigDecimal.valueOf(item.getQuantity()));
            rank.setProfit(rank.getProfit().add(itemProfit));
        }

        // 转换为列表并计算利润率
        List<GoodsSalesRankVO> rankList = new ArrayList<>(rankMap.values());
        for (GoodsSalesRankVO rank : rankList) {
            if (rank.getSalesAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal profitRate = rank.getProfit()
                        .divide(rank.getSalesAmount(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                rank.setProfitRate(profitRate);
            }
        }

        // 排序
        String orderBy = StringUtils.hasText(dto.getOrderBy()) ? dto.getOrderBy() : "salesCount";
        boolean asc = Boolean.TRUE.equals(dto.getAsc());

        rankList.sort((a, b) -> {
            int result = 0;
            switch (orderBy) {
                case "salesAmount":
                    result = b.getSalesAmount().compareTo(a.getSalesAmount());
                    break;
                case "profit":
                    result = b.getProfit().compareTo(a.getProfit());
                    break;
                case "profitRate":
                    result = b.getProfitRate().compareTo(a.getProfitRate());
                    break;
                default: // salesCount
                    result = b.getSalesCount() - a.getSalesCount();
            }
            return asc ? -result : result;
        });

        // 设置排名
        for (int i = 0; i < rankList.size(); i++) {
            rankList.get(i).setRank(i + 1);
        }

        // 分页处理
        int pageSize = (int) page.getSize();
        int pageNum = (int) page.getCurrent();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, rankList.size());

        Page<GoodsSalesRankVO> resultPage = new Page<>();
        resultPage.setCurrent(pageNum);
        resultPage.setSize(pageSize);
        resultPage.setTotal(rankList.size());
        resultPage.setRecords(rankList.subList(start, end));

        return resultPage;
    }

    @Override
    public List<CategorySalesStatVO> getCategorySalesStat(SalesStatDTO dto) {
        // 查询所有分类
        List<Category> categories = categoryService.list();
        Map<Integer, CategorySalesStatVO> statMap = new HashMap<>();

        for (Category category : categories) {
            CategorySalesStatVO vo = new CategorySalesStatVO();
            vo.setCategoryId(category.getId());
            vo.setCategoryName(category.getName());
            vo.setGoodsCount(0);
            vo.setSalesCount(0);
            vo.setSalesAmount(BigDecimal.ZERO);
            vo.setProfit(BigDecimal.ZERO);
            statMap.put(category.getId(), vo);
        }

        // 查询订单数据
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        if (dto.getStartDate() != null) {
            orderQuery.ge("create_time", dto.getStartDate());
        }
        if (dto.getEndDate() != null) {
            orderQuery.le("create_time", dto.getEndDate());
        }
        orderQuery.eq("status", 1);
        orderQuery.eq("deleted", 0);

        List<Integer> orderIds = orderMapper.selectList(orderQuery).stream()
                .map(Order::getId)
                .collect(Collectors.toList());

        if (orderIds.isEmpty()) {
            return new ArrayList<>(statMap.values());
        }

        // 统计商品销售数据
        QueryWrapper<OrderItem> itemQuery = new QueryWrapper<>();
        itemQuery.in("order_id", orderIds);
        List<OrderItem> orderItems = list(itemQuery);

        for (OrderItem item : orderItems) {
            Goods goods = goodsService.getById(item.getGoodsId());
            if (goods == null || goods.getDeleted() == 1) {
                continue;
            }

            CategorySalesStatVO vo = statMap.get(goods.getCategoryId());
            if (vo != null) {
                vo.setSalesCount(vo.getSalesCount() + item.getQuantity());
                BigDecimal itemAmount = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                vo.setSalesAmount(vo.getSalesAmount().add(itemAmount));

                // 计算利润
                BigDecimal costPrice = goods.getPurchasePrice() != null ?
                        goods.getPurchasePrice() : BigDecimal.ZERO;
                BigDecimal profitPerItem = item.getPrice().subtract(costPrice);
                BigDecimal itemProfit = profitPerItem.multiply(BigDecimal.valueOf(item.getQuantity()));
                vo.setProfit(vo.getProfit().add(itemProfit));
            }
        }

        // 统计各分类商品数量
        QueryWrapper<Goods> goodsQuery = new QueryWrapper<>();
        goodsQuery.eq("deleted", 0);
        goodsQuery.eq("status", 1);
        List<Goods> allGoods = goodsService.list(goodsQuery);

        for (Goods goods : allGoods) {
            CategorySalesStatVO vo = statMap.get(goods.getCategoryId());
            if (vo != null) {
                vo.setGoodsCount(vo.getGoodsCount() + 1);
            }
        }

        // 计算总销售额和占比
        BigDecimal totalSalesAmount = statMap.values().stream()
                .map(CategorySalesStatVO::getSalesAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CategorySalesStatVO> result = new ArrayList<>(statMap.values());
        for (CategorySalesStatVO vo : result) {
            if (totalSalesAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal proportion = vo.getSalesAmount()
                        .divide(totalSalesAmount, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                vo.setProportion(proportion);
            }
        }

        // 按销售额排序
        result.sort((a, b) -> b.getSalesAmount().compareTo(a.getSalesAmount()));

        return result;
    }

    @Override
    public List<Map<String, Object>> getSalesByHour(SalesStatDTO dto) {
        return null;
    }

    @Override
    public List<Map<String, Object>> getSalesByCashier(SalesStatDTO dto) {
        return null;
    }

    @Override
    public Map<String, Object> getDailySalesReport(Date date) {
        return null;
    }

    @Override
    public Map<String, Object> getMonthlySalesReport(Date date) {
        return null;
    }

    @Override
    public Map<String, Object> getYearlySalesReport(Date date) {
        return null;
    }

    @Override
    public List<GoodsSalesRankVO> getTopNSalesGoods(Integer n, SalesStatDTO dto) {
        return null;
    }

    @Override
    public Map<String, Object> getProfitAnalysis(SalesStatDTO dto) {
        return null;
    }

    // 其他方法实现...

    private List<OrderItem> getOrderItemsByOrderId(Integer orderId) {
        QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        return list(queryWrapper);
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

    private void calculateComparisonData(List<SalesStatVO> statList, String statType) {
        for (int i = 0; i < statList.size(); i++) {
            SalesStatVO current = statList.get(i);

            // 计算平均订单金额
            if (current.getOrderCount() > 0) {
                BigDecimal avgAmount = current.getTotalAmount()
                        .divide(BigDecimal.valueOf(current.getOrderCount()), 2, RoundingMode.HALF_UP);
                current.setAvgOrderAmount(avgAmount);
            }

            // 计算同比环比
            if (i > 0) {
                SalesStatVO previous = statList.get(i - 1);
                current.setMonthOverMonth(calculateGrowthRate(
                        current.getTotalAmount(),
                        previous.getTotalAmount()
                ));
            }

            // 计算同比（需要查找去年同期数据）
            if ("month".equals(statType) || "year".equals(statType)) {
                // 这里简化处理，实际需要查询去年同期数据
                current.setYearOverYear(BigDecimal.ZERO);
            }
        }
    }

    private BigDecimal calculateGrowthRate(Number current, Number previous) {
        if (previous == null || previous.doubleValue() == 0) {
            return BigDecimal.ZERO;
        }

        double currentValue = current.doubleValue();
        double previousValue = previous.doubleValue();
        double growth = ((currentValue - previousValue) / previousValue) * 100;

        return BigDecimal.valueOf(growth).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateGrowthRate(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal growth = current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        return growth.setScale(2, RoundingMode.HALF_UP);
    }
}
