// 销售调用
import request from '@/utils/request'

// 创建销售订单
export function createSale(data) {
    return request({
        url: '/sale/create',
        method: 'post',
        data
    })
}

// 分页查询销售订单
export function getSalePage(params) {
    return request({
        url: '/sale/page',
        method: 'get',
        params
    })
}

// 获取订单详情
export function getSaleDetail(id) {
    return request({
        url: `/sale/${id}`,
        method: 'get'
    })
}

// 根据订单号查询订单
export function getSaleByOrderNo(orderNo) {
    return request({
        url: `/sale/orderNo/${orderNo}`,
        method: 'get'
    })
}

// 退货处理
export function processRefund(data) {
    return request({
        url: '/sale/refund',
        method: 'post',
        data
    })
}

// 获取当日销售汇总
export function getTodaySalesSummary() {
    return request({
        url: '/sale/summary/today',
        method: 'get'
    })
}

// 获取指定日期销售汇总
export function getDailySalesSummary(date) {
    return request({
        url: '/sale/summary/daily',
        method: 'get',
        params: { date }
    })
}

// 获取销售趋势
export function getSalesTrend(days = 7) {
    return request({
        url: '/sale/trend',
        method: 'get',
        params: { days }
    })
}

// 获取热销商品
export function getHotGoods(period = 'today') {
    return request({
        url: '/sale/hot-goods',
        method: 'get',
        params: { period }
    })
}

// 获取收银员业绩
export function getCashierPerformance(date) {
    return request({
        url: '/sale/cashier-performance',
        method: 'get',
        params: { date }
    })
}

// 生成订单号
export function generateOrderNo() {
    return request({
        url: '/sale/generate-order-no',
        method: 'get'
    })
}