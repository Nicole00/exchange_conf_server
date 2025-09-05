import request from '@/utils/request'

// 获取源数据的列
export function getColumns(data) {
    return request({
        url: '/api/datasource/columns',
        method: 'post',
        data
    })
}

export function generateConfig(data) {
    return request({
        url: '/api/datasource/generate-config',
        method: 'post',
        data
    })
}
