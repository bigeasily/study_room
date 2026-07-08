<template>
  <div>
    <div style="display: flex; justify-content: space-between">
      <h2>公告管理</h2>
      <el-button type="primary" @click="dialogVisible = true">添加公告</el-button>
    </div>

    <el-table :data="announcements" style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column label="置顶" width="70">
        <template #default="{ row }">
          <el-tag v-if="row.isPinned" type="danger" size="small">置顶</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column label="创建时间" width="180">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="togglePinned(row)">{{ row.isPinned ? '取消置顶' : '置顶' }}</el-button>
          <el-button size="small" @click="editItem(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '添加公告'" width="500px">
      <el-form :model="form" label-width="60px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.isPinned" active-text="是" inactive-text="否" />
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
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminAnnouncements, createAdminAnnouncement, updateAdminAnnouncement, deleteAdminAnnouncement } from '../../api/admin'
import { formatDate } from '../../utils/format'

const announcements = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const form = reactive({ title: '', content: '', isPinned: false })

async function loadData() {
  loading.value = true
  try {
    const res = await getAdminAnnouncements()
    announcements.value = res.data
  } catch (e) {}
  loading.value = false
}

function editItem(row) {
  isEdit.value = true
  editId.value = row.id
  form.title = row.title
  form.content = row.content
  form.isPinned = row.isPinned
  dialogVisible.value = true
}

async function togglePinned(row) {
  try {
    await updateAdminAnnouncement(row.id, { isPinned: !row.isPinned })
    ElMessage.success(row.isPinned ? '已取消置顶' : '已置顶')
    loadData()
  } catch (e) {}
}

async function handleSave() {
  saving.value = true
  try {
    if (isEdit.value) {
      await updateAdminAnnouncement(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createAdminAnnouncement(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {}
  saving.value = false
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除吗？')
    await deleteAdminAnnouncement(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {}
}

onMounted(loadData)
</script>
