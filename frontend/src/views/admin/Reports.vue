<template>
  <div>
    <h2>数据报表</h2>

    <el-row :gutter="20" style="margin-top: 16px">
      <el-col :span="12">
        <el-card>
          <template #header>近30天预约趋势</template>
          <div ref="dailyChart" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>各自习室预约量排名</template>
          <div ref="roomChart" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>违约排行</template>
      <el-table :data="violations" v-loading="loading" v-if="violations.length > 0">
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="name" label="学生" />
        <el-table-column prop="count" label="违约次数" width="120" />
      </el-table>
      <el-empty v-else description="暂无违约记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDailyStats, getRoomStats, getViolationStats } from '../../api/admin'

const dailyChart = ref(null)
const roomChart = ref(null)
const violations = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const [dailyRes, roomRes, violRes] = await Promise.all([
      getDailyStats(), getRoomStats(), getViolationStats()
    ])

    violations.value = violRes.data || []

    nextTick(() => {
      // 折线图
      const d = echarts.init(dailyChart.value)
      const dates = (dailyRes.data || []).map(i => i.date.slice(5, 10))
      const counts = (dailyRes.data || []).map(i => i.count)
      d.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: dates, axisLabel: { rotate: 45 } },
        yAxis: { type: 'value' },
        series: [{ type: 'line', data: counts, smooth: true, lineStyle: { color: '#409eff' }, areaStyle: { color: 'rgba(64,158,255,0.15)' } }],
        grid: { left: 50, right: 20, bottom: 60 },
      })

      // 柱状图
      const r = echarts.init(roomChart.value)
      const names = (roomRes.data || []).map(i => i.name)
      const nums = (roomRes.data || []).map(i => i.count)
      r.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: names },
        yAxis: { type: 'value', min: 0, axisLabel: { formatter: '{value}' } },
        series: [{ type: 'bar', data: nums, itemStyle: { color: '#67c23a' } }],
        grid: { left: 50, right: 20, bottom: 60 },
      })
    })
  } catch (e) {}
  loading.value = false
})
</script>
