package com.supermarketmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarketmaster.entity.Category;
import com.supermarketmaster.entity.Goods;
import com.supermarketmaster.entity.InventoryOperation;
import com.supermarketmaster.entity.OrderItem;
import com.supermarketmaster.mapper.InventoryOperationMapper;
import com.supermarketmaster.mapper.OrderItemMapper;
import com.supermarketmaster.service.CategoryService;
import com.supermarketmaster.service.GoodsService;
import com.supermarketmaster.service.InventoryAnalysisService;
import com.supermarketmaster.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InventoryAnalysisServiceImpl extends ServiceImpl<InventoryOperationMapper, InventoryOperation> implements InventoryAnalysisService {

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    public InventorySummaryVO getInventorySummary() {
        InventorySummaryVO summary = new InventorySummaryVO();

        try {
            // 查询所有正常商品
            QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("deleted", 0);
            List<Goods> allGoods = goodsService.list(queryWrapper);

            int warningCount = 0;
            int zeroStockCount = 0;
            BigDecimal totalValue = BigDecimal.ZERO;
            BigDecimal totalSaleValue = BigDecimal.ZERO;
            BigDecimal totalProfit = BigDecimal.ZERO;

            for (Goods goods : allGoods) {
                if (goods.getPurchasePrice() == null || goods.getSellingPrice() == null) {
                    continue;
                }

                // 计算库存价值
                BigDecimal purchaseValue = goods.getPurchasePrice()
                        .multiply(BigDecimal.valueOf(goods.getStock()));
                BigDecimal saleValue = goods.getSellingPrice()
                        .multiply(BigDecimal.valueOf(goods.getStock()));

                totalValue = totalValue.add(purchaseValue);
                totalSaleValue = totalSaleValue.add(saleValue);
                totalProfit = totalProfit.add(saleValue.subtract(purchaseValue));

                // 统计预警和零库存
                if (goods.getSafetyStock() != null && goods.getStock() < goods.getSafetyStock()) {
                    warningCount++;
                }
                if (goods.getStock() == 0) {
                    zeroStockCount++;
                }
            }

            // 计算库存周转率（简化版）
            BigDecimal turnoverRate = calculateInventoryTurnoverRate();

            summary.setTotalGoodsTypes(allGoods.size());
            summary.setTotalStock(allGoods.stream().mapToInt(Goods::getStock).sum());
            summary.setTotalValue(totalValue);
            summary.setTotalSaleValue(totalSaleValue);
            summary.setTotalProfit(totalProfit);
            summary.setWarningCount(warningCount);
            summary.setZeroStockCount(zeroStockCount);
            summary.setTurnoverRate(turnoverRate);

        } catch (Exception e) {
            log.error("获取库存概况失败", e);
        }

        return summary;
    }

    @Override
    public List<InventoryAnalysisVO> getInventoryAnalysis() {
        List<InventoryAnalysisVO> result = new ArrayList<>();

        try {
            // 查询所有商品
            QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("deleted", 0);
            List<Goods> allGoods = goodsService.list(queryWrapper);

            // 获取各商品的月均销量
            Map<Integer, Integer> monthlySalesMap = calculateMonthlySales();

            for (Goods goods : allGoods) {
                InventoryAnalysisVO vo = convertToAnalysisVO(goods, monthlySalesMap);
                result.add(vo);
            }

            // 按库存价值排序
            result.sort((a, b) -> b.getStockValue().compareTo(a.getStockValue()));

        } catch (Exception e) {
            log.error("获取库存分析列表失败", e);
        }

        return result;
    }

    @Override
    public List<InventoryAnalysisVO> getInventoryWarning() {
        List<InventoryAnalysisVO> allAnalysis = getInventoryAnalysis();
        return allAnalysis.stream()
                .filter(vo -> "预警".equals(vo.getWarningLevel()) || "缺货".equals(vo.getWarningLevel()))
                .sorted((a, b) -> {
                    if (!a.getWarningLevel().equals(b.getWarningLevel())) {
                        return "缺货".equals(a.getWarningLevel()) ? -1 : 1;
                    }
                    return a.getDaysOfSupply() - b.getDaysOfSupply();
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<InventoryTurnoverVO> getInventoryTurnoverAnalysis() {
        List<InventoryTurnoverVO> result = new ArrayList<>();

        try {
            // 获取最近30天的销售数据
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(30);

            // 查询所有商品
            List<Goods> allGoods = goodsService.list();

            for (Goods goods : allGoods) {
                InventoryTurnoverVO vo = calculateTurnoverForGoods(goods, startDate, endDate);
                result.add(vo);
            }

            // 按周转率排序
            result.sort((a, b) -> b.getTurnoverRate().compareTo(a.getTurnoverRate()));

        } catch (Exception e) {
            log.error("获取库存周转分析失败", e);
        }

        return result;
    }

    @Override
    public Map<String, Object> getInventoryABCAnalysis() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取库存分析数据
            List<InventoryAnalysisVO> analysisList = getInventoryAnalysis();

            // 按库存价值排序
            analysisList.sort((a, b) -> b.getStockValue().compareTo(a.getStockValue()));

            // 计算累计百分比
            BigDecimal totalValue = analysisList.stream()
                    .map(InventoryAnalysisVO::getStockValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal cumulativeValue = BigDecimal.ZERO;
            List<InventoryAnalysisVO> classA = new ArrayList<>();
            List<InventoryAnalysisVO> classB = new ArrayList<>();
            List<InventoryAnalysisVO> classC = new ArrayList<>();

            for (InventoryAnalysisVO item : analysisList) {
                cumulativeValue = cumulativeValue.add(item.getStockValue());
                BigDecimal cumulativePercentage = cumulativeValue.divide(totalValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

                if (cumulativePercentage.compareTo(BigDecimal.valueOf(80)) <= 0) {
                    classA.add(item);
                } else if (cumulativePercentage.compareTo(BigDecimal.valueOf(95)) <= 0) {
                    classB.add(item);
                } else {
                    classC.add(item);
                }
            }

            result.put("classA", classA);
            result.put("classB", classB);
            result.put("classC", classC);
            result.put("classACount", classA.size());
            result.put("classBCount", classB.size());
            result.put("classCCount", classC.size());
            result.put("classAValue", classA.stream().map(InventoryAnalysisVO::getStockValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            result.put("classBValue", classB.stream().map(InventoryAnalysisVO::getStockValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            result.put("classCValue", classC.stream().map(InventoryAnalysisVO::getStockValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));

        } catch (Exception e) {
            log.error("获取库存ABC分析失败", e);
        }

        return result;
    }

    @Override
    public Map<String, Object> getInventoryValueAnalysis() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取库存分析数据
            List<InventoryAnalysisVO> analysisList = getInventoryAnalysis();

            // 按库存价值分组统计
            Map<String, Object> valueDistribution = new HashMap<>();

            // 按价值区间统计
            Long lowValueCount = analysisList.stream()
                    .filter(item -> item.getStockValue().compareTo(BigDecimal.valueOf(1000)) < 0)
                    .count();
            Long mediumValueCount = analysisList.stream()
                    .filter(item -> item.getStockValue().compareTo(BigDecimal.valueOf(1000)) >= 0 &&
                            item.getStockValue().compareTo(BigDecimal.valueOf(10000)) < 0)
                    .count();
            Long highValueCount = analysisList.stream()
                    .filter(item -> item.getStockValue().compareTo(BigDecimal.valueOf(10000)) >= 0)
                    .count();

            valueDistribution.put("lowValueCount", lowValueCount);
            valueDistribution.put("mediumValueCount", mediumValueCount);
            valueDistribution.put("highValueCount", highValueCount);

            // 总库存价值
            BigDecimal totalValue = analysisList.stream()
                    .map(InventoryAnalysisVO::getStockValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 平均库存价值
            BigDecimal avgValue = analysisList.isEmpty() ? BigDecimal.ZERO :
                    totalValue.divide(BigDecimal.valueOf(analysisList.size()), 2, RoundingMode.HALF_UP);

            result.put("totalValue", totalValue);
            result.put("avgValue", avgValue);
            result.put("valueDistribution", valueDistribution);
            result.put("analysisCount", analysisList.size());

        } catch (Exception e) {
            log.error("获取库存价值分析失败", e);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getInventoryTrend() {
        List<Map<String, Object>> result = new ArrayList<>();

        try {
            // 获取最近7天的库存趋势（简化版）
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            // 这里简化处理，实际应该查询历史库存数据
            for (int i = 6; i >= 0; i--) {
                LocalDateTime date = now.minusDays(i);

                Map<String, Object> trendData = new HashMap<>();
                trendData.put("date", date.format(formatter));

                // 模拟库存总值（实际应该查询历史数据）
                BigDecimal mockValue = BigDecimal.valueOf(100000 + (Math.random() * 20000));
                trendData.put("totalValue", mockValue);

                // 模拟库存数量
                int mockQuantity = (int) (1000 + (Math.random() * 500));
                trendData.put("totalQuantity", mockQuantity);

                result.add(trendData);
            }

        } catch (Exception e) {
            log.error("获取库存趋势失败", e);
        }

        return result;
    }

    @Override
    public List<InventoryAnalysisVO> getSlowMovingInventory() {
        List<InventoryAnalysisVO> allAnalysis = getInventoryAnalysis();

        return allAnalysis.stream()
                .filter(vo -> {
                    // 呆滞库存判断标准：库存大于30天销量，且周转率低于0.5
                    int sales30Days = vo.getAvgMonthlySales() != null ? vo.getAvgMonthlySales() : 0;
                    int expectedMonthlySales = sales30Days;

                    // 如果30天销量为0，则认为是呆滞库存
                    if (expectedMonthlySales == 0 && vo.getCurrentStock() > 0) {
                        return true;
                    }

                    // 如果库存超过30天销量的2倍，认为是呆滞库存
                    return vo.getCurrentStock() > expectedMonthlySales * 2;
                })
                .sorted((a, b) -> b.getCurrentStock() - a.getCurrentStock())
                .collect(Collectors.toList());
    }

    // =============== 私有辅助方法 ===============

    private InventoryAnalysisVO convertToAnalysisVO(Goods goods, Map<Integer, Integer> monthlySalesMap) {
        InventoryAnalysisVO vo = new InventoryAnalysisVO();
        vo.setGoodsId(goods.getId());
        vo.setGoodsName(goods.getName());
        vo.setBarcode(goods.getBarcode());

        // 获取分类名称
        try {
            if (goods.getCategoryId() != null) {
                Category category = categoryService.getById(goods.getCategoryId());
                vo.setCategoryName(category != null ? category.getName() : "未分类");
            } else {
                vo.setCategoryName("未分类");
            }
        } catch (Exception e) {
            vo.setCategoryName("未分类");
        }

        vo.setCurrentStock(goods.getStock());
        vo.setSafetyStock(goods.getSafetyStock() != null ? goods.getSafetyStock() : 0);

        // 计算月均销量
        Integer monthlySales = monthlySalesMap.getOrDefault(goods.getId(), 0);
        vo.setAvgMonthlySales(monthlySales);

        // 计算可销售天数
        if (monthlySales > 0) {
            int daysOfSupply = (int) Math.ceil(goods.getStock() / (monthlySales / 30.0));
            vo.setDaysOfSupply(daysOfSupply);
        } else {
            vo.setDaysOfSupply(goods.getStock() > 0 ? 999 : 0);
        }

        vo.setPurchasePrice(goods.getPurchasePrice() != null ? goods.getPurchasePrice() : BigDecimal.ZERO);
        vo.setSellingPrice(goods.getSellingPrice() != null ? goods.getSellingPrice() : BigDecimal.ZERO);

        // 计算库存价值
        BigDecimal purchasePrice = goods.getPurchasePrice() != null ? goods.getPurchasePrice() : BigDecimal.ZERO;
        BigDecimal stockValue = purchasePrice.multiply(BigDecimal.valueOf(goods.getStock()));
        vo.setStockValue(stockValue);

        // 设置预警级别
        if (goods.getStock() == 0) {
            vo.setWarningLevel("缺货");
        } else if (goods.getSafetyStock() != null && goods.getStock() < goods.getSafetyStock()) {
            vo.setWarningLevel("预警");
        } else {
            vo.setWarningLevel("正常");
        }

        // 计算周转率
        vo.setTurnoverRate(calculateGoodsTurnoverRate(goods.getId()));

        return vo;
    }

    private InventoryTurnoverVO calculateTurnoverForGoods(Goods goods, LocalDateTime startDate, LocalDateTime endDate) {
        InventoryTurnoverVO vo = new InventoryTurnoverVO();

        try {
            vo.setGoodsId(goods.getId());
            vo.setGoodsName(goods.getName());

            // 获取分类名称
            if (goods.getCategoryId() != null) {
                Category category = categoryService.getById(goods.getCategoryId());
                vo.setCategoryName(category != null ? category.getName() : "未分类");
            } else {
                vo.setCategoryName("未分类");
            }

            // 简化处理：期初库存设为当前库存的90%
            Integer beginningStock = (int) (goods.getStock() * 0.9);
            vo.setBeginningStock(beginningStock);

            // 期末库存就是当前库存
            vo.setEndingStock(goods.getStock());

            // 计算30天内的销量
            Integer totalSales = calculateSalesInPeriod(goods.getId(), startDate, endDate);
            vo.setTotalSales(totalSales);

            // 计算平均库存
            BigDecimal avgStock = BigDecimal.valueOf((beginningStock + goods.getStock()) / 2.0);
            vo.setAvgStock(avgStock);

            // 计算周转率和周转天数
            BigDecimal turnoverRate = BigDecimal.ZERO;
            if (avgStock.compareTo(BigDecimal.ZERO) > 0) {
                turnoverRate = BigDecimal.valueOf(totalSales).divide(avgStock, 2, RoundingMode.HALF_UP);
            }
            vo.setTurnoverRate(turnoverRate);

            Integer turnoverDays = 999; // 默认值
            if (turnoverRate.compareTo(BigDecimal.ZERO) > 0) {
                turnoverDays = (int) Math.ceil(30.0 / turnoverRate.doubleValue());
            }
            vo.setTurnoverDays(turnoverDays);

        } catch (Exception e) {
            log.error("计算商品周转率失败，商品ID: {}", goods.getId(), e);
            // 设置默认值
            vo.setBeginningStock(0);
            vo.setEndingStock(goods.getStock());
            vo.setTotalSales(0);
            vo.setAvgStock(BigDecimal.ZERO);
            vo.setTurnoverRate(BigDecimal.ZERO);
            vo.setTurnoverDays(999);
        }

        return vo;
    }

    private Map<Integer, Integer> calculateMonthlySales() {
        Map<Integer, Integer> monthlySales = new HashMap<>();

        try {
            // 获取最近30天的销售数据
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(30);

            QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("goods_id", "SUM(quantity) as total_sales");
            queryWrapper.ge("create_time", startDate);
            queryWrapper.le("create_time", endDate);
            queryWrapper.groupBy("goods_id");

            List<Map<String, Object>> salesData = orderItemMapper.selectMaps(queryWrapper);

            for (Map<String, Object> data : salesData) {
                try {
                    Integer goodsId = ((Number) data.get("goods_id")).intValue();
                    Integer totalSales = ((Number) data.get("total_sales")).intValue();
                    monthlySales.put(goodsId, totalSales);
                } catch (Exception e) {
                    log.error("解析销售数据失败: {}", data, e);
                }
            }

        } catch (Exception e) {
            log.error("计算月均销量失败", e);
        }

        return monthlySales;
    }

    private BigDecimal calculateInventoryTurnoverRate() {
        try {
            // 获取最近30天的销售成本
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(30);

            BigDecimal salesCost = calculateSalesCostInPeriod(startDate, endDate);
            BigDecimal avgInventoryValue = calculateAverageInventoryValue(startDate, endDate);

            if (avgInventoryValue.compareTo(BigDecimal.ZERO) == 0) {
                return BigDecimal.ZERO;
            }

            return salesCost.divide(avgInventoryValue, 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("计算库存周转率失败", e);
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal calculateGoodsTurnoverRate(Integer goodsId) {
        try {
            // 获取最近30天的销量和平均库存
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(30);

            Integer salesQuantity = calculateSalesInPeriod(goodsId, startDate, endDate);
            Goods currentGoods = goodsService.getById(goodsId);

            if (currentGoods == null) {
                return BigDecimal.ZERO;
            }

            // 简化处理：期初库存设为当前库存的90%
            Integer beginningStock = (int) (currentGoods.getStock() * 0.9);
            Integer endingStock = currentGoods.getStock();

            BigDecimal avgStock = BigDecimal.valueOf((beginningStock + endingStock) / 2.0);

            if (avgStock.compareTo(BigDecimal.ZERO) == 0) {
                return BigDecimal.ZERO;
            }

            return BigDecimal.valueOf(salesQuantity).divide(avgStock, 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("计算商品周转率失败，商品ID: {}", goodsId, e);
            return BigDecimal.ZERO;
        }
    }

    private Integer calculateSalesInPeriod(Integer goodsId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("SUM(quantity) as total_sales");
            queryWrapper.eq("goods_id", goodsId);
            queryWrapper.ge("create_time", startDate);
            queryWrapper.le("create_time", endDate);

            List<Map<String, Object>> results = orderItemMapper.selectMaps(queryWrapper);

            if (!results.isEmpty()) {
                Object totalSales = results.get(0).get("total_sales");
                return totalSales != null ? ((Number) totalSales).intValue() : 0;
            }
        } catch (Exception e) {
            log.error("计算商品销量失败，商品ID: {}", goodsId, e);
        }

        return 0;
    }

    private BigDecimal calculateSalesCostInPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal totalCost = BigDecimal.ZERO;

        try {
            // 查询期间内的订单明细
            QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("goods_id", "SUM(quantity) as total_quantity");
            queryWrapper.ge("create_time", startDate);
            queryWrapper.le("create_time", endDate);
            queryWrapper.groupBy("goods_id");

            List<Map<String, Object>> salesData = orderItemMapper.selectMaps(queryWrapper);

            for (Map<String, Object> data : salesData) {
                try {
                    Integer goodsId = ((Number) data.get("goods_id")).intValue();
                    Integer quantity = ((Number) data.get("total_quantity")).intValue();

                    Goods goods = goodsService.getById(goodsId);
                    if (goods != null && goods.getPurchasePrice() != null) {
                        BigDecimal itemCost = goods.getPurchasePrice().multiply(BigDecimal.valueOf(quantity));
                        totalCost = totalCost.add(itemCost);
                    }
                } catch (Exception e) {
                    log.error("解析销售成本数据失败: {}", data, e);
                }
            }
        } catch (Exception e) {
            log.error("计算销售成本失败", e);
        }

        return totalCost;
    }

    private BigDecimal calculateAverageInventoryValue(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            // 简化处理：取期初和期末库存价值的平均值
            // 期初库存价值设为当前库存价值的90%
            InventorySummaryVO currentSummary = getInventorySummary();
            BigDecimal currentValue = currentSummary.getTotalValue();

            BigDecimal beginningValue = currentValue.multiply(BigDecimal.valueOf(0.9));
            BigDecimal endingValue = currentValue;

            return beginningValue.add(endingValue).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("计算平均库存价值失败", e);
            return BigDecimal.ZERO;
        }
    }
}

