import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/auth'
import request from '@/api/request'

interface AdminInfo {
  id: number
  name: string
  department: string
  phone: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const refreshToken = ref<string>(localStorage.getItem('refreshToken') || '')
  const adminInfo = ref<AdminInfo | null>(JSON.parse(localStorage.getItem('adminInfo') || 'null'))

  let refreshTimer: ReturnType<typeof setTimeout> | null = null

  function scheduleRefresh(expireIn: number) {
    if (refreshTimer) clearTimeout(refreshTimer)
    const delay = Math.floor(expireIn * 0.8) * 1000
    refreshTimer = setTimeout(async () => {
      await refreshAccessToken()
    }, delay)
  }

  async function refreshAccessToken() {
    if (!refreshToken.value) return
    try {
      const res = await request.post('/auth/refresh', { refreshToken: refreshToken.value })
      token.value = res.data.token
      refreshToken.value = res.data.refreshToken
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('refreshToken', res.data.refreshToken)
      scheduleRefresh(res.data.expireIn)
    } catch {
      logout()
      window.location.hash = '#/login'
    }
  }

  async function login(username: string, password: string) {
    const res = await loginApi({ username, password })
    token.value = res.data.token
    refreshToken.value = res.data.refreshToken
    adminInfo.value = res.data.user
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('refreshToken', res.data.refreshToken)
    localStorage.setItem('adminInfo', JSON.stringify(res.data.user))
    scheduleRefresh(res.data.expireIn)
  }

  function logout() {
    token.value = ''
    refreshToken.value = ''
    adminInfo.value = null
    if (refreshTimer) clearTimeout(refreshTimer)
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('adminInfo')
  }

  function isTokenExpired(): boolean {
    if (!token.value) return true
    try {
      const payload = JSON.parse(atob(token.value.split('.')[1]))
      const now = Math.floor(Date.now() / 1000)
      return payload.exp < now
    } catch {
      return true
    }
  }

  async function checkAndRefresh() {
    if (!token.value) return
    if (isTokenExpired()) {
      await refreshAccessToken()
    }
  }

  return { token, refreshToken, adminInfo, login, logout, refreshAccessToken, checkAndRefresh }
})
