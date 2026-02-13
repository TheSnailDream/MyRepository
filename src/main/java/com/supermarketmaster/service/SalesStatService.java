package com.supermarketmaster.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.dto.SalesStatDTO;
import com.supermarketmaster.vo.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface SalesStatService {

    /**
     * 销售趋势统计（按日、周、月、年）
     */
    List<SalesStatVO> getSalesTrend(SalesStatDTO dto);

    /**
     * 销售概况统计
     */
    Map<String, Object> getSalesOverview(SalesStatDTO dto);

    /**
     * 商品销售排行
     */
    Page<GoodsSalesRankVO> getGoodsSalesRank(Page<?> page, SalesStatDTO dto);

    /**
     * 分类销售统计
     */
    List<CategorySalesStatVO> getCategorySalesStat(SalesStatDTO dto);

    /**
     * 销售时段分析（按小时）
     */
    List<Map<String, Object>> getSalesByHour(SalesStatDTO dto);

    /**
     * 收银员销售统计
     */
    List<Map<String, Object>> getSalesByCashier(SalesStatDTO dto);

    /**
     * 销售日报
     */
    Map<String, Object> getDailySalesReport(Date date);

    /**
     * 销售月报
     */
    Map<String, Object> getMonthlySalesReport(Date date);

    /**
     * 销售年报
     */
    Map<String, Object> getYearlySalesReport(Date date);

    /**
     * 销售排行榜（Top N）
     */
    List<GoodsSalesRankVO> getTopNSalesGoods(Integer n, SalesStatDTO dto);

    /**
     * 销售毛利分析
     */
    Map<String, Object> getProfitAnalysis(SalesStatDTO dto);
}

