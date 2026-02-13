package com.supermarketmaster.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.dto.SalesStatDTO;
import com.supermarketmaster.service.InventoryAnalysisService;
import com.supermarketmaster.service.SalesStatService;
import com.supermarketmaster.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/report")
@RequireRole({"admin", "purchase", "inventory"})
public class ReportController {

    @Autowired
    private SalesStatService salesStatService;

    @Autowired
    private InventoryAnalysisService inventoryAnalysisService;

    // ==================== 销售报表 ====================

    /**
     * 销售趋势分析
     */
    @GetMapping("/sales/trend")
    public Result<List<SalesStatVO>> getSalesTrend(SalesStatDTO dto) {
        List<SalesStatVO> trend = salesStatService.getSalesTrend(dto);
        return Result.success(trend);
    }

    /**
     * 销售概况
     */
    @GetMapping("/sales/overview")
    public Result<Map<String, Object>> getSalesOverview(SalesStatDTO dto) {
        Map<String, Object> overview = salesStatService.getSalesOverview(dto);
        return Result.success(overview);
    }

    /**
     * 商品销售排行
     */
    @GetMapping("/sales/rank")
    public Result<Page<GoodsSalesRankVO>> getGoodsSalesRank(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            SalesStatDTO dto) {
        Page<?> page = new Page<>(pageNum, pageSize);
        Page<GoodsSalesRankVO> rankPage = salesStatService.getGoodsSalesRank(page, dto);
        return Result.success(rankPage);
    }

    /**
     * 分类销售统计
     */
    @GetMapping("/sales/category")
    public Result<List<CategorySalesStatVO>> getCategorySalesStat(SalesStatDTO dto) {
        List<CategorySalesStatVO> categoryStat = salesStatService.getCategorySalesStat(dto);
        return Result.success(categoryStat);
    }

    /**
     * 销售Top N
     */
    @GetMapping("/sales/top/{n}")
    public Result<List<GoodsSalesRankVO>> getTopNSales(
            @PathVariable Integer n,
            SalesStatDTO dto) {
        List<GoodsSalesRankVO> topN = salesStatService.getTopNSalesGoods(n, dto);
        return Result.success(topN);
    }

    /**
     * 毛利分析
     */
    @GetMapping("/sales/profit")
    public Result<Map<String, Object>> getProfitAnalysis(SalesStatDTO dto) {
        Map<String, Object> profitAnalysis = salesStatService.getProfitAnalysis(dto);
        return Result.success(profitAnalysis);
    }

    /**
     * 销售日报
     */
    @GetMapping("/sales/daily")
    public Result<Map<String, Object>> getDailySalesReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        Map<String, Object> dailyReport = salesStatService.getDailySalesReport(date);
        return Result.success(dailyReport);
    }

    /**
     * 销售月报
     */
    @GetMapping("/sales/monthly")
    public Result<Map<String, Object>> getMonthlySalesReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") Date date) {
        Map<String, Object> monthlyReport = salesStatService.getMonthlySalesReport(date);
        return Result.success(monthlyReport);
    }

    // ==================== 库存分析 ====================

    /**
     * 库存概况
     */
    @GetMapping("/inventory/summary")
    public Result<InventorySummaryVO> getInventorySummary() {
        InventorySummaryVO summary = inventoryAnalysisService.getInventorySummary();
        return Result.success(summary);
    }

    /**
     * 库存分析列表
     */
    @GetMapping("/inventory/analysis")
    public Result<List<InventoryAnalysisVO>> getInventoryAnalysis() {
        List<InventoryAnalysisVO> analysis = inventoryAnalysisService.getInventoryAnalysis();
        return Result.success(analysis);
    }

    /**
     * 库存预警
     */
    @GetMapping("/inventory/warning")
    public Result<List<InventoryAnalysisVO>> getInventoryWarning() {
        List<InventoryAnalysisVO> warning = inventoryAnalysisService.getInventoryWarning();
        return Result.success(warning);
    }

    /**
     * 库存周转分析
     */
    @GetMapping("/inventory/turnover")
    public Result<List<InventoryTurnoverVO>> getInventoryTurnoverAnalysis() {
        List<InventoryTurnoverVO> turnover = inventoryAnalysisService.getInventoryTurnoverAnalysis();
        return Result.success(turnover);
    }

    /**
     * 库存ABC分析
     */
    @GetMapping("/inventory/abc")
    public Result<Map<String, Object>> getInventoryABCAnalysis() {
        Map<String, Object> abcAnalysis = inventoryAnalysisService.getInventoryABCAnalysis();
        return Result.success(abcAnalysis);
    }

    /**
     * 库存价值分析
     */
    @GetMapping("/inventory/value")
    public Result<Map<String, Object>> getInventoryValueAnalysis() {
        Map<String, Object> valueAnalysis = inventoryAnalysisService.getInventoryValueAnalysis();
        return Result.success(valueAnalysis);
    }

    /**
     * 呆滞库存分析
     */
    @GetMapping("/inventory/slow-moving")
    public Result<List<InventoryAnalysisVO>> getSlowMovingInventory() {
        List<InventoryAnalysisVO> slowMoving = inventoryAnalysisService.getSlowMovingInventory();
        return Result.success(slowMoving);
    }
}