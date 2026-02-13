package com.supermarketmaster.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GoodsDTO {

    private Integer id;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称不能超过100个字符")
    private String name;

    private String barcode;

    @NotNull(message = "分类不能为空")
    private Integer categoryId;

    @NotNull(message = "进价不能为空")
    @DecimalMin(value = "0.00", message = "进价不能小于0")
    @Digits(integer = 10, fraction = 2, message = "进价格式不正确")
    private BigDecimal purchasePrice;

    @NotNull(message = "售价不能为空")
    @DecimalMin(value = "0.00", message = "售价不能小于0")
    @Digits(integer = 10, fraction = 2, message = "售价格式不正确")
    private BigDecimal sellingPrice;

    @Min(value = 0, message = "库存不能小于0")
    private Integer stock;

    @Min(value = 0, message = "安全库存不能小于0")
    private Integer safetyStock;

    private String unit;
    private String spec;
    private String image;
    private String description;

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态值不正确")
    @Max(value = 1, message = "状态值不正确")
    private Integer status;
}


