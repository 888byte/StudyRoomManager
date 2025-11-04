<template>
  <!-- 学生端我的预约页面 - 显示用户的所有预约记录 -->
  <div class="my-bookings-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的预约</h2>
      <p>管理您的所有预约记录</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-section">
      <el-col :xs="24" :sm="8">
        <el-card class="stats-card active">
          <div class="stats-content">
            <div class="stats-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ activeBookings }}</div>
              <div class="stats-label">进行中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="8">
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
      
      <el-col :xs="24" :sm="8">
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
      <el-row :gutter="20" align="middle">
        <el-col :xs="24" :sm="12" :md="8">
          <el-select
            v-model="filterStatus"
            placeholder="筛选状态"
            clearable
            @change="handleFilterChange"
          >
            <el-option label="全部" value="" />
            <el-option label="预约中" value="预约中" />
            <el-option label="已完成" value="已结束" />
            <el-option label="已取消" value="已取消" />
          </el-select>
        </el-col>
        
        <el-col :xs="24" :sm="12" :md="8">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleFilterChange"
          />
        </el-col>
        
        <el-col :xs="24" :sm="24" :md="8">
          <div class="filter-actions">
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
            <el-button type="primary" @click="goToRooms">
              <el-icon><Plus /></el-icon>
              新建预约
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 预约列表 -->
    <el-card class="booking-list-card">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>

      <!-- 空状态 -->
      <div v-else-if="bookingList.length === 0" class="empty-container">
        <el-empty description="暂无预约记录">
          <el-button type="primary" @click="goToRooms">立即预约</el-button>
        </el-empty>
      </div>

      <!-- 预约列表 -->
      <div v-else class="booking-list">
        <div 
          v-for="booking in bookingList" 
          :key="booking.id" 
          class="booking-item"
        >
          <div class="booking-main">
            <!-- 房间信息 -->
            <div class="room-info">
              <div class="room-name">{{ booking.roomName }}</div>
              <div class="room-location">{{ booking.roomLocation }}</div>
            </div>
            
            <!-- 时间信息 -->
            <div class="time-info">
              <div class="time-date">{{ formatDate(booking.startTime) }}</div>
              <div class="time-range">
                {{ formatTime(booking.startTime) }} - {{ formatTime(booking.endTime) }}
              </div>
              <div class="time-duration">{{ getDuration(booking.startTime, booking.endTime) }}</div>
            </div>
            
            <!-- 状态信息 -->
            <div class="status-info">
              <el-tag 
                :type="getStatusType(booking.status)" 
                size="large"
                class="status-tag"
              >
                {{ booking.status }}
              </el-tag>
              <div class="create-time">
                预约时间: {{ formatDateTime(booking.createTime) }}
              </div>
            </div>
            
            <!-- 操作按钮 -->
            <div class="booking-actions">
              <el-button 
                v-if="canCancel(booking)"
                type="danger" 
                size="small"
                @click="handleCancel(booking)"
              >
                <el-icon><Close /></el-icon>
                取消预约
              </el-button>
              
              <el-button 
                v-if="canRebook(booking)"
                type="primary" 
                size="small"
                @click="handleRebook(booking)"
              >
                <el-icon><RefreshRight /></el-icon>
                重新预约
              </el-button>
              
              <el-button 
                type="info" 
                size="small" 
                plain
                @click="handleViewDetails(booking)"
              >
                <el-icon><View /></el-icon>
                查看详情
              </el-button>
            </div>
          </div>
          
          <!-- 展开的详细信息 -->
          <el-collapse-transition>
            <div v-if="booking.showDetails" class="booking-details">
              <el-divider />
          <el-descriptions :column="2" size="small">
            <el-descriptions-item label="预约ID">{{ booking.id }}</el-descriptions-item>
            <el-descriptions-item label="房间容量">{{ booking.roomCapacity }}人</el-descriptions-item>
            <el-descriptions-item label="预约时长">{{ getDuration(booking.startTime, booking.endTime) }}</el-descriptions-item>
            <el-descriptions-item label="预约状态">
              <el-tag :type="getStatusType(booking.status)" size="small">
                {{ booking.status }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间" :span="2">
              {{ formatDateTime(booking.createTime) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-collapse-transition>
        </div>
      </div>
    </el-card>

    <!-- 分页 -->
    <div v-if="!loading && bookingList.length > 0" class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 取消预约对话框 -->
    <CancelBookingDialog
      v-model="cancelDialog.visible"
      :booking="cancelDialog.booking"
      @success="handleCancelSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Calendar,
  SuccessFilled,
  CloseBold,
  Refresh,
  Plus,
  Close,
  RefreshRight,
  View
} from '@element-plus/icons-vue'
import { useBookingStore } from '@/store/booking'
import { useRoomStore } from '@/store/room'
import { formatDateTime, formatDate, formatTime, getDaysDiff } from '@/utils/date'
import CancelBookingDialog from '@/components/CancelBookingDialog.vue'

/**
 * 学生端我的预约页面
 * 功能：显示用户的所有预约记录，支持筛选、取消、重新预约等操作
 */

const router = useRouter()
const bookingStore = useBookingStore()
const roomStore = useRoomStore()

// 响应式数据
const loading = ref(false)
const bookingList = ref([])
const filterStatus = ref('')
const dateRange = ref([])

// 分页信息
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 取消对话框
const cancelDialog = reactive({
  visible: false,
  booking: null
})

// 计算属性 - 统计数据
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
    return `${hours}小时${minutes}分钟`
  } else if (hours > 0) {
    return `${hours}小时`
  } else {
    return `${minutes}分钟`
  }
}

