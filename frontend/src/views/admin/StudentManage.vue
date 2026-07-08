<template>
  <div>
    <h2>学生管理</h2>
    <el-table :data="students" style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="gender" label="性别" width="60" />
      <el-table-column prop="age" label="年龄" width="60" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="违约" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.violationCount >= 3" type="danger" size="small">{{ row.violationCount }}次</el-tag>
          <span v-else>{{ row.violationCount || 0 }}次</span>
        </template>
      </el-table-column>
      <el-table-column label="注册时间">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="editStudent(row)">编辑</el-button>
          <el-button size="small" :type="row.isActive ? 'warning' : 'success'" @click="toggleActive(row)">
            {{ row.isActive ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="编辑学生" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="姓名">
          <el-input v-model="form.name" disabled />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="form.age" :min="1" :max="120" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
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
import { getAdminStudents, updateAdminStudent } from '../../api/admin'
import { formatDate } from '../../utils/format'

const students = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)
const form = reactive({ name: '', phone: '', email: '', gender: '', age: 0 })

async function loadData() {
  loading.value = true
  try {
    const res = await getAdminStudents()
    students.value = res.data
  } catch (e) {}
  loading.value = false
}

function editStudent(row) {
  editId.value = row.id
  form.name = row.name
  form.phone = row.phone || ''
  form.email = row.email || ''
  form.gender = row.gender || ''
  form.age = row.age || 0
  dialogVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    await updateAdminStudent(editId.value, { phone: form.phone, email: form.email, gender: form.gender, age: form.age })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
  saving.value = false
}

async function toggleActive(row) {
  try {
    await ElMessageBox.confirm(`确定要${row.isActive ? '禁用' : '启用'}该学生吗？`)
    await updateAdminStudent(row.id, { isActive: !row.isActive })
    ElMessage.success(row.isActive ? '已禁用' : '已启用')
    loadData()
  } catch (e) {}
}

onMounted(loadData)
</script>
