<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center">
      <h2>实时占用</h2>
      <el-button @click="loadData" :loading="loading">刷新</el-button>
    </div>

    <el-table :data="bookings" style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column prop="roomName" label="自习室" />
      <el-table-column prop="studentName" label="学生" />
      <el-table-column prop="seatNumber" label="座位号" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="bookingDate" label="预约日期" />
    </el-table>

    <el-empty v-if="!loading && bookings.length === 0" description="当前没有占用中的座位" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getActiveBookings } from '../../api/admin'
import { formatDate } from '../../utils/format'

const bookings = ref([])
const loading = ref(false)

function tagType(status) {
  const map = { '已签到': 'success', '已签退': 'info', '暂离': 'warning', '已取消': 'info', '未签到': 'danger', '预约': 'primary' }
  return map[status] || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getActiveBookings()
    bookings.value = res.data || []
  } catch (e) {}
  loading.value = false
}

onMounted(loadData)
</script>
