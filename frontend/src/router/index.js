import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // 公开页面
  { path: '/login', name: 'Login', component: () => import('../views/login/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/login/Register.vue') },

  // 学生端（需登录）
  { path: '/', name: 'Home', component: () => import('../views/student/Home.vue'), meta: { requiresAuth: true } },
  { path: '/bookings', name: 'Bookings', component: () => import('../views/student/Bookings.vue'), meta: { requiresAuth: true } },
  { path: '/seat/:id', name: 'SeatSelect', component: () => import('../views/student/SeatSelect.vue'), meta: { requiresAuth: true } },
  { path: '/recording', name: 'Recording', component: () => import('../views/student/Recording.vue'), meta: { requiresAuth: true } },
  { path: '/warnings', name: 'Warnings', component: () => import('../views/student/Warnings.vue'), meta: { requiresAuth: true } },
  { path: '/sign-in', name: 'SignIn', component: () => import('../views/student/SignIn.vue'), meta: { requiresAuth: true } },
  { path: '/password', name: 'PasswordUpdate', component: () => import('../views/student/PasswordUpdate.vue'), meta: { requiresAuth: true } },
  { path: '/profile', name: 'Profile', component: () => import('../views/student/Profile.vue'), meta: { requiresAuth: true } },

  // 管理后台
  { path: '/admin/login', name: 'AdminLogin', component: () => import('../views/admin/Login.vue') },
  {
    path: '/admin',
    component: () => import('../views/admin/Layout.vue'),
    meta: { requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'rooms', name: 'AdminRooms', component: () => import('../views/admin/RoomManage.vue') },
      { path: 'bookings', name: 'AdminBookings', component: () => import('../views/admin/BookingManage.vue') },
      { path: 'students', name: 'AdminStudents', component: () => import('../views/admin/StudentManage.vue') },
      { path: 'announcements', name: 'AdminAnnouncements', component: () => import('../views/admin/AnnouncementManage.vue') },
      { path: 'warnings', name: 'AdminWarnings', component: () => import('../views/admin/WarningManage.vue') },
      { path: 'sign-codes', name: 'AdminSignCodes', component: () => import('../views/admin/SignCodeManage.vue') },
      { path: 'active', name: 'AdminActive', component: () => import('../views/admin/ActiveOccupancy.vue') },
      { path: 'reports', name: 'AdminReports', component: () => import('../views/admin/Reports.vue') },
    ]
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const studentToken = localStorage.getItem('student_token')
  const adminToken = localStorage.getItem('admin_token')

  if (to.meta.requiresAuth && !studentToken) {
    next('/login')
  } else if (to.meta.requiresAdmin && !adminToken) {
    next('/admin/login')
  } else if (to.path === '/login' && studentToken) {
    next('/')
  } else if (to.path === '/admin/login' && adminToken) {
    next('/admin')
  } else {
    next()
  }
})

export default router
