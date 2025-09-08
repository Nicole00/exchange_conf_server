import request from '@/utils/request'

export function login(data) {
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

export function getInfo(token) {
  return request({
    url: '/vue-admin-template/user/info',
    method: 'get',
    params: { token }
  })
}

export function logout(token) {
  return request({
    url: '/api/datasource/logout',
    method: 'get',
    params: {
        token: token
    }
  })
}
