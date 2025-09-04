import request from '@/utils/request'

// 登录nebula
export function getColumns(data) {
    return request({
        url: '/api/datasource/columns',
        method: 'post',
        data
    })
}
