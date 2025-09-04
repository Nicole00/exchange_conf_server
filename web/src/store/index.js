import Vue from 'vue'
import Vuex from 'vuex'
import getters from './getters'
import app from './modules/app'
import settings from './modules/settings'
import user from './modules/user'

Vue.use(Vuex)

const store = new Vuex.Store({
  modules: {
    app,
    settings,
    user
  },
  state: {
    graphName: ''
  },
  mutations: {
    setGraphName(state, name) {
      state.graphName = name
    }
  },
  actions: {
    updateGraphName({ commit }, name) {
      commit('setGraphName', name)
    }
  },
  getters: {
    ...getters,
    getGraphName: state => state.graphName
  }
})

export default store
