package com.supermarketmaster.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

// 销售统计查询参数
@Data
public class SalesStatDTO {

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    private String statType; // day, week, month, year
    private Integer categoryId;
    private Integer goodsId;
    private String orderBy;
    private Boolean asc = false;
}

