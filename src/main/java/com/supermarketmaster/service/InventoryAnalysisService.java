package com.supermarketmaster.service;

import com.supermarketmaster.vo.InventoryAnalysisVO;
import com.supermarketmaster.vo.InventorySummaryVO;
import com.supermarketmaster.vo.InventoryTurnoverVO;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface InventoryAnalysisService {

    /**
     * 获取库存概况
     */
    InventorySummaryVO getInventorySummary();

    /**
     * 获取库存分析列表
     */
    List<InventoryAnalysisVO> getInventoryAnalysis();

    /**
     * 获取库存预警商品
     */
    List<InventoryAnalysisVO> getInventoryWarning();

    /**
     * 获取库存周转分析
     */
    List<InventoryTurnoverVO> getInventoryTurnoverAnalysis();

    /**
     * 获取库存ABC分析
     */
    Map<String, Object> getInventoryABCAnalysis();

    /**
     * 获取库存价值分析
     */
    Map<String, Object> getInventoryValueAnalysis();

    /**
     * 获取库存变化趋势
     */
    List<Map<String, Object>> getInventoryTrend();

    /**
     * 获取呆滞库存分析
     */
    List<InventoryAnalysisVO> getSlowMovingInventory();
}