/**
 * 判断是否可以取消
 */
const canCancel = (booking) => {
  if (booking.status !== '预约中') return false
  
  // 只能取消未来的预约
  const now = new Date()
  const startTime = new Date(booking.startTime)
  return startTime > now
}

/**
 * 判断是否可以重新预约
 */
const canRebook = (booking) => {
  return booking.status === '已取消'
}

/**
 * 处理筛选变化
 */
const handleFilterChange = () => {
  pagination.page = 1
  loadBookingList()
}

/**
 * 处理重置
 */
const handleReset = () => {
  filterStatus.value = ''
  dateRange.value = []
  pagination.page = 1
  loadBookingList()
}

/**
 * 跳转到房间列表
 */
const goToRooms = () => {
  router.push('/student/rooms')
}

/**
 * 处理取消预约
 */
const handleCancel = (booking) => {
  cancelDialog.booking = booking
  cancelDialog.visible = true
}

/**
 * 处理重新预约
 */
const handleRebook = (booking) => {
  // 跳转到预约页面，预填房间信息
  router.push('/student/rooms')
}

/**
 * 处理查看详情
 */
const handleViewDetails = (booking) => {
  booking.showDetails = !booking.showDetails
}

/**
 * 处理取消成功
 */
const handleCancelSuccess = () => {
  ElMessage.success('预约已取消')
  cancelDialog.visible = false
  loadBookingList()
}

/**
 * 处理页码变化
 */
const handlePageChange = (page) => {
  pagination.page = page
  loadBookingList()
}

/**
 * 处理页面大小变化
 */
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  loadBookingList()
}

/**
 * 加载预约列表
 */
const loadBookingList = async () => {
  try {
    loading.value = true
    
    // 构建查询参数
    const params = {
      page: pagination.page,
      size: pagination.size,
      status: filterStatus.value
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    // 调用API
    await bookingStore.fetchMyBookings(params)
    // 为显示需要的房间信息做映射（来源于 room 表）
    if (roomStore.roomList.length === 0) {
      // 学生端获取可用房间列表用于名称与位置映射
      await roomStore.fetchAvailableRooms({ page: 1, size: 200 })
    }
    // 状态映射：后端为英文枚举（PENDING/CANCELLED/FINISHED），前端展示中文
    const toDisplayStatus = (raw) => {
      const map = {
        PENDING: '预约中',
        CANCELLED: '已取消',
        FINISHED: '已结束'
      }
      return map[raw] || raw || '未知'
    }

    const roomMap = new Map(roomStore.roomList.map(r => [r.id, r]))
    const list = bookingStore.userBookings || []
    bookingList.value = list.map(b => {
      // 兼容下划线与驼峰两种字段命名
      const roomId = b.room_id ?? b.roomId
      const startTime = b.start_time ?? b.startTime
      const endTime = b.end_time ?? b.endTime
      const createTime = b.create_time ?? b.createTime
      const status = toDisplayStatus(b.status)
      const r = roomMap.get(roomId)
      return {
        id: b.id,
        roomId,
        roomName: r ? r.name : '未知房间',
        roomLocation: r ? r.location : '',
        roomCapacity: r ? r.capacity : '',
        startTime,
        endTime,
        status,
        createTime,
        showDetails: false
      }
    })
    pagination.total = bookingStore.total || bookingList.value.length
    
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
onMounted(() => {
  loadBookingList()
})
</script>

<style scoped>
.my-bookings-container {
  max-width: 1200px;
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

.stats-card.active .stats-icon {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.stats-card.completed .stats-icon {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.stats-card.cancelled .stats-icon {
  background: linear-gradient(135deg, #d299c2 0%, #fef9d7 100%);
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

.filter-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

/* 预约列表 */
.booking-list-card {
  margin-bottom: 20px;
}

.loading-container,
.empty-container {
  padding: 40px 0;
  text-align: center;
}

.booking-list {
  max-height: 600px;
  overflow-y: auto;
}

.booking-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 16px;
  transition: all 0.3s;
}

.booking-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.booking-main {
  display: flex;
  align-items: center;
  padding: 20px;
  gap: 20px;
}

/* 房间信息 */
.room-info {
  flex: 0 0 150px;
}

.room-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.room-location {
  font-size: 14px;
  color: #909399;
}

/* 时间信息 */
.time-info {
  flex: 1;
  text-align: center;
}

.time-date {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.time-range {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.time-duration {
  font-size: 12px;
  color: #909399;
}

/* 状态信息 */
.status-info {
  flex: 0 0 120px;
  text-align: center;
}

.status-tag {
  margin-bottom: 8px;
}

.create-time {
  font-size: 12px;
  color: #909399;
}

/* 操作按钮 */
.booking-actions {
  flex: 0 0 200px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* 详细信息 */
.booking-details {
  padding: 0 20px 20px;
  background-color: #fafafa;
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
  
  .filter-actions {
    justify-content: center;
    margin-top: 12px;
  }
  
  .booking-main {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .room-info,
  .time-info,
  .status-info,
  .booking-actions {
    flex: none;
    text-align: left;
  }
  
  .booking-actions {
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .booking-actions .el-button {
    flex: 1;
    min-width: 80px;
  }
}

@media (max-width: 480px) {
  .my-bookings-container {
    padding: 0 10px;
  }
  
  .booking-main {
    padding: 16px;
  }
  
  .booking-actions {
    flex-direction: column;
  }
  
  .booking-actions .el-button {
    width: 100%;
  }
}
</style>
