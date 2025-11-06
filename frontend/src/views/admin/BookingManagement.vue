<template>
  <!-- 管理端预约管理页面 - 管理所有预约记录 -->
  <div class="booking-management-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>预约管理</h2>
      <p>管理系统中的所有预约记录</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-section">
      <el-col :xs="12" :sm="6">
        <el-card class="stats-card today">
          <div class="stats-content">
            <div class="stats-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ todayBookings }}</div>
              <div class="stats-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="6">
        <el-card class="stats-card active">
          <div class="stats-content">
            <div class="stats-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ activeBookings }}</div>
              <div class="stats-label">进行中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="6">
        <el-card class="stats-card completed">
          <div class="stats-content">
            <div class="stats-icon">
              <el-icon><SuccessFilled /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ completedBookings }}</div>
              <div class="stats-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="6">
        <el-card class="stats-card cancelled">
          <div class="stats-content">
            <div class="stats-icon">
              <el-icon><CloseBold /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ cancelledBookings }}</div>
              <div class="stats-label">已取消</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选和操作区域 -->
    <el-card class="filter-card" shadow="never">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="用户">
          <el-input
            v-model="searchForm.user_id"
            placeholder="请输入学生姓名或用户ID"
            clearable
            @clear="applyLocalFilters"
            @keyup.enter="applyLocalFilters"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="房间">
          <el-select
            v-model="searchForm.room_id"
            placeholder="请选择房间"
            clearable
            filterable
            @change="applyLocalFilters"
          >
            <el-option label="全部房间" value="" />
            <el-option 
              v-for="room in roomOptions" 
              :key="room.id" 
              :label="room.location ? room.location : String(room.id)" 
              :value="room.id" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            @change="applyLocalFilters"
          >
            <el-option label="全部状态" value="" />
            <el-option label="预约中" value="预约中" />
            <el-option label="已完成" value="已结束" />
            <el-option label="已取消" value="已取消" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="预约日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="applyLocalFilters"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="applyLocalFilters">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 预约表格 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="bookingList"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="学生姓名" min-width="140">
          <template #default="{ row }">
            {{ getUsernameById(row.user_id) }}
          </template>
        </el-table-column>
        <el-table-column label="自习室位置" min-width="160">
          <template #default="{ row }">
            {{ getRoomLocationById(row.room_id) }}
          </template>
        </el-table-column>
        <el-table-column prop="start_time" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.start_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="end_time" label="结束时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.end_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.create_time) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Calendar,
  Clock,
  SuccessFilled,
  CloseBold,
  User,
  Search,
  Refresh,
  Download
} from '@element-plus/icons-vue'
import { useBookingStore } from '@/store/booking'
import { useRoomStore } from '@/store/room'
import { getUserSimpleList } from '@/api/user'
import { formatDateTime } from '@/utils/date'

/**
 * 管理端预约管理页面
 * 功能：管理所有预约记录，包括查看、取消、完成等操作
 */

const router = useRouter()
const bookingStore = useBookingStore()
const roomStore = useRoomStore()

// 响应式数据
const loading = ref(false)
const bookingList = ref([])
const allBookingList = ref([]) // 原始数据用于本地筛选
const roomOptions = ref([])
const dateRange = ref([])
const userMap = ref({})
const roomMap = ref({})

