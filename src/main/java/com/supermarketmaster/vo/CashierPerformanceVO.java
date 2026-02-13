package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
//  收银员业绩
@Data
public class CashierPerformanceVO {
    private Integer operatorId;
    private String operatorName;
    private Integer orderCount;
    private BigDecimal totalAmount;
    private BigDecimal avgOrderAmount;
    private LocalDate date;
}