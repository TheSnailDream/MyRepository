package com.supermarketmaster.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 库存操作记录表
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("inventory_operation")
@ApiModel(value = "InventoryOperation对象", description = "库存操作记录表")
public class InventoryOperation implements Serializable {

    private static final Long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("商品ID")
    @TableField("goods_id")
    private Integer goodsId;

    @ApiModelProperty("操作类型: IN-入库, OUT-出库, CHECK-盘点, ADJUST-调拨")
    @TableField("operation_type")
    private String operationType;

    @ApiModelProperty("操作数量")
    @TableField("quantity")
    private Integer quantity;

    @ApiModelProperty("操作前库存")
    @TableField("before_stock")
    private Integer beforeStock;

    @ApiModelProperty("操作后库存")
    @TableField("after_stock")
    private Integer afterStock;

    @ApiModelProperty("操作员ID")
    @TableField("operator_id")
    private Integer operatorId;

    @ApiModelProperty("备注")
    @TableField("remark")
    private String remark;

    @TableField("deleted")
    @TableLogic
    private Byte deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
