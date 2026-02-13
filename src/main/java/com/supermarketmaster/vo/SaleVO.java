package com.supermarketmaster.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//  销售视图对象
@Data
public class SaleVO {
    private Integer id;
    private String orderNo;
    private BigDecimal totalAmount;    // 订单总金额
    private BigDecimal discountAmount; // 优惠金额
    private BigDecimal payAmount;      // 实付金额
    private String payMethod;          // 支付方式
    private String payMethodName;      // 支付方式名称
    private String customerName;       // 顾客姓名
    private String customerPhone;      // 顾客电话
    private Integer operatorId;           // 收银员ID
    private String operatorName;       // 收银员姓名
    private Integer status;            // 状态：1-正常，0-已退货
    private String statusDesc;         // 状态描述
    private String remark;             // 备注
    private LocalDateTime createTime;  // 创建时间

    private List<SaleItemVO> items;    // 订单明细
}