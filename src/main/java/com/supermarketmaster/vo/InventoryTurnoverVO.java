package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class InventoryTurnoverVO {
    private Integer goodsId;
    private String goodsName;
    private String categoryName;
    private Integer beginningStock;    // 期初库存
    private Integer endingStock;       // 期末库存
    private Integer totalSales;        // 总销量
    private BigDecimal avgStock;       // 平均库存
    private BigDecimal turnoverRate;   // 周转率
    private Integer turnoverDays;      // 周转天数
}

