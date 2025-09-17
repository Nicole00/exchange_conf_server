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

export function cancelConfigs(){
    return request({
        url: '/api/datasource/cancel-config',
        method: 'get'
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


// function for nebula 3
export function fetchSpaces(data) {
    return request({
        url: '/api/datasource/getSpaces',
        method: 'get',
        params: {
            server: data.server,
            user: data.user,
            password: data.password
        }
    })
}

export function fetchTagAndEdges(data){
    return request({
        url: '/api/datasource/getTagAndEdges',
        method: 'get',
        params: {
            server: data.server,
            user: data.user,
            password: data.password,
            space: data.space
        }
    })
}
