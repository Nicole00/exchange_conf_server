import { login, logout, getInfo } from '@/api/user'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { resetRouter } from '@/router'

const getDefaultState = () => {
  return {
    token: getToken(),
    name: '',
    avatar: ''
  }
}

const state = getDefaultState()

const mutations = {
  RESET_STATE: (state) => {
    Object.assign(state, getDefaultState())
  },
  SET_TOKEN: (state, token) => {
    state.token = token
    localStorage.setItem('token', token)
  },
  REMOVE_TOKEN: (state) => {
    state.token = ''
    localStorage.removeItem('token')
  },
  SET_NAME: (state, name) => {
    state.name = name
  },
  SET_AVATAR: (state, avatar) => {
    state.avatar = avatar
  }
}

const actions = {
  // user login
  login({ commit }, userInfo) {
    const { server, username, password } = userInfo
    return new Promise((resolve, reject) => {
      login({
        server: server,
        username: username.trim(),
        password: password
      })
      .then(response => {
        if(response.code !== 0) {
            return Promise.reject(new Error(response.message || '登录失败'))
        }

        commit('SET_TOKEN', response.sessionId)
        setToken(response.sessionId)
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // get user info
  getInfo({ commit, state }) {
    return new Promise((resolve, reject) => {
      getInfo(state.token).then(response => {

        if (!response) {
          return reject('Verification failed, please Login again.')
        }

        const { name, avatar } = response

        commit('SET_NAME', name)
        commit('SET_AVATAR', avatar)
        resolve(response)
      }).catch(error => {
        reject(error)
      })
    })
  },

 logout({ commit, state }) {
    return new Promise((resolve, reject) => {
        logout(state.token)
            .then(() => {
                commit('REMOVE_TOKEN')
                removeToken()
                resolve()
            })
            .catch(error => {
                commit('REMOVE_TOKEN')
                removeToken()
                reject(error)
            })
    })
 },


  // remove token
  resetToken({ commit }) {
    return new Promise(resolve => {
      removeToken() // must remove  token  first
      commit('RESET_STATE')
      resolve()
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}

