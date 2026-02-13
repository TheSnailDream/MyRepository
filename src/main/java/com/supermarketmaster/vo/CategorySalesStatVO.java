package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;

//  分类销售统计
@Data
public class CategorySalesStatVO {
    private Integer categoryId;
    private String categoryName;
    private Integer goodsCount; // 商品数量
    private Integer salesCount; // 销售数量
    private BigDecimal salesAmount; // 销售金额
    private BigDecimal profit; // 利润
    private BigDecimal proportion; // 销售占比
}

