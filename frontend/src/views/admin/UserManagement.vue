<template>
  <div class="user-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>用户管理</h2>
      <div class="header-actions">
        <el-button type="primary" @click="showAddDialog = true">
          <el-icon><Plus /></el-icon>
          添加用户
        </el-button>
        <el-button @click="exportUsers">
          <el-icon><Download /></el-icon>
          导出用户
        </el-button>
      </div>
    </div>

    <!-- 统计卡片（仅展示用户总数与管理员数量） -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalUsers }}</div>
              <div class="stat-label">总用户数</div>
            </div>
            <el-icon class="stat-icon"><User /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.adminUsers }}</div>
              <div class="stat-label">管理员</div>
            </div>
            <el-icon class="stat-icon admin"><Trophy /></el-icon>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 搜索和筛选（严格使用 user 表字段：username、role、create_time） -->
    <el-card class="filter-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="请选择角色" clearable>
            <el-option label="学生" value="STUDENT" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <!-- 说明：状态字段不在 user 表，严格遵循数据库，不提供状态筛选 -->
        <el-form-item label="注册时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 用户表格（仅显示 id、username、role、create_time） -->
    <el-card class="table-card">
      <div class="table-header">
        <div class="table-title">用户列表</div>
        
      </div>

      <el-table
        v-loading="loading"
        :data="userList"
        @selection-change="handleSelectionChange"
        stripe
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">
              {{ row.role === 'ADMIN' ? '管理员' : '学生' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.create_time) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewUser(row)">查看</el-button>
            <el-button size="small" @click="editUser(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="removeUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑用户对话框（编辑仅允许更新 role 字段） -->
    <el-dialog
      v-model="showAddDialog"
      :title="editingUser ? '编辑用户' : '添加用户'"
      width="500px"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userFormRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="userForm.username"
            placeholder="请输入用户名"
            :disabled="!!editingUser"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!editingUser">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色">
            <el-option label="学生" value="STUDENT" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <!-- 说明：状态字段不在 user 表，编辑不提供状态选项 -->
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="saving">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 用户详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="用户详情" width="600px">
      <div v-if="selectedUser" class="user-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户ID">
            {{ selectedUser.id }}
          </el-descriptions-item>
          <el-descriptions-item label="用户名">
            {{ selectedUser.username }}
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="selectedUser.role === 'ADMIN' ? 'danger' : 'primary'">
              {{ selectedUser.role === 'ADMIN' ? '管理员' : '学生' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">
            {{ selectedUser.create_time }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 说明：预约历史不属于 user 表字段，此处不展示 -->
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User,
  UserFilled,
  Plus,
  Download,
  Search,
  Refresh,
  Trophy
} from '@element-plus/icons-vue'
import { getUserSimpleList, updateUserRole as apiUpdateUserRole, deleteUser as apiDeleteUser } from '@/api/user'
import { register as registerUser } from '@/api/auth'

// 响应式数据
const loading = ref(false)
const saving = ref(false)
const showAddDialog = ref(false)
const showDetailDialog = ref(false)
const editingUser = ref(null)
const selectedUser = ref(null)
const selectedUsers = ref([])
const userFormRef = ref()

// 统计数据
const stats = reactive({
  totalUsers: 0,
  adminUsers: 0
})

// 搜索表单
const searchForm = reactive({
  username: '',
  role: '',
  dateRange: []
})

// 用户表单
const userForm = reactive({
  username: '',
  password: '',
  role: 'STUDENT'
})

// 表单验证规则
const userFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 用户列表
const userList = ref([])
const allUsers = ref([])

// 日期格式化（展示 YYYY-MM-DD HH:mm:ss），后端返回为 ISO 字符串
const formatDate = (val) => {
  if (!val) return ''
  const d = new Date(val)
  const pad = (n) => String(n).padStart(2, '0')
  const Y = d.getFullYear()
  const M = pad(d.getMonth() + 1)
  const D = pad(d.getDate())
  const h = pad(d.getHours())
  const m = pad(d.getMinutes())
  const s = pad(d.getSeconds())
  return `${Y}-${M}-${D} ${h}:${m}:${s}`
}

// 本地筛选与分页（只依据用户表字段）
const applyLocalFilters = () => {
  let filtered = [...allUsers.value]
  if (searchForm.username) {
    const kw = searchForm.username.toLowerCase()
    filtered = filtered.filter(u => String(u.username || '').toLowerCase().includes(kw))
  }
  if (searchForm.role) {
    filtered = filtered.filter(u => u.role === searchForm.role)
  }
  if (searchForm.dateRange && searchForm.dateRange.length === 2) {
    const start = new Date(searchForm.dateRange[0]).getTime()
    const end = new Date(searchForm.dateRange[1]).getTime()
    filtered = filtered.filter(u => {
      const t = new Date(u.create_time).getTime()
      return t >= start && t <= end
    })
  }
  pagination.total = filtered.length
  const startIdx = (pagination.page - 1) * pagination.size
  userList.value = filtered.slice(startIdx, startIdx + pagination.size)
}

// 方法
const loadUsers = async () => {
  loading.value = true
  try {
    const list = await getUserSimpleList()
    allUsers.value = Array.isArray(list) ? list : []
    stats.totalUsers = allUsers.value.length
    stats.adminUsers = allUsers.value.filter(u => u.role === 'ADMIN').length
    applyLocalFilters()
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  applyLocalFilters()
}

const resetSearch = () => {
  Object.assign(searchForm, {
    username: '',
    role: '',
    dateRange: []
  })
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedUsers.value = selection
}

const handleSizeChange = (size) => {
  pagination.size = size
  applyLocalFilters()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  applyLocalFilters()
}

const viewUser = (user) => {
  selectedUser.value = user
  showDetailDialog.value = true
}

const editUser = (user) => {
  editingUser.value = user
  Object.assign(userForm, {
    username: user.username,
    role: user.role,
    password: ''
  })
  showAddDialog.value = true
}

const saveUser = async () => {
  try {
    await userFormRef.value.validate()
    saving.value = true
    if (editingUser.value) {
      // 编辑场景：仅允许更新角色
      await apiUpdateUserRole(editingUser.value.id, userForm.role)
      ElMessage.success('用户角色已更新')
      showAddDialog.value = false
      resetUserForm()
      editingUser.value = null
      await loadUsers()
    } else {
      // 新增场景：走注册接口
      const payload = {
        username: userForm.username,
        password: userForm.password,
        confirmPassword: userForm.password,
        role: userForm.role
      }
      await registerUser(payload)
      ElMessage.success('用户创建成功')
      showAddDialog.value = false
      resetUserForm()
      await loadUsers()
    }
  } catch (error) {
    ElMessage.error(error?.message || '保存用户失败')
  } finally {
    saving.value = false
  }
}

// 删除用户（管理员）
const removeUser = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${user.username}" 吗？该操作不可恢复`,
      '删除用户',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await apiDeleteUser(user.id)
    ElMessage.success('用户删除成功')
    await loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error?.message || '用户删除失败')
    }
  }
}

