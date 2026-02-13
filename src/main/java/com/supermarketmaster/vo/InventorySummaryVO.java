package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class InventorySummaryVO {
    private Integer totalGoodsTypes;    // 商品种类总数
    private Integer totalStock;         // 总库存数量
    private BigDecimal totalValue;      // 库存总价值（按进价）
    private BigDecimal totalSaleValue;  // 库存总价值（按售价）
    private BigDecimal totalProfit;     // 潜在总利润
    private Integer warningCount;       // 预警商品数
    private Integer zeroStockCount;     // 零库存商品数
    private BigDecimal turnoverRate;    // 库存周转率
}
