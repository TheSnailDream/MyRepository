package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
//  销售统计数据

@Data
public class SalesStatVO {
    private String timePeriod; // 时间周期：2024-01、2024-01-01等
    private Date date;
    private Integer orderCount; // 订单数
    private Integer goodsCount; // 商品销售数量
    private BigDecimal totalAmount; // 销售总额
    private BigDecimal totalProfit; // 总利润
    private BigDecimal avgOrderAmount; // 平均订单金额

    // 同比环比数据
    private BigDecimal yearOverYear; // 同比
    private BigDecimal monthOverMonth; // 环比
}