const resetUserForm = () => {
  Object.assign(userForm, {
    username: '',
    password: '',
    role: 'STUDENT'
  })
  editingUser.value = null
  userFormRef.value?.resetFields()
}

// 以下功能与数据库字段不匹配，移除模拟逻辑（保持代码简洁与一致性）
// 根据当前筛选条件获取完整结果（不分页）
const getFilteredUsers = () => {
  let filtered = [...allUsers.value]
  if (searchForm.username) {
    const kw = searchForm.username.toLowerCase()
    filtered = filtered.filter(u => String(u.username || '').toLowerCase().includes(kw))
  }
  if (searchForm.role) {
    filtered = filtered.filter(u => u.role === searchForm.role)
  }
  if (searchForm.dateRange && searchForm.dateRange.length === 2) {
    const start = new Date(searchForm.dateRange[0]).getTime()
    const end = new Date(searchForm.dateRange[1]).getTime()
    filtered = filtered.filter(u => {
      const t = new Date(u.create_time).getTime()
      return t >= start && t <= end
    })
  }
  return filtered
}

// 导出用户（CSV，字段：id, username, role, create_time）
const exportUsers = () => {
  try {
    const rows = getFilteredUsers()
    if (!rows || rows.length === 0) {
      ElMessage.warning('无可导出的数据')
      return
    }
    const header = ['ID','用户名','角色','注册时间']
    const lines = rows.map(u => [
      u.id,
      // 若包含逗号或引号，CSV要求包裹并转义
      String(u.username).includes(',') || String(u.username).includes('"')
        ? '"' + String(u.username).replace(/"/g,'""') + '"'
        : String(u.username),
      u.role === 'ADMIN' ? '管理员' : '学生',
      formatDate(u.create_time)
    ].join(','))
    const csv = '\ufeff' + [header.join(','), ...lines].join('\n')
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
    const a = document.createElement('a')
    const url = URL.createObjectURL(blob)
    a.href = url
    const fileName = `用户列表_${new Date().toISOString().slice(0,10)}.csv`
    a.download = fileName
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('用户导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('用户导出失败')
  }
}

// 预约状态展示与用户管理无关，移除

// 生命周期
onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  overflow: hidden;
}

.stat-card :deep(.el-card__body) {
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  font-size: 40px;
  color: #409eff;
  opacity: 0.8;
}

.stat-icon.active {
  color: #67c23a;
}

.stat-icon.new {
  color: #e6a23c;
}

.stat-icon.admin {
  color: #f56c6c;
}

.filter-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.table-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.table-actions {
  display: flex;
  gap: 10px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.user-detail {
  padding: 10px 0;
}

.booking-history h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

@media (max-width: 768px) {
  .user-management {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .stats-cards :deep(.el-col) {
    margin-bottom: 15px;
  }
  
  .table-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .table-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
