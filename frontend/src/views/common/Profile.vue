<template>
  <div class="profile">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>个人资料</h2>
    </div>

    <el-row :gutter="20">
      <!-- 基本信息 -->
      <el-col :span="16">
        <el-card class="profile-card">
          <template #header>
            <div class="card-header">
              <span>基本信息</span>
              <el-button
                v-if="!editing"
                type="primary"
                @click="startEdit"
              >
                编辑
              </el-button>
              <div v-else class="edit-actions">
                <el-button @click="cancelEdit">取消</el-button>
                <el-button type="primary" @click="saveProfile" :loading="saving">
                  保存
                </el-button>
              </div>
            </div>
          </template>

          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileFormRules"
            label-width="100px"
            :disabled="!editing"
          >
            <el-form-item label="用户名" prop="username">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="角色" prop="role">
              <el-tag :type="profileForm.role === 'ADMIN' ? 'danger' : 'primary'">
                {{ profileForm.role === 'ADMIN' ? '管理员' : '学生' }}
              </el-tag>
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input
                v-model="profileForm.email"
                placeholder="请输入邮箱地址"
              />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input
                v-model="profileForm.phone"
                placeholder="请输入手机号码"
              />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input
                v-model="profileForm.realName"
                placeholder="请输入真实姓名"
              />
            </el-form-item>
            <el-form-item label="学号/工号" prop="studentId" v-if="profileForm.role === 'STUDENT'">
              <el-input
                v-model="profileForm.studentId"
                placeholder="请输入学号"
              />
            </el-form-item>
            <el-form-item label="注册时间">
              <span>{{ profileForm.createTime }}</span>
            </el-form-item>
            <el-form-item label="最后登录">
              <span>{{ profileForm.lastLoginTime }}</span>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 修改密码 -->
        <el-card class="password-card">
          <template #header>
            <span>修改密码</span>
          </template>

          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordFormRules"
            label-width="100px"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入当前密码"
                show-password
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="changingPassword">
                修改密码
              </el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 侧边栏信息 -->
      <el-col :span="8">
        <!-- 头像和基本信息 -->
        <el-card class="avatar-card">
          <div class="avatar-section">
            <el-avatar :size="100" :src="profileForm.avatar">
              {{ profileForm.username?.charAt(0)?.toUpperCase() }}
            </el-avatar>
            <div class="avatar-info">
              <h3>{{ profileForm.realName || profileForm.username }}</h3>
              <p class="role-tag">
                <el-tag :type="profileForm.role === 'ADMIN' ? 'danger' : 'primary'">
                  {{ profileForm.role === 'ADMIN' ? '管理员' : '学生' }}
                </el-tag>
              </p>
            </div>
            <el-button type="primary" @click="uploadAvatar">
              更换头像
            </el-button>
          </div>
        </el-card>

        <!-- 统计信息 -->
        <el-card class="stats-card" v-if="profileForm.role === 'STUDENT'">
          <template #header>
            <span>我的统计</span>
          </template>
          <div class="stats-list">
            <div class="stat-item">
              <div class="stat-label">总预约次数</div>
              <div class="stat-value">{{ userStats.totalBookings }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">活跃预约</div>
              <div class="stat-value">{{ userStats.activeBookings }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">已完成</div>
              <div class="stat-value">{{ userStats.completedBookings }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">已取消</div>
              <div class="stat-value">{{ userStats.cancelledBookings }}</div>
            </div>
          </div>
        </el-card>

        <!-- 最近活动 -->
        <el-card class="activity-card">
          <template #header>
            <span>最近活动</span>
          </template>
          <div class="activity-list">
            <div
              v-for="activity in recentActivities"
              :key="activity.id"
              class="activity-item"
            >
              <div class="activity-icon">
                <el-icon :color="getActivityColor(activity.type)">
                  <component :is="getActivityIcon(activity.type)" />
                </el-icon>
              </div>
              <div class="activity-content">
                <div class="activity-text">{{ activity.description }}</div>
                <div class="activity-time">{{ activity.time }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 头像上传对话框 -->
    <el-dialog v-model="showAvatarDialog" title="更换头像" width="400px">
      <el-upload
        class="avatar-uploader"
        action="#"
        :show-file-list="false"
        :before-upload="beforeAvatarUpload"
        :http-request="uploadAvatarFile"
      >
        <img v-if="newAvatar" :src="newAvatar" class="avatar-preview" />
        <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
      </el-upload>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAvatar" :disabled="!newAvatar">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  Plus,
  Calendar,
  Check,
  Close,
  User,
  Setting
} from '@element-plus/icons-vue'

// Store
const userStore = useUserStore()

// 响应式数据
const editing = ref(false)
const saving = ref(false)
const changingPassword = ref(false)
const showAvatarDialog = ref(false)
const newAvatar = ref('')
const profileFormRef = ref()
const passwordFormRef = ref()

// 个人资料表单
const profileForm = reactive({
  username: '',
  role: '',
  email: '',
  phone: '',
  realName: '',
  studentId: '',
  avatar: '',
  createTime: '',
  lastLoginTime: ''
})

// 原始数据备份
const originalProfile = reactive({})

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 用户统计
const userStats = reactive({
  totalBookings: 0,
  activeBookings: 0,
  completedBookings: 0,
  cancelledBookings: 0
})

// 最近活动
const recentActivities = ref([])

// 表单验证规则
const profileFormRules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const passwordFormRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 方法
const loadProfile = async () => {
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const mockProfile = {
      username: userStore.user?.username || 'user001',
      role: userStore.user?.role || 'STUDENT',
      email: 'user001@example.com',
      phone: '13800138000',
      realName: '张三',
      studentId: '2021001001',
      avatar: '',
      createTime: '2023-09-01 10:00:00',
      lastLoginTime: '2024-01-15 14:30:00'
    }
    
    Object.assign(profileForm, mockProfile)
    Object.assign(originalProfile, mockProfile)
    
    // 加载统计数据
    if (profileForm.role === 'STUDENT') {
      Object.assign(userStats, {
        totalBookings: 25,
        activeBookings: 2,
        completedBookings: 20,
        cancelledBookings: 3
      })
    }
    
    // 加载最近活动
    recentActivities.value = [
      {
        id: 1,
        type: 'booking',
        description: '预约了房间 A101',
        time: '2024-01-15 14:30'
      },
      {
        id: 2,
        type: 'login',
        description: '登录系统',
        time: '2024-01-15 09:00'
      },
      {
        id: 3,
        type: 'cancel',
        description: '取消了房间 B202 的预约',
        time: '2024-01-14 16:20'
      }
    ]
  } catch (error) {
    ElMessage.error('加载个人资料失败')
  }
}

const startEdit = () => {
  editing.value = true
}

const cancelEdit = () => {
  editing.value = false
  Object.assign(profileForm, originalProfile)
}

const saveProfile = async () => {
  try {
    await profileFormRef.value.validate()
    saving.value = true
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    Object.assign(originalProfile, profileForm)
    editing.value = false
    ElMessage.success('个人资料更新成功')
  } catch (error) {
    console.error('保存个人资料失败:', error)
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    changingPassword.value = true
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    resetPasswordForm()
    ElMessage.success('密码修改成功')
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    changingPassword.value = false
  }
}

const resetPasswordForm = () => {
  Object.assign(passwordForm, {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
  passwordFormRef.value?.resetFields()
}

const uploadAvatar = () => {
  showAvatarDialog.value = true
  newAvatar.value = ''
}

const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('头像图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB!')
    return false
  }
  return true
}

const uploadAvatarFile = (options) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    newAvatar.value = e.target.result
  }
  reader.readAsDataURL(options.file)
}

