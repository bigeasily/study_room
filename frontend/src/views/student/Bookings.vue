<template>
  <div style="position: relative; min-height: 100vh">
    <BgCarousel :images="bgImages" />
    <div style="position: relative; z-index: 1">
      <Navbar />
      <div style="padding: 20px; max-width: 1200px; margin: 0 auto">
        <h2>选择自习室</h2>
      <el-row :gutter="20">
        <el-col :span="8" v-for="room in rooms" :key="room.id" style="margin-bottom: 20px">
          <el-card :body-style="{ padding: '0px' }" shadow="hover" @click="$router.push(`/seat/${room.id}`)" style="cursor: pointer">
            <div
              style="height: 150px; display: flex; align-items: center; justify-content: center; color: white; font-size: 24px; overflow: hidden; background-color: #409eff; position: relative"
            >
              <img v-if="room.photo" :src="'/uploads/' + room.photo"
                   style="width: 100%; height: 100%; object-fit: cover; position: absolute" />
              <span v-if="!room.photo" style="position: relative">{{ room.name }}</span>
            </div>
            <div style="padding: 14px">
              <span>{{ room.name }}</span>
              <div style="margin-top: 8px; color: #999">
                <span>总座位：{{ room.seatCount }}</span>
                <span style="margin-left: 16px; color: #67c23a">空闲：{{ room.availableCount }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="rooms.length === 0" description="暂无自习室" />
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '../../components/Navbar.vue'
import BgCarousel from '../../components/BgCarousel.vue'
import { getRooms } from '../../api/room'

const bgImages = ref([
  '/uploads/bg1.png',
  '/uploads/bg2.png',
  '/uploads/bg3.png',
  '/uploads/bg4.png',
])

const rooms = ref([])

onMounted(async () => {
  try {
    const res = await getRooms()
    rooms.value = res.data
  } catch (e) {}
})
</script>
