import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const adminInfo = ref(JSON.parse(localStorage.getItem('adminInfo') || 'null'))

  async function login(username, password) {
    const res = await loginApi({ username, password })
    token.value = res.data.token
    adminInfo.value = res.data.user
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('adminInfo', JSON.stringify(res.data.user))
  }

  function logout() {
    token.value = ''
    adminInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('adminInfo')
  }

  return { token, adminInfo, login, logout }
})