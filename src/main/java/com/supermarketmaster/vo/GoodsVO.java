package com.supermarketmaster.vo;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GoodsVO {
    private Integer id;
    private String name;
    private String barcode;
    private Integer categoryId;
    private String categoryName;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private Integer stock;
    private Integer safetyStock;
    private String unit;
    private String spec;
    private String image;
    private String description;
    private Integer status;
    private String statusDesc;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 计算属性
    private BigDecimal profit; // 利润
    private Boolean needWarning; // 是否需要预警
}

