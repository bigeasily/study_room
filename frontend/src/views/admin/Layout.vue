<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background-color: #304156">
      <div style="height: 60px; line-height: 60px; text-align: center; color: white; font-size: 18px; background-color: #2b2f3a">
        自习室管理后台
      </div>
      <el-menu
        :default-active="currentRoute"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon> 控制台
        </el-menu-item>
        <el-menu-item index="/admin/rooms">
          <el-icon><OfficeBuilding /></el-icon> 自习室管理
        </el-menu-item>
        <el-menu-item index="/admin/bookings">
          <el-icon><List /></el-icon> 预约管理
        </el-menu-item>
        <el-menu-item index="/admin/students">
          <el-icon><User /></el-icon> 学生管理
        </el-menu-item>
        <el-menu-item index="/admin/announcements">
          <el-icon><ChatDotSquare /></el-icon> 公告管理
        </el-menu-item>
        <el-menu-item index="/admin/warnings">
          <el-icon><WarningFilled /></el-icon> 警告管理
        </el-menu-item>
        <el-menu-item index="/admin/active">
          <el-icon><Monitor /></el-icon> 实时占用
        </el-menu-item>
        <el-menu-item index="/admin/sign-codes">
          <el-icon><Key /></el-icon> 签到码
        </el-menu-item>
        <el-menu-item index="/admin/reports">
          <el-icon><TrendCharts /></el-icon> 数据报表
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: flex-end">
        <el-dropdown>
          <span style="cursor: pointer">
            {{ adminStore.user.username || '管理员' }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
          </template>
        </el-dropdown>
      </el-header>
      <el-main style="background-color: #f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '../../stores/admin'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()

const currentRoute = computed(() => route.path)

function handleLogout() {
  adminStore.logout()
  router.push('/admin/login')
}
</script>
