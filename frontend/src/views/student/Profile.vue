<template>
  <div style="position: relative; min-height: 100vh">
    <BgCarousel :images="bgImages" />
    <div style="position: relative; z-index: 1">
      <Navbar />
      <div style="padding: 20px; max-width: 600px; margin: 0 auto">
        <el-card>
        <template #header><span>个人资料</span></template>

        <el-form :model="profileForm" label-width="80px">
          <el-form-item label="用户名">
            <el-input v-model="profileForm.name" disabled />
          </el-form-item>

          <el-form-item label="头像">
            <div style="display: flex; align-items: center; gap: 16px">
              <el-avatar :size="64" :src="avatarUrl" shape="square">
                <el-icon :size="32"><UserFilled /></el-icon>
              </el-avatar>
              <el-upload
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="uploadAvatar"
              >
                <el-button size="small" type="primary">选择头像</el-button>
              </el-upload>
            </div>
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="profileForm.gender">
              <el-radio value="男">男</el-radio>
              <el-radio value="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="年龄">
            <el-input-number v-model="profileForm.age" :min="1" :max="120" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="profileForm.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profileForm.email" />
          </el-form-item>
          <el-form-item label="注册时间">
            <el-input :value="formatDate(profileForm.createdAt)" disabled />
          </el-form-item>
          <el-form-item label="违约次数">
            <el-tag :type="profileForm.violationCount >= 3 ? 'danger' : 'warning'">
              {{ profileForm.violationCount || 0 }} 次
            </el-tag>
            <span v-if="profileForm.penaltyEnd" style="margin-left: 8px; color: #f56c6c">
              限制至 {{ formatDate(profileForm.penaltyEnd) }}
            </span>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleUpdateProfile" :loading="saving">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card style="margin-top: 20px">
        <template #header><span>修改密码</span></template>
        <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="80px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="danger" @click="handleUpdatePassword" :loading="pwdLoading">修改密码</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Navbar from '../../components/Navbar.vue'
import BgCarousel from '../../components/BgCarousel.vue'
import { getProfile, updateProfile, updatePassword } from '../../api/auth'
import { useAuthStore } from '../../stores/auth'
import { useRouter } from 'vue-router'
import { formatDate } from '../../utils/format'
import { UserFilled } from '@element-plus/icons-vue'
import request from '../../api/request'

const bgImages = ref([
  '/uploads/bg1.png',
  '/uploads/bg2.png',
  '/uploads/bg3.png',
  '/uploads/bg4.png',
])

const authStore = useAuthStore()
const router = useRouter()
const saving = ref(false)
const pwdLoading = ref(false)
const pwdFormRef = ref(null)

const profileForm = reactive({
  name: '', phone: '', email: '', gender: '', age: 0, photo: '', createdAt: '', violationCount: 0, penaltyEnd: null,
})

const avatarUrl = computed(() => {
  return profileForm.photo ? `/uploads/${profileForm.photo}` : ''
})

function beforeAvatarUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  return true
}

async function uploadAvatar({ file }) {
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await request.post('/upload', formData)
    if (res.code === 200) {
      profileForm.photo = res.data.filename
      await updateProfile({ photo: profileForm.photo })
      authStore.setPhoto(profileForm.photo)
      ElMessage.success('头像已更新')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (e) {
    ElMessage.error('上传失败: ' + (e.message || '未知错误'))
  }
}

const pwdForm = reactive({ oldPassword: '', newPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
}

onMounted(async () => {
  try {
    const res = await getProfile()
    Object.assign(profileForm, res.data)
  } catch (e) {}
})

async function handleUpdateProfile() {
  saving.value = true
  try {
    await updateProfile({ phone: profileForm.phone, email: profileForm.email, gender: profileForm.gender, age: profileForm.age })
    ElMessage.success('资料已更新')
  } catch (e) {}
  saving.value = false
}

async function handleUpdatePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await updatePassword(pwdForm)
    ElMessage.success('密码修改成功，请重新登录')
    authStore.logout()
    router.push('/login')
  } catch (e) {}
  pwdLoading.value = false
}
</script>
