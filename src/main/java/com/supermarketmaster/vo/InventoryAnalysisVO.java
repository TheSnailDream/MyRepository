package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class InventoryAnalysisVO {
    private Integer goodsId;
    private String goodsName;
    private String barcode;
    private String categoryName;
    private Integer currentStock;      // 当前库存
    private Integer safetyStock;       // 安全库存
    private Integer avgMonthlySales;   // 月均销量
    private Integer daysOfSupply;      // 可销售天数
    private BigDecimal purchasePrice;  // 进价
    private BigDecimal sellingPrice;   // 售价
    private BigDecimal stockValue;     // 库存价值
    private String warningLevel;       // 预警级别：正常、预警、缺货
    private BigDecimal turnoverRate;   // 周转率
}
