package com.supermarketmaster.controller;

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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sale")
@RequireRole({"admin", "cashier"})
public class SaleController {

    @Autowired
    private SaleService saleService;

    /**
     * 创建销售订单（收银）
     */
    @PostMapping("/create")
    @RequireRole({"admin", "cashier"})
    public Result<SaleVO> createSale(@Validated @RequestBody SaleDTO saleDTO,
                                     @RequestAttribute Integer userId) {
        try {
            Order order = saleService.createSale(saleDTO, userId);
            SaleVO saleVO = saleService.getSaleDetail(order.getId());
            return Result.success("销售成功", saleVO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询销售订单
     */
    @GetMapping("/page")
    public Result<Page<SaleVO>> getSalePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            SaleQueryDTO queryDTO) {

        Page<Order> page = new Page<>(pageNum, pageSize);
        Page<SaleVO> salePage = saleService.getSalePage(page, queryDTO);
        return Result.success(salePage);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public Result<SaleVO> getSaleDetail(@PathVariable Integer id) {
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
    public Result<SaleVO> getSaleByOrderNo(@PathVariable String orderNo) {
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
     * 获取当日销售汇总
     */
    @GetMapping("/summary/today")
    public Result<DailySalesSummaryVO> getTodaySalesSummary() {
        DailySalesSummaryVO summary = saleService.getTodaySalesSummary();
        return Result.success(summary);
    }

    /**
     * 获取指定日期销售汇总
     */
    @GetMapping("/summary/daily")
    public Result<DailySalesSummaryVO> getDailySalesSummary(@RequestParam String date) {
        try {
            LocalDate localDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE);
            DailySalesSummaryVO summary = saleService.getDailySalesSummary(localDate);
            return Result.success(summary);
        } catch (Exception e) {
            return Result.error("日期格式错误，请使用 yyyy-MM-dd 格式");
        }
    }

    /**
     * 获取销售趋势
     */
    @GetMapping("/trend")
    public Result<List<DailySalesSummaryVO>> getSalesTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<DailySalesSummaryVO> trend = saleService.getSalesTrend(days);
        return Result.success(trend);
    }

    /**
     * 获取热销商品
     */
    @GetMapping("/hot-goods")
    public Result<List<SaleItemVO>> getHotGoods(
            @RequestParam(defaultValue = "today") String period) {
        List<SaleItemVO> hotGoods = saleService.getHotGoods(period);
        return Result.success(hotGoods);
    }

    /**
     * 获取收银员业绩
     */
    @GetMapping("/cashier-performance")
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
     * 获取支付方式统计
     */
    @GetMapping("/payment-stats")
    public Result<Map<String, Object>> getPaymentMethodStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            // 这里简化处理，实际应该解析日期参数
            Map<String, Object> stats = Map.of(
                    "cash", 0,
                    "wechat", 0,
                    "alipay", 0,
                    "card", 0
            );
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取支付方式统计失败");
        }
    }

    /**
     * 生成订单号（用于测试）
     */
    @GetMapping("/generate-order-no")
    public Result<String> generateOrderNo() {
        String orderNo = saleService.generateOrderNo();
        return Result.success(orderNo);
    }
}
