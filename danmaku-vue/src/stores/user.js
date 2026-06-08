import { defineStore } from 'pinia'
import { userApi } from '@/services/userApi'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userId: (state) => state.userInfo?.id,
    username: (state) => state.userInfo?.username,
    isAdmin: (state) => state.userInfo?.role === 1,
    isCreator: (state) => state.userInfo?.creatorStatus === 2
  },

  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    async login(loginForm) {
      const res = await userApi.login(loginForm)
      this.setToken(res.token)
      if (res.userId) {
        localStorage.setItem('userId', res.userId)
      }
      await this.fetchUserInfo()
      return res
    },

    async register(registerForm) {
      const res = await userApi.register(registerForm)
      this.setToken(res.token)
      if (res.userId) {
        localStorage.setItem('userId', res.userId)
      }
      await this.fetchUserInfo()
      return res
    },

    async fetchUserInfo() {
      if (!this.token) return null
      try {
        this.userInfo = await userApi.getUserInfo()
        if (this.userInfo?.id) {
          localStorage.setItem('userId', this.userInfo.id)
        }
        return this.userInfo
      } catch (e) {
        this.logout()
        return null
      }
    },

    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
    }
  }
})
