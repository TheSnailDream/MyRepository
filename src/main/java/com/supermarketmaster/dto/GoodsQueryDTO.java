package com.supermarketmaster.dto;

import lombok.Data;

// 查询参数

@Data
public class GoodsQueryDTO {
    private String name;
    private String barcode;
    private Integer categoryId;
    private Integer minStock;
    private Integer maxStock;
    private Integer status;
    private String orderBy = "create_time";
    private Boolean asc = false;
}
