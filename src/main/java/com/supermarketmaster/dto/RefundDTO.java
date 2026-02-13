package com.supermarketmaster.dto;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
// 退货数据传输对象


@Data
public class RefundDTO {

    @NotNull(message = "订单ID不能为空")
    private Integer orderId;

    @NotEmpty(message = "退货商品不能为空")
    private List<RefundItemDTO> items;

    private String reason; // 退货原因
    private String remark;

    @Data
    public static class RefundItemDTO {
        @NotNull(message = "商品ID不能为空")
        private Integer goodsId;

        @NotNull(message = "退货数量不能为空")
        private Integer quantity;

        @NotNull(message = "退货价格不能为空")
        private BigDecimal price;
    }
}