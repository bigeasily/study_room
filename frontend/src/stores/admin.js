import { defineStore } from 'pinia'
import { ref } from 'vue'
import { adminLogin } from '../api/admin'

export const useAdminStore = defineStore('admin', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('admin_user') || '{}'))

  async function doLogin(loginForm) {
    const res = await adminLogin(loginForm)
    token.value = res.data.token
    user.value = { username: res.data.username, userId: res.data.userId }
    localStorage.setItem('admin_token', token.value)
    localStorage.setItem('admin_user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = ''
    user.value = {}
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_user')
  }

  function isLoggedIn() {
    return !!token.value
  }

  return { token, user, doLogin, logout, isLoggedIn }
})
