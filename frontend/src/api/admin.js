import request from './request'

// 管理员登录
export function adminLogin(data) {
  return request.post('/admin/auth/login', data)
}

// 仪表盘
export function getDashboardStats() {
  return request.get('/admin/dashboard/stats')
}

// 自习室管理
export function getAdminRooms() {
  return request.get('/admin/rooms')
}
export function createAdminRoom(data) {
  return request.post('/admin/rooms', data)
}
export function updateAdminRoom(id, data) {
  return request.put(`/admin/rooms/${id}`, data)
}
export function deleteAdminRoom(id) {
  return request.delete(`/admin/rooms/${id}`)
}

// 预约管理
export function getAdminBookings() {
  return request.get('/admin/bookings')
}
export function getActiveBookings() {
  return request.get('/admin/bookings/active')
}
export function cancelAdminBooking(id) {
  return request.delete(`/admin/bookings/${id}`)
}

// 数据统计
export function getDailyStats() {
  return request.get('/admin/bookings/stats/daily')
}
export function getRoomStats() {
  return request.get('/admin/bookings/stats/rooms')
}
export function getViolationStats() {
  return request.get('/admin/bookings/stats/violations')
}

// 学生管理
export function getAdminStudents() {
  return request.get('/admin/students')
}
export function updateAdminStudent(id, data) {
  return request.put(`/admin/students/${id}`, data)
}

// 公告管理
export function getAdminAnnouncements() {
  return request.get('/admin/announcements')
}
export function createAdminAnnouncement(data) {
  return request.post('/admin/announcements', data)
}
export function updateAdminAnnouncement(id, data) {
  return request.put(`/admin/announcements/${id}`, data)
}
export function deleteAdminAnnouncement(id) {
  return request.delete(`/admin/announcements/${id}`)
}

// 警告管理
export function getAdminWarnings() {
  return request.get('/admin/warnings')
}
export function createAdminWarning(data) {
  return request.post('/admin/warnings', data)
}

// 签到码
export function getSignCodes() {
  return request.get('/admin/sign-codes')
}
export function generateSignCode(roomId) {
  const params = roomId ? { params: { roomId } } : {}
  return request.post('/admin/sign-codes', null, params)
}

// 系统设置
export function getSignCodeInterval() {
  return request.get('/admin/settings/sign-code-interval')
}
export function updateSignCodeInterval(minutes) {
  return request.put('/admin/settings/sign-code-interval', { intervalMinutes: minutes })
}
