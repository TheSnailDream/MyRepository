package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;

// 商品销售排行

@Data
public class GoodsSalesRankVO {
    private Integer goodsId;
    private String goodsName;
    private String barcode;
    private String categoryName;
    private Integer salesCount; // 销售数量
    private BigDecimal salesAmount; // 销售金额
    private BigDecimal profit; // 利润
    private BigDecimal profitRate; // 利润率
    private Integer rank; // 排名
}


