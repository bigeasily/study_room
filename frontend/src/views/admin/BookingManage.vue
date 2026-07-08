<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center">
      <h2>预约管理</h2>
      <el-input
        v-model="search"
        placeholder="搜索自习室名称"
        clearable
        prefix-icon="Search"
        style="width: 240px"
        @input="filterBookings"
      />
    </div>

    <el-table :data="filtered" style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column prop="roomName" label="自习室" />
      <el-table-column prop="studentName" label="学生" width="100" />
      <el-table-column prop="seatNumber" label="座位号" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="使用日期" width="120">
        <template #default="{ row }">{{ row.bookingDate ? formatDate(row.bookingDate) : '' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === '预约'" size="small" type="danger" @click="handleCancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminBookings, cancelAdminBooking } from '../../api/admin'
import { formatDate } from '../../utils/format'

const bookings = ref([])
const filtered = ref([])
const loading = ref(false)
const search = ref('')

function tagType(status) {
  const map = { '已签到': 'success', '已签退': 'info', '暂离': 'warning', '已取消': 'info', '未签到': 'danger', '预约': 'primary' }
  return map[status] || 'info'
}

function filterBookings() {
  const keyword = search.value.trim().toLowerCase()
  if (!keyword) {
    filtered.value = bookings.value
    return
  }
  filtered.value = bookings.value.filter(b =>
    b.roomName.toLowerCase().includes(keyword)
  )
}

async function loadBookings() {
  loading.value = true
  try {
    const res = await getAdminBookings()
    bookings.value = res.data
    filterBookings()
  } catch (e) {}
  loading.value = false
}

async function handleCancel(id) {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？')
    await cancelAdminBooking(id)
    ElMessage.success('已取消')
    loadBookings()
  } catch (e) {}
}

onMounted(loadBookings)
</script>
