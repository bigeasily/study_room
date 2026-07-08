<template>
  <div>
    <div style="display: flex; justify-content: space-between">
      <h2>自习室管理</h2>
      <el-button type="primary" @click="dialogVisible = true">添加自习室</el-button>
    </div>

    <el-table :data="rooms" style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="seatCount" label="座位数" />
      <el-table-column prop="isActive" label="状态" width="100">
        <template #default="{ row }">
          <el-switch
            v-model="row.isActive"
            :loading="row._switching"
            @change="toggleStatus(row)"
            active-text="启用"
            inactive-text="禁用"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="editRoom(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑自习室' : '添加自习室'" width="450px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="图片">
          <div style="display: flex; align-items: center; gap: 12px">
            <img v-if="photoUrl" :src="photoUrl" style="width: 80px; height: 60px; object-fit: cover; border-radius: 4px" />
            <el-upload :show-file-list="false" :before-upload="beforeUpload" :http-request="uploadPhoto">
              <el-button size="small" type="primary">选择图片</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="座位数">
          <el-input-number v-model="form.seatCount" :min="1" />
        </el-form-item>
        <el-form-item label="状态" v-if="isEdit">
          <el-switch v-model="form.isActive" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminRooms, createAdminRoom, updateAdminRoom, deleteAdminRoom } from '../../api/admin'
import request from '../../api/request'

const rooms = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const form = reactive({
  name: '',
  seatCount: 20,
  isActive: true,
  photo: '',
})

const photoUrl = computed(() => form.photo ? `/uploads/${form.photo}` : '')

function beforeUpload(file) {
  return file.type.startsWith('image/')
}

async function uploadPhoto({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  try {
    const res = await request.post('/upload', fd)
    if (res.code === 200) form.photo = res.data.filename
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

async function loadRooms() {
  loading.value = true
  try {
    const res = await getAdminRooms()
    rooms.value = (res.data || []).map(r => ({ ...r, _switching: false }))
  } catch (e) {}
  loading.value = false
}

function editRoom(row) {
  isEdit.value = true
  editId.value = row.id
  form.name = row.name
  form.seatCount = row.seatCount
  form.isActive = row.isActive
  form.photo = row.photo || ''
  dialogVisible.value = true
}

async function toggleStatus(row) {
  row._switching = true
  try {
    await updateAdminRoom(row.id, { isActive: row.isActive })
    ElMessage.success(row.isActive ? '自习室已启用' : '自习室已禁用')
  } catch (e) {
    row.isActive = !row.isActive
  }
  row._switching = false
}

async function handleSave() {
  saving.value = true
  try {
    if (isEdit.value) {
      await updateAdminRoom(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createAdminRoom(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadRooms()
  } catch (e) {}
  saving.value = false
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除该自习室吗？')
    await deleteAdminRoom(id)
    ElMessage.success('删除成功')
    loadRooms()
  } catch (e) {
    if (e !== 'cancel') {}
  }
}

onMounted(loadRooms)
</script>
