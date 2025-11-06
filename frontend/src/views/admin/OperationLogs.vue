<template>
  <div class="operation-logs">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>操作日志</h2>
      <div class="header-right">
      </div>
    </div>

    <!-- 搜索和筛选（基于前端过滤） -->
    <el-card class="filter-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户ID">
          <el-input v-model.number="searchForm.userId" placeholder="输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-input v-model="searchForm.action" placeholder="输入操作类型关键词" clearable />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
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

    <!-- 日志表格 -->
    <el-card class="table-card">
      <div class="table-header">
        <div class="table-title">操作日志列表</div>
        <div class="table-actions">
          <el-button @click="refreshLogs">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="pageData" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <!-- 兼容后端序列化命名：可能是 user_id（Map输出）或 userId（实体序列化） -->
        <el-table-column label="用户ID" width="120">
          <template #default="{ row }">
            {{ row.user_id ?? row.userId ?? '-' }}
          </template>
        </el-table-column>
        <el-table-column label="用户名" width="180">
          <template #default="{ row }">
            {{ deriveUsername(row) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="action" label="操作类型" width="120" />
        <el-table-column prop="detail" label="操作详情" min-width="360" show-overflow-tooltip />
        <el-table-column label="操作时间" width="200">
          <template #default="{ row }">
            {{ formatDateTime(row.time) }}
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
  </div>
  
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import operationLogApi from '@/api/operationLog'
import { getUserSimpleList } from '@/api/user'

// 加载状态
const loading = ref(false)

// 全量数据列表（后端返回）
const logList = ref([])

// 用户ID到用户名映射
const userMap = ref({})

// 搜索表单（仅使用表字段）
const searchForm = reactive({
  userId: null,
  action: '',
  dateRange: []
})

// 分页信息（前端分页）
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 过滤后的分页数据
const pageData = computed(() => {
  // 过滤
  let filtered = [...logList.value]
  if (searchForm.userId) {
    // 兼容后端返回的字段命名（user_id 或 userId）
    filtered = filtered.filter(item => (item.user_id ?? item.userId) === Number(searchForm.userId))
  }
  if (searchForm.action) {
    const kw = searchForm.action.toLowerCase()
    filtered = filtered.filter(item => String(item.action || '').toLowerCase().includes(kw))
  }
  if (searchForm.dateRange && searchForm.dateRange.length === 2) {
    const start = new Date(searchForm.dateRange[0]).getTime()
    const end = new Date(searchForm.dateRange[1]).getTime()
    filtered = filtered.filter(item => {
      const t = new Date(item.time).getTime()
      return t >= start && t <= end
    })
  }
  // 分页
  pagination.total = filtered.length
  const startIdx = (pagination.page - 1) * pagination.size
  return filtered.slice(startIdx, startIdx + pagination.size)
})

/**
 * 加载日志列表（调用后端 /logs）
 */
const loadLogs = async () => {
  loading.value = true
  try {
    const list = await operationLogApi.listLogs()
    logList.value = Array.isArray(list) ? list : []
    pagination.total = logList.value.length
  } catch (e) {
    ElMessage.error('加载日志列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 加载用户映射（管理员）
 * 仅使用 user 表字段，构建 { id: username }
 */
const loadUserMap = async () => {
  try {
    const users = await getUserSimpleList()
    const map = {}
    (users || []).forEach(u => {
      map[u.id] = u.username
    })
    userMap.value = map
  } catch (e) {
    // 失败不影响页面基本功能
    console.warn('加载用户映射失败', e)
  }
}

// 根据用户ID获取用户名
const getUsernameById = (userId) => {
  if (!userId && userId !== 0) return ''
  return userMap.value[userId] || ''
}

// 从详情字段中回退解析用户名（当映射未取到时）
const parseUsernameFromDetail = (detail) => {
  if (!detail) return ''
  // 常见格式示例：
  // "学生 456 预约了 自习室 C301 2025-11-05 10:20-11:20"
  // "学生 张三 取消了 预约 C301"
  // "管理员 admin1 新建了自习室 A101"
  const patterns = [
    /学生\s+(\S+)\s+预约了/,
    /学生\s+(\S+)\s+取消了/,
    /管理员\s+(\S+)\s+/,
  ]
  for (const p of patterns) {
    const m = String(detail).match(p)
    if (m && m[1]) return m[1]
  }
  return ''
}

// 综合获取用户名：优先映射，其次尝试从详情解析
const deriveUsername = (row) => {
  const id = row.user_id ?? row.userId
  return getUsernameById(id) || parseUsernameFromDetail(row.detail)
}

// 统一时间格式化显示：YYYY-MM-DD HH:mm:ss
const pad = (n) => (n < 10 ? `0${n}` : `${n}`)
const formatDateTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  if (Number.isNaN(d.getTime())) return String(t)
  const Y = d.getFullYear()
  const M = pad(d.getMonth() + 1)
  const D = pad(d.getDate())
  const h = pad(d.getHours())
  const m = pad(d.getMinutes())
  const s = pad(d.getSeconds())
  return `${Y}-${M}-${D} ${h}:${m}:${s}`
}

const handleSearch = () => {
  pagination.page = 1
}

const resetSearch = () => {
  Object.assign(searchForm, { userId: null, action: '', dateRange: [] })
  pagination.page = 1
}

const refreshLogs = () => {
  loadLogs()
}

const handleCurrentChange = (page) => {
  pagination.page = page
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
}

onMounted(async () => {
  await loadUserMap()
  await loadLogs()
})
</script>

<style scoped>
.operation-logs { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.filter-card { margin-bottom: 20px; }
.table-card { margin-bottom: 20px; }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; }
.pagination-wrapper { display: flex; justify-content: center; margin-top: 20px; }
</style>
