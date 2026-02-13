
import request from '@/utils/request'

export function getGoodsPage(params) {
    return request({
        url: '/goods/page',
        method: 'get',
        params
    })
}

export function getGoodsById(id) {
    return request({
        url: `/goods/${id}`,
        method: 'get'
    })
}

export function addGoods(data) {
    return request({
        url: '/goods',
        method: 'post',
        data
    })
}

export function updateGoods(id, data) {
    return request({
        url: `/goods/${id}`,
        method: 'put',
        data
    })
}

export function deleteGoods(id) {
    return request({
        url: `/goods/${id}`,
        method: 'delete'
    })
}

export function batchDeleteGoods(ids) {
    return request({
        url: '/goods/batch',
        method: 'delete',
        data: ids
    })
}

export function updateGoodsStatus(id, status) {
    return request({
        url: `/goods/${id}/status`,
        method: 'put',
        params: { status }
    })
}

export function getWarningGoods() {
    return request({
        url: '/goods/warning',
        method: 'get'
    })
}
