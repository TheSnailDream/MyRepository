package com.supermarketmaster.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.dto.RefundDTO;
import com.supermarketmaster.dto.SaleDTO;
import com.supermarketmaster.dto.SaleQueryDTO;
import com.supermarketmaster.entity.Order;
import com.supermarketmaster.service.SaleService;
import com.supermarketmaster.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 订单表 前端控制器
 * @since 2026-02-10
 */
@RestController
@RequestMapping("/order")
@RequireRole({"admin", "cashier"})
public class OrderController {

    @Autowired
    private SaleService saleService;

    /**
     * 创建销售订单
     */
    @PostMapping("/create")
    @RequireRole({"admin", "cashier"})
    public Result<SaleVO> createOrder(@Validated @RequestBody SaleDTO saleDTO,
                                      @RequestAttribute Integer userId) {
        try {
            Order order = saleService.createSale(saleDTO, userId);
            SaleVO saleVO = saleService.getSaleDetail(order.getId());
            return Result.success("订单创建成功", saleVO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 订单分页查询
     */
    @GetMapping("/page")
    @RequireRole({"admin", "cashier"})
    public Result<Page<SaleVO>> getOrderPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            SaleQueryDTO queryDTO) {

        Page<Order> page = new Page<>(pageNum, pageSize);
        Page<SaleVO> orderPage = saleService.getSalePage(page, queryDTO);
        return Result.success(orderPage);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    @RequireRole({"admin", "cashier"})
    public Result<SaleVO> getOrderById(@PathVariable Integer id) {
        try {
            SaleVO saleVO = saleService.getSaleDetail(id);
            return Result.success(saleVO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据订单号查询订单
     */
    @GetMapping("/orderNo/{orderNo}")
    @RequireRole({"admin", "cashier"})
    public Result<SaleVO> getOrderByOrderNo(@PathVariable String orderNo) {
        try {
            SaleVO saleVO = saleService.getSaleByOrderNo(orderNo);
            return Result.success(saleVO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 退货处理
     */
    @PostMapping("/refund")
    @RequireRole({"admin", "cashier"})
    public Result<Void> processRefund(@Validated @RequestBody RefundDTO refundDTO,
                                      @RequestAttribute Integer userId) {
        try {
            boolean success = saleService.processRefund(refundDTO, userId);
            if (success) {
                return Result.success("退货成功");
            }
            return Result.error("退货失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当日订单统计
     */
    @GetMapping("/stats/today")
    @RequireRole({"admin", "cashier"})
    public Result<Map<String, Object>> getTodayOrderStats() {
        try {
            DailySalesSummaryVO summary = saleService.getTodaySalesSummary();

            Map<String, Object> stats = Map.of(
                    "orderCount", summary.getOrderCount(),
                    "totalAmount", summary.getTotalAmount(),
                    "goodsCount", summary.getGoodsCount(),
                    "totalProfit", summary.getTotalProfit(),
                    "avgOrderAmount", summary.getAvgOrderAmount()
            );

            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计信息失败");
        }
    }

    /**
     * 获取销售趋势
     */
    @GetMapping("/trend")
    @RequireRole({"admin", "cashier"})
    public Result<List<DailySalesSummaryVO>> getSalesTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<DailySalesSummaryVO> trend = saleService.getSalesTrend(days);
        return Result.success(trend);
    }

    /**
     * 获取热销商品
     */
    @GetMapping("/hot-goods")
    @RequireRole({"admin", "cashier"})
    public Result<List<SaleItemVO>> getHotGoods(
            @RequestParam(defaultValue = "today") String period) {
        List<SaleItemVO> hotGoods = saleService.getHotGoods(period);
        return Result.success(hotGoods);
    }

    /**
     * 获取收银员业绩
     */
    @GetMapping("/cashier-performance")
    @RequireRole({"admin"})
    public Result<List<CashierPerformanceVO>> getCashierPerformance(
            @RequestParam(required = false) String date) {
        try {
            LocalDate localDate = date != null ?
                    LocalDate.parse(date, DateTimeFormatter.ISO_DATE) : LocalDate.now();

            List<CashierPerformanceVO> performance = saleService.getCashierPerformance(localDate);
            return Result.success(performance);
        } catch (Exception e) {
            return Result.error("日期格式错误，请使用 yyyy-MM-dd 格式");
        }
    }

    /**
     * 删除订单（逻辑删除）
     */
    @DeleteMapping("/{id}")
    @RequireRole({"admin"})
    public Result<Void> deleteOrder(@PathVariable Integer id) {
        boolean success = saleService.removeById(id);

        return success
                ? Result.success("删除成功")
                : Result.error("删除失败（记录不存在或已删除）");
    }

    /**
     * 导出订单数据
     */
    @GetMapping("/export")
    @RequireRole({"admin"})
    public Result<Void> exportOrders(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        // 这里实现订单导出逻辑
        return Result.success("导出功能开发中");
    }
}
