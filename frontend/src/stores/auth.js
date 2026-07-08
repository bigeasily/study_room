import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, register, getProfile } from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('student_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('student_user') || '{}'))

  async function doLogin(loginForm) {
    const res = await login(loginForm)
    token.value = res.data.token
    user.value = { username: res.data.username, userId: res.data.userId, photo: '' }
    localStorage.setItem('student_token', token.value)
    localStorage.setItem('student_user', JSON.stringify(user.value))
    // 登录后拉取头像
    try {
      const profileRes = await getProfile()
      user.value.photo = profileRes.data.photo || ''
      localStorage.setItem('student_user', JSON.stringify(user.value))
    } catch (e) {}
  }

  function setPhoto(photo) {
    user.value.photo = photo
    localStorage.setItem('student_user', JSON.stringify(user.value))
  }

  async function doRegister(registerForm) {
    await register(registerForm)
  }

  function logout() {
    token.value = ''
    user.value = {}
    localStorage.removeItem('student_token')
    localStorage.removeItem('student_user')
  }

  function isLoggedIn() {
    return !!token.value
  }

  return { token, user, doLogin, doRegister, setPhoto, logout, isLoggedIn }
})
