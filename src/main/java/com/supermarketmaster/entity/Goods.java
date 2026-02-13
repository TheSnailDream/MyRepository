package com.supermarketmaster.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 商品表
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("goods")
@ApiModel(value = "Goods对象", description = "商品表")
public class Goods implements Serializable {

    private static final Long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("商品名称")
    @TableField("name")
    private String name;

    @ApiModelProperty("条形码")
    @TableField("barcode")
    private String barcode;

    @ApiModelProperty("分类ID")
    @TableField("category_id")
    private Integer categoryId;

    @ApiModelProperty("进价")
    @TableField("purchase_price")
    private BigDecimal purchasePrice;

    @ApiModelProperty("售价")
    @TableField("selling_price")
    private BigDecimal sellingPrice;

    @ApiModelProperty("库存数量")
    @TableField("stock")
    private Integer stock;

    @ApiModelProperty("安全库存阈值")
    @TableField("safety_stock")
    private Integer safetyStock;

    @ApiModelProperty("单位")
    @TableField("unit")
    private String unit;

    @ApiModelProperty("规格")
    @TableField("spec")
    private String spec;

    @ApiModelProperty("商品图片")
    @TableField("image")
    private String image;

    @ApiModelProperty("商品描述")
    @TableField("description")
    private String description;

    @ApiModelProperty("状态: 1-上架, 0-下架")
    @TableField("status")
    private Byte status;

    @TableField("deleted")
    @TableLogic
    private Byte deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
