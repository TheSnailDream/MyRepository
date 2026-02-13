package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;

//销售明细视图对象
@Data
public class SaleItemVO {
    private Integer id;
    private Integer orderId;
    private Integer goodsId;
    private String goodsName;
    private String barcode;
    private String spec;
    private String unit;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalPrice;

    // 商品进价（用于计算利润）
    private BigDecimal purchasePrice;
    private BigDecimal profit; // 利润
}

