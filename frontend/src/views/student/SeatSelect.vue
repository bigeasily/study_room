<template>
  <div style="position: relative; min-height: 100vh">
    <BgCarousel :images="bgImages" />
    <div style="position: relative; z-index: 1">
      <Navbar />
      <div style="padding: 20px; max-width: 1200px; margin: 0 auto">
        <el-card>
        <template #header>
          <span>选择座位 - {{ roomDetail?.name || '自习室' }}</span>
        </template>

        <el-row :gutter="16" style="margin-bottom: 16px">
          <el-col :span="8">
            <span style="margin-right:8px">自习室</span>
            <el-select v-model="query.roomId" @change="loadSeats" style="width: 180px">
              <el-option v-for="r in rooms" :key="r.id" :label="r.name" :value="r.id" />
            </el-select>
          </el-col>
          <el-col :span="8">
            <span style="margin-right:8px">日期</span>
            <el-select v-model="query.dayOffset" @change="loadSeats" style="width: 140px">
              <el-option v-for="d in dayOptions" :key="d.value" :value="d.value" :label="d.label" />
            </el-select>
          </el-col>
        </el-row>

        <el-alert title="绿色=空闲  红色=已占用  灰色=暂离中" type="info" show-icon :closable="false" style="margin-bottom: 16px" />

        <div class="seat-grid" v-if="Object.keys(seats).length > 0">
          <div
            v-for="(status, seatNum) in seats"
            :key="seatNum"
            class="seat-item"
            :class="{
              'seat-free': status === 'free',
              'seat-occupied': status === 'occupied',
              'seat-leave': status === 'leave',
              'seat-selected': selectedSeat === seatNum
            }"
            @click="selectSeat(seatNum, status)"
          >
            <div class="seat-number">{{ seatNum }}</div>
            <div class="seat-icon">
              <span v-if="status === 'free'">🟢</span>
              <span v-else-if="status === 'occupied'">🔴</span>
              <span v-else>🟡</span>
            </div>
          </div>
        </div>
        <el-empty v-else-if="!loading" description="暂无座位数据" />

        <div style="margin-top: 20px; text-align: center">
          <el-button type="primary" size="large" @click="handleBooking" :disabled="!selectedSeat || bookingLoading">
            预约座位 {{ selectedSeat || '' }}
          </el-button>
        </div>
      </el-card>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import Navbar from '../../components/Navbar.vue'
import BgCarousel from '../../components/BgCarousel.vue'
import { getRooms, getSeatStatus } from '../../api/room'
import { createBooking } from '../../api/booking'

const bgImages = ref([
  '/uploads/bg1.png',
  '/uploads/bg2.png',
  '/uploads/bg3.png',
  '/uploads/bg4.png',
])

const route = useRoute()
const router = useRouter()
const rooms = ref([])
const roomDetail = ref(null)
const seats = ref({})
const selectedSeat = ref(null)
const bookingLoading = ref(false)
const loading = ref(false)

const query = reactive({
  roomId: Number(route.params.id),
  dayOffset: 0,
})

const dayOptions = computed(() => {
  const labels = ['今天', '明天', '后天', '大后天']
  return [0, 1, 2, 3].map((offset, i) => ({
    value: offset,
    label: labels[i],
  }))
})

async function loadSeats() {
  selectedSeat.value = null
  loading.value = true
  try {
    const res = await getSeatStatus(query.roomId, query.dayOffset)
    seats.value = res.data
    roomDetail.value = rooms.value.find(r => r.id === query.roomId)
  } catch (e) {}
  loading.value = false
}

function selectSeat(seatNum, status) {
  if (status === 'free') {
    selectedSeat.value = seatNum
  }
}

async function handleBooking() {
  bookingLoading.value = true
  try {
    await createBooking({
      roomId: query.roomId,
      seatNumber: Number(selectedSeat.value),
      dayOffset: query.dayOffset,
    })
    ElMessage.success('预约成功，请在签到时间内扫码签到')
    router.push('/recording')
  } catch (e) {
  } finally {
    bookingLoading.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getRooms()
    rooms.value = res.data
    loadSeats()
  } catch (e) {}
})
</script>

<style scoped>
.seat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
}
.seat-item {
  border: 2px solid #ddd;
  border-radius: 8px;
  padding: 12px 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}
.seat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.seat-free {
  background-color: #f0f9eb;
  border-color: #67c23a;
}
.seat-occupied {
  background-color: #fef0f0;
  border-color: #f56c6c;
  cursor: not-allowed;
  opacity: 0.7;
}
.seat-leave {
  background-color: #fdf6ec;
  border-color: #e6a23c;
  cursor: not-allowed;
  opacity: 0.7;
}
.seat-selected {
  border-color: #409eff;
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 2px 12px rgba(64,158,255,0.4);
}
.seat-number {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 4px;
}
.seat-icon {
  font-size: 14px;
}
</style>
