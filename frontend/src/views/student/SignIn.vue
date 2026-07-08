<template>
  <div style="position: relative; min-height: 100vh">
    <BgCarousel :images="bgImages" />
    <div style="position: relative; z-index: 1">
      <Navbar />
      <div style="padding: 20px; max-width: 600px; margin: 0 auto">
        <el-card>
          <template #header>
            <span>{{ isSignedIn ? '已签到' : '签到' }}</span>
          </template>

          <el-alert v-if="!isSignedIn"
            title="签到时间：7:00 ~ 22:00"
            type="info" show-icon :closable="false" style="margin-bottom: 16px" />

          <el-alert v-if="isSignedIn"
            :title="isLeaving ? '您已暂离，请在50分钟内返回' : '您已签到，可暂离或签退'"
            :type="isLeaving ? 'warning' : 'success'" show-icon :closable="false" style="margin-bottom: 16px" />

          <div v-if="!isSignedIn && myCode" style="text-align: center; padding: 16px; background: #f0f9eb; border-radius: 8px; margin-bottom: 16px">
            <div style="color: #666; font-size: 14px; margin-bottom: 8px">{{ myRoom }} — 当前签到码</div>
            <div style="font-size: 42px; letter-spacing: 8px; color: #67c23a; font-weight: bold">{{ myCode }}</div>
          </div>

          <el-form @submit.prevent="handleSignIn" v-if="!isSignedIn">
            <el-form-item label="签到码">
              <el-input v-model="signCode" placeholder="输入6位签到码或扫码自动填写" maxlength="6" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSignIn" :loading="loading" style="width: 100%">签到</el-button>
            </el-form-item>
          </el-form>

          <div v-if="isSignedIn" style="text-align: center; padding: 12px 0">
            <p style="margin-bottom: 16px">座位号：<strong>{{ currentBooking?.seatNumber || '-' }}</strong> 自习室：<strong>{{ currentBooking?.roomName || '-' }}</strong></p>
            <el-button v-if="!isLeaving" type="warning" @click="handleLeave" :loading="leaveLoading" style="width: 45%; margin-right: 10px">暂离</el-button>
            <el-button v-if="isLeaving" type="success" @click="handleBack" :loading="backLoading" style="width: 45%; margin-right: 10px">返回</el-button>
            <el-button type="primary" @click="handleFinish" :loading="finishLoading" style="width: 45%">签退</el-button>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import Navbar from '../../components/Navbar.vue'
import BgCarousel from '../../components/BgCarousel.vue'
import { signIn, getMyBookings, leaveSeat, backToSeat, finishSeat, getCurrentCode } from '../../api/booking'

const bgImages = ref([
  '/uploads/bg1.png', '/uploads/bg2.png', '/uploads/bg3.png', '/uploads/bg4.png',
])

const route = useRoute()
const signCode = ref('')
const loading = ref(false)
const leaveLoading = ref(false)
const backLoading = ref(false)
const finishLoading = ref(false)
const isSignedIn = ref(false)
const currentBooking = ref(null)
const myCode = ref('')
const myRoom = ref('')

const isLeaving = computed(() => currentBooking.value?.status === '暂离')

onMounted(async () => {
  const codeParam = route.query.code
  if (codeParam) {
    signCode.value = codeParam
    setTimeout(() => handleSignIn(), 300)
  }
  await checkTodayBooking()
  if (!isSignedIn.value) {
    await fetchCurrentCode()
  }
})

async function fetchCurrentCode() {
  try {
    const res = await getCurrentCode()
    if (res.data?.hasBooking && res.data?.signCode) {
      myCode.value = res.data.signCode
      myRoom.value = res.data.roomName
    }
  } catch (e) {}
}

async function checkTodayBooking() {
  try {
    const res = await getMyBookings()
    const today = new Date().toISOString().slice(0, 10)
    const b = res.data.find(item =>
      item.bookingDate?.slice(0, 10) === today &&
      (item.status === '已签到' || item.status === '暂离')
    )
    if (b) {
      isSignedIn.value = true
      currentBooking.value = b
    }
  } catch (e) {}
}

async function handleSignIn() {
  if (!signCode.value) { ElMessage.warning('请输入签到码'); return }
  loading.value = true
  try {
    await signIn({ signCode: signCode.value })
    ElMessage.success('签到成功')
    isSignedIn.value = true
    myCode.value = ''
    signCode.value = ''
    await checkTodayBooking()
  } catch (e) {}
  loading.value = false
}

async function handleLeave() {
  leaveLoading.value = true
  try {
    await leaveSeat(currentBooking.value.id)
    ElMessage.success('已暂离，请在50分钟内返回')
    await checkTodayBooking()
  } catch (e) {}
  leaveLoading.value = false
}

async function handleBack() {
  backLoading.value = true
  try {
    await backToSeat(currentBooking.value.id)
    ElMessage.success('欢迎回来')
    await checkTodayBooking()
  } catch (e) {}
  backLoading.value = false
}

async function handleFinish() {
  finishLoading.value = true
  try {
    await finishSeat(currentBooking.value.id)
    ElMessage.success('已签退，座位已释放')
    isSignedIn.value = false
    currentBooking.value = null
    await fetchCurrentCode()
  } catch (e) {}
  finishLoading.value = false
}
</script>
