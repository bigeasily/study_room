import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截器 - 自动带 token
request.interceptors.request.use(
  config => {
    // 根据 URL 判断用学生 token 还是管理员 token
    const isAdmin = config.url.startsWith('/admin')
    let token = localStorage.getItem(isAdmin ? 'admin_token' : 'student_token')
    // upload 接口不区分角色，尝试取任意 token
    if (!token && config.url === '/upload') {
      token = localStorage.getItem('admin_token') || localStorage.getItem('student_token') || ''
    }
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器 - 统一错误处理
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        ElMessage.error('登录已过期，请重新登录')
        localStorage.removeItem('student_token')
        localStorage.removeItem('admin_token')
        window.location.href = '/login'
      } else {
        ElMessage.error(data?.message || `请求失败 (${status})`)
      }
    } else {
      ElMessage.error('网络错误，请检查连接')
    }
    return Promise.reject(error)
  }
)

export default request