// 搜索表单
const searchForm = reactive({
  user_id: '',
  room_id: '',
  status: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 详情对话框
const detailDialog = reactive({
  visible: false,
  booking: null
})

// 计算属性 - 统计数据
const todayBookings = computed(() => {
  const today = new Date().toDateString()
  return bookingList.value.filter(booking => 
    new Date(booking.start_time).toDateString() === today
  ).length
})

const activeBookings = computed(() => {
  return bookingList.value.filter(booking => booking.status === '预约中').length
})

const completedBookings = computed(() => {
  return bookingList.value.filter(booking => booking.status === '已结束').length
})

const cancelledBookings = computed(() => {
  return bookingList.value.filter(booking => booking.status === '已取消').length
})

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const statusMap = {
    '预约中': 'warning',
    '已结束': 'success',
    '已取消': 'info'
  }
  return statusMap[status] || 'info'
}

/**
 * 计算时长
 */
const getDuration = (startTime, endTime) => {
  const start = new Date(startTime)
  const end = new Date(endTime)
  const diff = end - start
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
  
  if (hours > 0 && minutes > 0) {
    return `${hours}h${minutes}m`
  } else if (hours > 0) {
    return `${hours}h`
  } else {
    return `${minutes}m`
  }
}

/**
 * 判断是否可以取消
 */
const canCancel = (booking) => {
  return booking.status === '预约中'
}

/**
 * 判断是否可以完成
 */
const canComplete = (booking) => {
  if (booking.status !== '预约中') return false
  
  // 只有当前时间超过结束时间才能标记为完成
  const now = new Date()
  const endTime = new Date(booking.endTime)
  return now >= endTime
}

/**
 * 处理搜索
 */
const applyLocalFilters = () => {
  // 根据搜索条件对 allBookingList 进行本地筛选
  let filtered = allBookingList.value.slice()
  // 用户筛选：支持按ID或按姓名包含
  if (searchForm.user_id && String(searchForm.user_id).trim() !== '') {
    const keyword = String(searchForm.user_id).trim().toLowerCase()
    filtered = filtered.filter(b => {
      const name = (getUsernameById(b.user_id) || '').toLowerCase()
      return name.includes(keyword) || String(b.user_id) === keyword
    })
  }
  // 房间筛选：按房间ID
  if (searchForm.room_id) {
    filtered = filtered.filter(b => String(b.room_id) === String(searchForm.room_id))
  }
  // 状态筛选
  if (searchForm.status) {
    filtered = filtered.filter(b => b.status === searchForm.status)
  }
  // 日期范围筛选：比较开始日期
  if (dateRange.value && dateRange.value.length === 2) {
    const [startDate, endDate] = dateRange.value
    filtered = filtered.filter(b => {
      const d = new Date(b.start_time)
      const ds = new Date(startDate)
      const de = new Date(endDate)
      // 只比较日期部分
      const dateOnly = new Date(d.getFullYear(), d.getMonth(), d.getDate())
      const dsOnly = new Date(ds.getFullYear(), ds.getMonth(), ds.getDate())
      const deOnly = new Date(de.getFullYear(), de.getMonth(), de.getDate())
      return dateOnly >= dsOnly && dateOnly <= deOnly
    })
  }

  // 更新分页与当前显示数据
  pagination.total = filtered.length
  const start = (pagination.page - 1) * pagination.size
  const end = start + pagination.size
  bookingList.value = filtered.slice(start, end)
}

/**
 * 处理重置
 */
const handleReset = () => {
  Object.assign(searchForm, {
    user_id: '',
    room_id: '',
    status: ''
  })
  dateRange.value = []
  pagination.page = 1
  applyLocalFilters()
}

/**
 * 处理导出
 */
const handleExport = () => {
  try {
    // 组装当前筛选条件下的完整数据（不分页）
    let filtered = allBookingList.value.slice()
    // 用户筛选：支持按ID或姓名（展示层）
    if (searchForm.user_id && String(searchForm.user_id).trim() !== '') {
      const keyword = String(searchForm.user_id).trim().toLowerCase()
      filtered = filtered.filter(b => {
        const name = (getUsernameById(b.user_id) || '').toLowerCase()
        return name.includes(keyword) || String(b.user_id) === keyword
      })
    }
    // 房间筛选：按房间ID
    if (searchForm.room_id) {
      filtered = filtered.filter(b => String(b.room_id) === String(searchForm.room_id))
    }
    // 状态筛选
    if (searchForm.status) {
      filtered = filtered.filter(b => b.status === searchForm.status)
    }
    // 日期范围筛选：比较开始日期（只比较日期部分）
    if (dateRange.value && dateRange.value.length === 2) {
      const [startDate, endDate] = dateRange.value
      filtered = filtered.filter(b => {
        const d = new Date(b.start_time)
        const ds = new Date(startDate)
        const de = new Date(endDate)
        const dateOnly = new Date(d.getFullYear(), d.getMonth(), d.getDate())
        const dsOnly = new Date(ds.getFullYear(), ds.getMonth(), ds.getDate())
        const deOnly = new Date(de.getFullYear(), de.getMonth(), de.getDate())
        return dateOnly >= dsOnly && dateOnly <= deOnly
      })
    }

    if (!filtered || filtered.length === 0) {
      ElMessage.warning('无可导出的数据')
      return
    }

    // 仅导出预约表字段：id, user_id, room_id, start_time, end_time, status, create_time
    const header = ['ID','用户ID','自习室ID','开始时间','结束时间','状态','创建时间']

    // CSV转义（逗号/引号/换行），并添加UTF-8 BOM
    const escapeCSV = (val) => {
      const s = val == null ? '' : String(val)
      if (/[",\n]/.test(s)) {
        return '"' + s.replace(/"/g, '""') + '"'
      }
      return s
    }

    const lines = filtered.map(b => [
      b.id,
      b.user_id,
      b.room_id,
      // 保留为可读格式，但不增加新字段
      escapeCSV(formatDateTime(b.start_time)),
      escapeCSV(formatDateTime(b.end_time)),
      escapeCSV(b.status),
      escapeCSV(formatDateTime(b.create_time))
    ].join(','))

    const csv = '\ufeff' + [header.join(','), ...lines].join('\n')
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `预约列表_${new Date().toISOString().slice(0,10)}.csv`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    ElMessage.success('预约导出成功')
  } catch (e) {
    console.error('导出失败:', e)
    ElMessage.error('预约导出失败')
  }
}


/**
 * 处理页码变化
 */
const handlePageChange = (page) => {
  pagination.page = page
  applyLocalFilters()
}

/**
 * 处理页面大小变化
 */
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  applyLocalFilters()
}

/**
 * 加载房间选项
 */
const loadRoomOptions = async () => {
  try {
    await roomStore.fetchRoomList({ page: 1, size: 1000 })
    const list = roomStore.roomList || []
    roomOptions.value = list.map(r => ({ id: r.id, location: r.location }))
    // 构建 roomId -> location 映射
    roomMap.value = {}
    list.forEach(r => { roomMap.value[r.id] = r.location })
    
  } catch (error) {
    console.error('加载房间选项失败:', error)
  }
}

/**
 * 加载用户映射
 */
const loadUserMap = async () => {
  try {
    const res = await getUserSimpleList()
    const list = res.records || res.data || res || []
    userMap.value = {}
    list.forEach(u => { userMap.value[u.id] = u.username })
  } catch (error) {
    console.error('加载用户列表失败:', error)
  }
}

// 映射函数：不增加表字段，只在展示层使用
const getUsernameById = (id) => userMap.value[id] || String(id)
const getRoomLocationById = (id) => roomMap.value[id] || String(id)

/**
 * 加载预约列表
 */
const loadBookingList = async () => {
  try {
    loading.value = true
    
    // 构建查询参数（后端筛选）
    const params = {
      page: pagination.page,
      size: pagination.size,
      status: searchForm.status
    }
    if (searchForm.user_id) params.userId = searchForm.user_id
    if (searchForm.room_id) params.roomId = searchForm.room_id
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    // 调用后端并映射字段为下划线命名（不依赖后端筛选）
    await bookingStore.fetchBookingList({ page: 1, size: 1000 })
    const records = bookingStore.bookingList || []
    const mapped = records.map(r => ({
      id: r.id,
      user_id: r.user_id ?? r.userId,
      room_id: r.room_id ?? r.roomId,
      start_time: r.start_time ?? r.startTime,
      end_time: r.end_time ?? r.endTime,
      status: r.status,
      create_time: r.create_time ?? r.createTime
    }))
    allBookingList.value = mapped
    // 初次加载应用本地筛选与分页
    applyLocalFilters()
    
  } catch (error) {
    console.error('加载预约列表失败:', error)
    ElMessage.error('加载预约列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 组件挂载时初始化
 */
onMounted(async () => {
  await loadUserMap()
  await loadRoomOptions()
  await loadBookingList()
})
</script>

<style scoped>
.booking-management-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* 页面标题 */
.page-header {
  margin-bottom: 20px;
  text-align: center;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 28px;
  font-weight: 600;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 16px;
}

/* 统计卡片 */
.stats-section {
  margin-bottom: 20px;
}

.stats-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stats-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stats-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stats-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 20px;
  color: white;
}

.stats-card.today .stats-icon {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.stats-card.active .stats-icon {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.stats-card.completed .stats-icon {
  background: linear-gradient(135deg, #d299c2 0%, #fef9d7 100%);
}

.stats-card.cancelled .stats-icon {
  background: linear-gradient(135deg, #89f7fe 0%, #66a6ff 100%);
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.stats-label {
  font-size: 14px;
  color: #909399;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
}

.search-form {
  margin: 0;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

/* 表格卡片 */
.table-card {
  margin-bottom: 20px;
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-weight: 500;
}

/* 时间信息 */
.time-info .date {
  font-weight: 500;
  color: #303133;
  margin-bottom: 2px;
}

.time-info .time {
  font-size: 12px;
  color: #909399;
}

/* 批量操作 */
.batch-actions {
  margin-top: 16px;
}

.batch-buttons {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header h2 {
    font-size: 24px;
  }
  
  .stats-section .el-col {
    margin-bottom: 12px;
  }
  
  .search-form {
    display: block;
  }
  
  .search-form .el-form-item {
    display: block;
    margin-bottom: 16px;
  }
  
  .batch-buttons {
    flex-direction: column;
  }
  
  .batch-buttons .el-button {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .booking-management-container {
    padding: 0 10px;
  }
  
  .user-info {
    flex-direction: column;
    gap: 4px;
  }
}
</style>
