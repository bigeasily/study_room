<template>
  <div>
    <div style="display: flex; justify-content: space-between">
      <h2>警告管理</h2>
      <el-button type="primary" @click="dialogVisible = true">添加警告</el-button>
    </div>

    <el-table :data="warnings" style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column prop="studentName" label="学生" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column label="创建时间" width="180">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="添加警告" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="学生">
          <el-select v-model="form.studentId" filterable placeholder="请选择学生">
            <el-option v-for="s in students" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" />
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
import { ElMessage } from 'element-plus'
import { getAdminWarnings, createAdminWarning, getAdminStudents } from '../../api/admin'
import { formatDate } from '../../utils/format'

const warnings = ref([])
const students = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)

const form = reactive({ studentId: '', title: '', content: '' })

async function loadData() {
  loading.value = true
  try {
    const [res1, res2] = await Promise.all([getAdminWarnings(), getAdminStudents()])
    warnings.value = res1.data
    students.value = res2.data
  } catch (e) {}
  loading.value = false
}

async function handleSave() {
  if (!form.studentId || !form.title) {
    ElMessage.warning('请填写完整信息')
    return
  }
  saving.value = true
  try {
    await createAdminWarning(form)
    ElMessage.success('添加成功')
    dialogVisible.value = false
    form.studentId = ''
    form.title = ''
    form.content = ''
    loadData()
  } catch (e) {}
  saving.value = false
}

onMounted(loadData)
</script>
