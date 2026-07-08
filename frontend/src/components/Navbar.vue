<template>
  <el-menu :default-active="currentRoute" mode="horizontal" router class="app-navbar">
    <div class="nav-left">
      <el-menu-item index="/">
        <el-icon><HomeFilled /></el-icon> 首页
      </el-menu-item>
      <el-menu-item index="/bookings">
        <el-icon><Reading /></el-icon> 预约座位
      </el-menu-item>
      <el-menu-item index="/recording">
        <el-icon><List /></el-icon> 预约记录
      </el-menu-item>
      <el-menu-item index="/warnings">
        <el-icon><WarningFilled /></el-icon> 警告记录
      </el-menu-item>
      <el-menu-item index="/sign-in">
        <el-icon><Select /></el-icon> 签到
      </el-menu-item>
    </div>

    <div class="nav-right">
      <el-sub-menu index="user">
        <template #title>
          <el-avatar v-if="authStore.user.photo" :size="24" :src="'/uploads/' + authStore.user.photo" style="margin-right: 6px; vertical-align: middle" />
          <el-icon v-else><UserFilled /></el-icon>
           {{ authStore.user.username || '用户' }}
          <span v-if="studyText" style="color: #67c23a; font-size: 13px; margin: 0 4px">{{ studyText }}</span>
         
        </template>
        <el-menu-item index="/profile">个人资料</el-menu-item>
        <el-menu-item index="/" @click="handleLogout">退出登录</el-menu-item>
      </el-sub-menu>
    </div>
  </el-menu>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getCurrentStudy } from '../api/booking'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const studyText = ref('')
let timer = null

const currentRoute = computed(() => route.path)

function formatDuration(minutes) {
  if (minutes < 60) return `${minutes}分钟`
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  return `${h}小时${m > 0 ? ' ' + m + '分钟' : ''}`
}

async function fetchStudyTime() {
  try {
    const res = await getCurrentStudy()
    if (res.data?.studying) {
      studyText.value = '已学习📖 ' + formatDuration(res.data.minutes)
    } else {
      studyText.value = ''
    }
  } catch (e) {
    studyText.value = ''
  }
}

onMounted(() => {
  fetchStudyTime()
  timer = setInterval(fetchStudyTime, 60000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.app-navbar {
  display: flex;
  justify-content: space-between;
  background-color: #555 !important;
}
.nav-left {
  display: flex;
}
.nav-right {
  display: flex;
  align-items: center;
  margin-right: 8px;
}
.app-navbar :deep(.el-menu-item),
.app-navbar :deep(.el-sub-menu__title) {
  color: #eee !important;
}
.app-navbar :deep(.el-menu-item:hover),
.app-navbar :deep(.el-sub-menu__title:hover) {
  background-color: #666 !important;
  color: #fff !important;
}
.app-navbar :deep(.el-menu-item.is-active) {
  color: #fff !important;
  border-bottom-color: #fff !important;
}
</style>
