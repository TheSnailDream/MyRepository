
import request from '@/utils/request'

export function getUserPage(params) {
    return request({
        url: '/user/page',
        method: 'get',
        params
    })
}

export function getUserById(id) {
    return request({
        url: `/user/${id}`,
        method: 'get'
    })
}

export function addUser(data) {
    return request({
        url: '/user',
        method: 'post',
        data
    })
}

export function updateUser(id, data) {
    return request({
        url: `/user/${id}`,
        method: 'put',
        data
    })
}

export function deleteUser(id) {
    return request({
        url: `/user/${id}`,
        method: 'delete'
    })
}

export function updateUserStatus(id, status) {
    return request({
        url: `/user/${id}/status`,
        method: 'put',
        params: { status }
    })
}

export function updatePassword(data) {
    return request({
        url: '/user/password',
        method: 'put',
        data
    })
}
