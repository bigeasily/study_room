<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center">
      <h2>签到码管理</h2>
      <div>
        <el-button type="primary" @click="handleGenerateAll" :loading="generating">一键刷新全部</el-button>
      </div>
    </div>

    <el-card style="margin-top: 16px">
      <el-form :inline="true">
        <el-form-item label="自动刷新间隔">
          <el-input-number v-model="intervalMinutes" :min="1" :max="1440" />
          <span style="margin-left: 8px">分钟</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSaveInterval" :loading="saving">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 16px">
      <el-form :inline="true">
        <el-form-item label="服务地址">
          <el-input v-model="serverUrl" placeholder="http://192.168.31.223:5173" style="width: 300px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveServerUrl">保存</el-button>
        </el-form-item>
      </el-form>
      <div style="font-size: 12px; color: #999; margin-top: -8px">
        用于生成签到二维码，请填写本机局域网 IP 地址，如 http://192.168.31.223:5173
      </div>
    </el-card>

    <el-card v-for="row in roomCodes" :key="row.roomId" style="margin-top: 16px">
      <div style="display: flex; align-items: center; justify-content: space-between">
        <div>
          <h3>{{ row.roomName }}</h3>
          <div style="display: flex; align-items: center; gap: 16px; margin-top: 8px">
            <span style="font-size: 32px; letter-spacing: 6px; font-weight: bold; color: #409eff">
              {{ row.code }}
            </span>
            <el-button size="small" type="primary" @click="handleGenerate(row.roomId)" :loading="row._loading">
              刷新
            </el-button>
          </div>
        </div>
        <div style="text-align: center">
          <canvas :ref="el => initQrCode(row.roomId, el)" style="width: 120px; height: 120px"></canvas>
          <div style="font-size: 12px; color: #999; margin-top: 4px">扫码签到</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getSignCodes, generateSignCode, getSignCodeInterval, updateSignCodeInterval } from '../../api/admin'
import QRCode from 'qrcode'

const roomCodes = ref([])
const loading = ref(false)
const generating = ref(false)
const saving = ref(false)
const intervalMinutes = ref(180)
const serverUrl = ref(localStorage.getItem('sign_code_server_url') || '')
const qrCanvasMap = {}

function initQrCode(roomId, el) {
  if (el) {
    qrCanvasMap[roomId] = el
    renderQrCode(roomId)
  }
}

function getBaseUrl() {
  const saved = serverUrl.value.trim()
  if (saved) return saved.replace(/\/+$/, '')
  return window.location.origin
}

async function renderQrCode(roomId) {
  const row = roomCodes.value.find(r => r.roomId === roomId)
  const canvas = qrCanvasMap[roomId]
  if (!row || !canvas || row.code === '未生成') return
  const url = `${getBaseUrl()}/sign-in?code=${row.code}&roomId=${roomId}`
  try {
    await QRCode.toCanvas(canvas, url, { width: 120, margin: 1 })
  } catch (e) {}
}

function saveServerUrl() {
  localStorage.setItem('sign_code_server_url', serverUrl.value.trim())
  refreshAllQrCodes()
  ElMessage.success('服务地址已更新，二维码已重新生成')
}

function refreshAllQrCodes() {
  nextTick(() => {
    roomCodes.value.forEach(r => renderQrCode(r.roomId))
  })
}

async function loadCodes() {
  loading.value = true
  try {
    const [codesRes, intervalRes] = await Promise.all([getSignCodes(), getSignCodeInterval()])
    roomCodes.value = (codesRes.data || []).map(r => ({ ...r, _loading: false }))
    intervalMinutes.value = intervalRes.data.intervalMinutes
  } catch (e) {}
  loading.value = false
}

async function handleGenerate(roomId) {
  const row = roomCodes.value.find(r => r.roomId === roomId)
  if (row) row._loading = true
  try {
    const res = await generateSignCode(roomId)
    if (row) row.code = res.data.code
    renderQrCode(roomId)
    ElMessage.success('签到码已刷新')
  } catch (e) {}
  if (row) row._loading = false
}

async function handleGenerateAll() {
  generating.value = true
  try {
    for (const room of roomCodes.value) {
      const res = await generateSignCode(room.roomId)
      room.code = res.data.code
    }
    refreshAllQrCodes()
    ElMessage.success('全部签到码已刷新')
  } catch (e) {}
  generating.value = false
}

async function handleSaveInterval() {
  saving.value = true
  try {
    const res = await updateSignCodeInterval(intervalMinutes.value)
    intervalMinutes.value = res.data.intervalMinutes
    ElMessage.success(`自动刷新间隔已设为 ${intervalMinutes.value} 分钟`)
  } catch (e) {}
  saving.value = false
}

onMounted(loadCodes)
</script>
