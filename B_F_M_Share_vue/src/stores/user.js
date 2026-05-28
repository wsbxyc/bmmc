// src/stores/user.js
import { defineStore } from 'pinia'
import { login, logout, getUserCenterInfo, refreshToken } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    loading: false
  }),
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  actions: {
    setToken(token) {
      this.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    setUserInfo(info) {
      this.userInfo = info
      if (info) {
        localStorage.setItem('userInfo', JSON.stringify(info))
      } else {
        localStorage.removeItem('userInfo')
      }
    },
    async login(payload) {
      this.loading = true
      try {
        const res = await login(payload)
        const data = res.data || {}
        this.setToken(data.token || '')
        this.setUserInfo(data)
        return data
      } finally {
        this.loading = false
      }
    },
    async fetchUserInfo() {
      if (!this.token) return
      const res = await getUserCenterInfo()
      const data = res.data || {}
      // 保留原来的 token
      data.token = this.token || data.token
      this.setUserInfo(data)
      return data
    },
    async doLogout() {
      try {
        await logout()
      } catch (e) {
        console.warn('登出请求失败，可忽略：', e)
      }
      this.setToken('')
      this.setUserInfo(null)
    },
    async tryRefreshToken() {
      if (!this.token) return
      try {
        const res = await refreshToken()
        const token = res.data || ''
        if (token) {
          this.setToken(token)
        }
      } catch (e) {
        console.warn('刷新 token 失败，自动登出', e)
        this.doLogout()
      }
    }
  }
})