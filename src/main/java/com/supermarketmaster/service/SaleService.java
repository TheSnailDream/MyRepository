package com.supermarketmaster.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarketmaster.dto.RefundDTO;
import com.supermarketmaster.dto.SaleDTO;
import com.supermarketmaster.dto.SaleQueryDTO;
import com.supermarketmaster.entity.Order;
import com.supermarketmaster.vo.*;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SaleService extends IService<Order> {

    /**
     * 创建销售订单（收银）
     */
    Order createSale(SaleDTO saleDTO, Integer operatorId);

    /**
     * 分页查询销售订单
     */
    Page<SaleVO> getSalePage(Page<Order> page, SaleQueryDTO queryDTO);

    /**
     * 获取订单详情
     */
    SaleVO getSaleDetail(Integer orderId);

    /**
     * 根据订单号查询订单
     */
    SaleVO getSaleByOrderNo(String orderNo);

    /**
     * 退货处理
     *@param refundDTO 退货参数（含订单ID、退货商品明细等）
     * @param operatorId 操作员ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class) // 必须加事务
    boolean processRefund(RefundDTO refundDTO, Integer operatorId);

    /**
     * 获取当日销售汇总
     */
    DailySalesSummaryVO getTodaySalesSummary();

    /**
     * 获取指定日期销售汇总
     */
    DailySalesSummaryVO getDailySalesSummary(LocalDate date);

    /**
     * 获取销售趋势（近7天/近30天）
     */
    List<DailySalesSummaryVO> getSalesTrend(Integer days);

    /**
     * 获取热销商品（今日/本周/本月）
     */
    List<SaleItemVO> getHotGoods(String period);

    /**
     * 获取收银员业绩
     */
    List<CashierPerformanceVO> getCashierPerformance(LocalDate date);

    /**
     * 获取支付方式统计
     */
    Map<String, BigDecimal> getPaymentMethodStats(LocalDateTime start, LocalDateTime end);

    /**
     * 生成订单号
     */
    String generateOrderNo();
}