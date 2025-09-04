import request from '@/utils/request'

// 登录nebula
export function connect(data) {
    return request({
        url: '/api/datasource/connect',
        method: 'get',
        params: {
           server: data.server,
           username: data.username,
           password: data.password
        }
    })
}


// 获取当前服务中的schema
export function getSchemas() {
    return request({
        url: '/api/datasource/getSchema',
        method: 'get',
    })
}

// 获取当前 服务中的图
export function getGraphs(data) {
    return request({
        url: '/api/datasource/getGraph',
        method: 'get',
        params:{
            schema: data.schema
        }
    })
}

// 获取当前图中的点类型
export function getNodeTypes(data) {
    return request({
        url: '/api/datasource/getNodeTypes',
        method: 'get',
        params: {
            graphName: data.graphName
        }
    })
}

// 获取当前图中的边类型
export function getEdgeTypes(data){
    return request({
        url: '/api/datasource/getEdgeTypes',
        method: 'get',
        params:{
            graphName: data.graphName
        }
    })
}

// 获取当前图中指定点类型的schema
export function getNodeSchema(data){
    return request({
        url: '/api/datasource/getNodeSchema',
        method: 'get',
        params: {
            graphName: data.graphName,
            nodeType: data.nodeType
        }
    })
}

// 获取当前图中指定边类型的schema
export function getEdgeSchema(data){
    return request({
        url: '/api/datasource/getEdgeSchema',
        method: 'get',
        params: {
            graphName: data.graphName,
            edgeType: data.edgeType
        }
    })
}

export function saveNebulaConfig(data) {
    return request({
        url: '/api/datasource/setNebulaConfig',
        method: 'post',
        data
    })
}
