<template>
  <div style="position: relative; min-height: 100vh">
    <BgCarousel :images="bgImages" />
    <div style="position: relative; z-index: 1">
      <Navbar />
      <div style="padding: 20px; max-width: 1200px; margin: 0 auto">
        <h2>警告记录</h2>
      <el-empty v-if="warnings.length === 0" description="暂无警告记录" />
      <el-timeline v-else>
        <el-timeline-item
          v-for="w in warnings"
          :key="w.id"
          :timestamp="formatDate(w.createdAt)"
          placement="top"
          type="danger"
        >
          <el-card shadow="always" style="border-left: 4px solid #f56c6c">
            <h4>{{ w.title }}</h4>
            <p>{{ w.content }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '../../components/Navbar.vue'
import BgCarousel from '../../components/BgCarousel.vue'
import { getWarnings } from '../../api/warning'
import { formatDate } from '../../utils/format'

const bgImages = ref([
  '/uploads/bg1.png',
  '/uploads/bg2.png',
  '/uploads/bg3.png',
  '/uploads/bg4.png',
])

const warnings = ref([])

onMounted(async () => {
  try {
    const res = await getWarnings()
    warnings.value = res.data
  } catch (e) {}
})
</script>
