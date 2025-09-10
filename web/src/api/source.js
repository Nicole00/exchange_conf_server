import request from '@/utils/request'

// 获取源数据的列
export function getColumns(data) {
    return request({
        url: '/api/datasource/columns',
        method: 'post',
        data
    })
}

export function saveConfig(data) {
    return request({
        url: '/api/datasource/save-sourceConfig',
        method: 'post',
        data
    })
}

export function generateConfig(data){
    return request({
        url: '/api/datasource/generate-config',
        method: 'get',
        params: {
            batchSize: data.batchSize,
            writeMode: data.writeMode,
            ignoreHangingEdge: data.ignoreHangingEdge
        }
    })
}

export function importData(data) {
    return request({
        url: '/api/datasource/import',
        method: 'get',
        params: {
            executorNum: data.executorNum,
            executorCore: data.executorCore
        }
    })

}
