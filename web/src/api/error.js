import request from '@/utils/request'

// 保存errors配置
export function saveErrors(data) {
    return request({
        url: 'api/datasource/saveErrors',
        method: 'get',
        params: {
            path: data.path,
            maxRecords: data.records
        }
    })
}
