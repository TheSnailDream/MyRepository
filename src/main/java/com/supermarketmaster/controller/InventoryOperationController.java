package com.supermarketmaster.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.entity.InventoryOperation;
import com.supermarketmaster.service.InventoryOperationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 库存操作记录表 前端控制器
 * @since 2026-02-10
 */
@RestController
@RequestMapping("/inventory/operation")
@RequireRole({"admin", "inventory"})
public class InventoryOperationController {

    @Autowired
    private InventoryOperationService inventoryOperationService;

    /**
     * 库存操作记录分页查询
     */
    @GetMapping("/page")
    public Result<Page<InventoryOperation>> getOperationPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer goodsId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) Integer operatorId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {

        Page<InventoryOperation> page = new Page<>(pageNum, pageSize);
        QueryWrapper<InventoryOperation> queryWrapper = new QueryWrapper<>();

        if (goodsId != null) {
            queryWrapper.eq("goods_id", goodsId);
        }
        if (operationType != null && !operationType.isEmpty()) {
            queryWrapper.eq("operation_type", operationType);
        }
        if (operatorId != null) {
            queryWrapper.eq("operator_id", operatorId);
        }
        if (startTime != null) {
            queryWrapper.ge("create_time", startTime);
        }
        if (endTime != null) {
            queryWrapper.le("create_time", endTime);
        }

        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<InventoryOperation> operationPage = inventoryOperationService.page(page, queryWrapper);
        return Result.success(operationPage);
    }

    /**
     * 获取库存操作详情
     */
    @GetMapping("/{id}")
    public Result<InventoryOperation> getOperationById(@PathVariable Integer id) {
        InventoryOperation operation = inventoryOperationService.getById(id);
        if (operation == null || operation.getDeleted() == 1) {
            return Result.error("记录不存在");
        }
        return Result.success(operation);
    }

    /**
     * 根据商品ID查询库存操作记录
     */
    @GetMapping("/goods/{goodsId}")
    public Result<List<InventoryOperation>> getOperationsByGoodsId(@PathVariable Integer goodsId) {
        QueryWrapper<InventoryOperation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("goods_id", goodsId);
        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByDesc("create_time");

        List<InventoryOperation> operations = inventoryOperationService.list(queryWrapper);
        return Result.success(operations);
    }

    /**
     * 删除库存操作记录（逻辑删除）
     */
    @DeleteMapping("/{id}")
    @RequireRole({"admin"})
    public Result<Void> deleteOperation(@PathVariable Integer id) {
        InventoryOperation operation = new InventoryOperation();
        operation.setId(id);
        operation.setDeleted((byte) 1);

        boolean deleted = inventoryOperationService.updateById(operation);
        if (deleted) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 获取库存操作统计
     */
    @GetMapping("/stats")
    @RequireRole({"admin", "inventory"})
    public Result<Object> getOperationStats(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDateTime endTime) {

        try {
            // 这里应该调用Service获取统计信息
            // 暂时返回空数据
            return Result.success("统计功能开发中");
        } catch (Exception e) {
            return Result.error("获取统计信息失败");
        }
    }

    /**
     * 手动创建库存操作记录（用于调拨、盘点等）
     */
    @PostMapping("/manual")
    @RequireRole({"admin", "inventory"})
    public Result<Void> createManualOperation(
            @RequestBody InventoryOperation operation,
            @RequestAttribute Integer userId) {

        try {
            operation.setOperatorId(userId);
            boolean saved = inventoryOperationService.save(operation);
            if (saved) {
                // 同时更新商品库存
                // 这里需要调用GoodsService更新库存
                return Result.success("操作记录创建成功");
            }
            return Result.error("创建失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}