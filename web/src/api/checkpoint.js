import request from '@/utils/request'

// 保存 checkpoint 配置
export function saveCheckpoint(data) {
    return request({
        url: 'api/datasource/saveCheckpoint',
        method: 'get',
        params:{
            path: data.path,
            resume: data.resume
        }
    })
}
