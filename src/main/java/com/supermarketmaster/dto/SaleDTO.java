package com.supermarketmaster.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

//销售数据传输对象

@Data
public class SaleDTO {

    @NotEmpty(message = "商品列表不能为空")
    private List<SaleItemDTO> items;

    private Integer customerId;
    private String customerName;
    private String customerPhone;
    private String payMethod; // cash:现金, wechat:微信, alipay:支付宝, card:银行卡
    private BigDecimal discountAmount; // 优惠金额
    private String remark;

    @Data
    public static class SaleItemDTO {
        @NotNull(message = "商品ID不能为空")
        private Integer goodsId;

        @NotNull(message = "商品数量不能为空")
        private Integer quantity;

        private BigDecimal price; // 如果为空则使用商品售价
    }
}


