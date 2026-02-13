// 前端API配置
import request from '@/utils/request'

// 销售报表API
export function getSalesTrend(params) {
    return request({
        url: '/report/sales/trend',
        method: 'get',
        params
    })
}

export function getSalesOverview(params) {
    return request({
        url: '/report/sales/overview',
        method: 'get',
        params
    })
}

export function getGoodsSalesRank(params) {
    return request({
        url: '/report/sales/rank',
        method: 'get',
        params
    })
}

export function getCategorySalesStat(params) {
    return request({
        url: '/report/sales/category',
        method: 'get',
        params
    })
}

export function getTopNSales(n, params) {
    return request({
        url: `/report/sales/top/${n}`,
        method: 'get',
        params
    })
}

export function getProfitAnalysis(params) {
    return request({
        url: '/report/sales/profit',
        method: 'get',
        params
    })
}

export function getDailySalesReport(date) {
    return request({
        url: '/report/sales/daily',
        method: 'get',
        params: { date }
    })
}

// 库存分析API
export function getInventorySummary() {
    return request({
        url: '/report/inventory/summary',
        method: 'get'
    })
}

export function getInventoryAnalysis() {
    return request({
        url: '/report/inventory/analysis',
        method: 'get'
    })
}

export function getInventoryWarning() {
    return request({
        url: '/report/inventory/warning',
        method: 'get'
    })
}

export function getInventoryTurnoverAnalysis() {
    return request({
        url: '/report/inventory/turnover',
        method: 'get'
    })
}

export function getInventoryABCAnalysis() {
    return request({
        url: '/report/inventory/abc',
        method: 'get'
    })
}

export function getInventoryValueAnalysis() {
    return request({
        url: '/report/inventory/value',
        method: 'get'
    })
}

export function getSlowMovingInventory() {
    return request({
        url: '/report/inventory/slow-moving',
        method: 'get'
    })
}