const saveAvatar = async () => {
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    profileForm.avatar = newAvatar.value
    originalProfile.avatar = newAvatar.value
    showAvatarDialog.value = false
    ElMessage.success('头像更新成功')
  } catch (error) {
    ElMessage.error('头像更新失败')
  }
}

const getActivityIcon = (type) => {
  const iconMap = {
    'booking': Calendar,
    'login': User,
    'cancel': Close,
    'complete': Check,
    'setting': Setting
  }
  return iconMap[type] || Calendar
}

const getActivityColor = (type) => {
  const colorMap = {
    'booking': '#409eff',
    'login': '#67c23a',
    'cancel': '#f56c6c',
    'complete': '#67c23a',
    'setting': '#e6a23c'
  }
  return colorMap[type] || '#909399'
}

// 生命周期
onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.profile-card,
.password-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.edit-actions {
  display: flex;
  gap: 10px;
}

.avatar-card {
  margin-bottom: 20px;
}

.avatar-section {
  text-align: center;
}

.avatar-section .el-avatar {
  margin-bottom: 15px;
}

.avatar-info h3 {
  margin: 0 0 5px 0;
  color: #303133;
}

.role-tag {
  margin: 0 0 15px 0;
}

.stats-card {
  margin-bottom: 20px;
}

.stats-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-label {
  color: #606266;
  font-size: 14px;
}

.stat-value {
  color: #303133;
  font-weight: bold;
  font-size: 16px;
}

.activity-card {
  margin-bottom: 20px;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.activity-icon {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.activity-content {
  flex: 1;
}

.activity-text {
  color: #303133;
  font-size: 14px;
  margin-bottom: 5px;
}

.activity-time {
  color: #909399;
  font-size: 12px;
}

.avatar-uploader {
  display: flex;
  justify-content: center;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: 0.2s;
  width: 178px;
  height: 178px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.avatar-preview {
  width: 178px;
  height: 178px;
  object-fit: cover;
}

@media (max-width: 768px) {
  .profile {
    padding: 10px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .edit-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>