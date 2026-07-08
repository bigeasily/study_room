<template>
  <div style="position: relative; min-height: 100vh">
    <BgCarousel :images="bgImages" />
    <div style="position: relative; z-index: 1">
      <Navbar />
      <div style="padding: 20px; max-width: 1200px; margin: 0 auto">
        <h2 style="color: #fff; text-shadow: 0 2px 4px rgba(0,0,0,0.5)">系统公告</h2>
        <el-timeline v-if="announcements.length > 0">
          <el-timeline-item
            v-for="item in announcements"
            :key="item.id"
            :timestamp="formatTime(item.createdAt)"
            placement="top"
            :type="item.isPinned ? 'danger' : ''"
          >
            <el-card>
              <h4>
                <el-tag v-if="item.isPinned" type="danger" size="small" style="margin-right: 8px">置顶</el-tag>
                {{ item.title }}
              </h4>
              <p style="white-space: pre-line">{{ item.content }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无公告" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '../../components/Navbar.vue'
import BgCarousel from '../../components/BgCarousel.vue'
import { getAnnouncements } from '../../api/announcement'
import { formatDate } from '../../utils/format'

const bgImages = ref([
  '/uploads/bg1.png',
  '/uploads/bg2.png',
  '/uploads/bg3.png',
  '/uploads/bg4.png',
])

function formatTime(t) {
  return formatDate(t)
}

const announcements = ref([])

onMounted(async () => {
  try {
    const res = await getAnnouncements()
    announcements.value = res.data
  } catch (e) {}
})
</script>
