package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

//每日销售汇总

@Data
public class DailySalesSummaryVO {
    private LocalDate date;
    private Integer orderCount;       // 订单数
    private Integer goodsCount;       // 商品数量
    private BigDecimal totalAmount;   // 销售总额
    private BigDecimal totalProfit;   // 总利润
    private BigDecimal avgOrderAmount; // 平均订单金额

    // 支付方式统计
    private BigDecimal cashAmount;    // 现金支付
    private BigDecimal wechatAmount;  // 微信支付
    private BigDecimal alipayAmount;  // 支付宝支付
    private BigDecimal cardAmount;    // 银行卡支付
}

