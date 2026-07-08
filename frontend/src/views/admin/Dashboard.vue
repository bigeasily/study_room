<template>
  <div>
    <h2>控制台</h2>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6" v-for="item in stats" :key="item.label">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 36px; color: #409eff; font-weight: bold">{{ item.value }}</div>
            <div style="color: #999; margin-top: 8px">{{ item.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>今日实时占用</span>
              <el-select v-model="roomFilter" clearable placeholder="全部自习室" size="small" style="width: 140px" @change="filterActive">
                <el-option v-for="r in roomOptions" :key="r" :label="r" :value="r" />
              </el-select>
            </div>
          </template>
          <el-table :data="filteredActive" v-loading="loading" size="small" max-height="280">
            <el-table-column prop="roomName" label="自习室" />
            <el-table-column prop="studentName" label="学生" />
            <el-table-column prop="seatNumber" label="座位" width="60" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === '已签到' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && activeBookings.length === 0" description="当前没有占用" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>违约排行 Top5</template>
          <el-table :data="violations" v-loading="loading" size="small" max-height="280">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="name" label="学生" />
            <el-table-column prop="count" label="违约次数" width="100" />
          </el-table>
          <el-empty v-if="!loading && violations.length === 0" description="暂无违约" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardStats, getActiveBookings, getViolationStats } from '../../api/admin'

const stats = ref([])
const activeBookings = ref([])
const filteredActive = ref([])
const violations = ref([])
const loading = ref(false)
const roomFilter = ref('')
const roomOptions = ref([])

function filterActive() {
  if (!roomFilter.value) {
    filteredActive.value = activeBookings.value
  } else {
    filteredActive.value = activeBookings.value.filter(b => b.roomName === roomFilter.value)
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const [statRes, activeRes, violRes] = await Promise.all([
      getDashboardStats(), getActiveBookings(), getViolationStats()
    ])
    const d = statRes.data
    stats.value = [
      { label: '学生总数', value: d.studentCount },
      { label: '自习室数量', value: d.roomCount },
      { label: '预约总数', value: d.bookingCount },
      { label: '今日已签到', value: d.checkedInCount },
    ]
    activeBookings.value = activeRes.data || []
    filteredActive.value = activeBookings.value
    roomOptions.value = [...new Set(activeBookings.value.map(b => b.roomName))]
    violations.value = (violRes.data || []).slice(0, 5)
  } catch (e) {}
  loading.value = false
})
</script>
