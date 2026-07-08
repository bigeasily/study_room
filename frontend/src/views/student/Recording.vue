<template>
  <div style="position: relative; min-height: 100vh">
    <BgCarousel :images="bgImages" />
    <div style="position: relative; z-index: 1">
      <Navbar />
      <div style="padding: 20px; max-width: 1200px; margin: 0 auto">
        <h2>预约记录</h2>
      <el-table :data="bookings" style="width: 100%" v-if="bookings.length > 0">
        <el-table-column prop="roomName" label="自习室" />
        <el-table-column prop="seatNumber" label="座位号" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="tagType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="学习时长" width="120">
          <template #default="{ row }">
            <span v-if="row.studyMinutes">{{ formatDuration(row.studyMinutes) }}</span>
            <span v-else style="color:#ccc">--</span>
          </template>
        </el-table-column>
        <el-table-column label="预约日期">
        <template #default="{ row }">{{ formatDate(row.bookingDate) }}</template>
      </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '预约'"
              type="danger"
              size="small"
              @click="handleCancel(row.id)"
            >取消</el-button>
            <el-button
              v-if="row.status === '已签到'"
              type="warning"
              size="small"
              @click="handleLeave(row.id)"
            >暂离</el-button>
            <el-button
              v-if="row.status === '暂离'"
              type="success"
              size="small"
              @click="handleBack(row.id)"
            >返回</el-button>
            <el-button
              v-if="row.status === '已签到' || row.status === '暂离'"
              type="primary"
              size="small"
              @click="handleFinish(row.id)"
            >签退</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无预约记录" />
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Navbar from '../../components/Navbar.vue'
import BgCarousel from '../../components/BgCarousel.vue'
import { getMyBookings, cancelBooking, finishSeat, leaveSeat, backToSeat } from '../../api/booking'
import { formatDate } from '../../utils/format'

const bgImages = ref([
  '/uploads/bg1.png',
  '/uploads/bg2.png',
  '/uploads/bg3.png',
  '/uploads/bg4.png',
])

const bookings = ref([])

function tagType(status) {
  const map = { '已签到': 'success', '已签退': 'info', '暂离': 'warning', '已取消': 'info', '未签到': 'danger', '预约': 'primary' }
  return map[status] || 'info'
}

function formatDuration(m) {
  if (!m) return ''
  if (m < 60) return m + '分钟'
  const h = Math.floor(m / 60)
  const min = m % 60
  return h + '小时' + (min ? ' ' + min + '分钟' : '')
}

async function loadBookings() {
  try {
    const res = await getMyBookings()
    bookings.value = res.data
  } catch (e) {}
}

async function handleCancel(id) {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？')
    await cancelBooking(id)
    ElMessage.success('预约已取消')
    loadBookings()
  } catch (e) {}
}

async function handleFinish(id) {
  try {
    await ElMessageBox.confirm('确定要签退释放座位吗？')
    await finishSeat(id)
    ElMessage.success('已签退，座位已释放')
    loadBookings()
  } catch (e) {}
}

async function handleLeave(id) {
  try {
    await leaveSeat(id)
    ElMessage.success('已暂离，请在50分钟内返回')
    loadBookings()
  } catch (e) {}
}

async function handleBack(id) {
  try {
    await backToSeat(id)
    ElMessage.success('欢迎回来')
    loadBookings()
  } catch (e) {}
}

onMounted(loadBookings)
</script>
