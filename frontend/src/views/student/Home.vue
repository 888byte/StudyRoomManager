<template>
  <!-- 学生端首页 - 显示系统概览和快捷操作 -->
  <div class="home-container">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <el-card class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2>欢迎回来，{{ userStore.username }}！</h2>
            <p>今天是 {{ currentDate }}，祝您学习愉快！</p>
          </div>
          <div class="welcome-actions">
            <el-button type="primary" size="large" @click="goToRooms">
              <el-icon><OfficeBuilding /></el-icon>
              立即预约
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 统计卡片区域 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon today">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ todayBookings }}</div>
                <div class="stats-label">今日预约</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon total">
                <el-icon><DataBoard /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ totalBookings }}</div>
                <div class="stats-label">总预约数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon available">
                <el-icon><SuccessFilled /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ availableRooms }}</div>
                <div class="stats-label">可用房间</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon upcoming">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ upcomingBookings }}</div>
                <div class="stats-label">即将到来</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 内容区域 -->
    <el-row :gutter="20" class="content-section">
      <!-- 我的预约 -->
      <el-col :xs="24" :lg="12">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span>我的预约</span>
              <el-button type="text" @click="goToMyBookings">查看全部</el-button>
            </div>
          </template>
          
          <div v-if="loading.bookings" class="loading-container">
            <el-skeleton :rows="3" animated />
          </div>
          
          <div v-else-if="recentBookings.length === 0" class="empty-container">
            <el-empty description="暂无预约记录">
              <el-button type="primary" @click="goToRooms">立即预约</el-button>
            </el-empty>
          </div>
          
          <div v-else class="booking-list">
            <div 
              v-for="booking in recentBookings" 
              :key="booking.id" 
              class="booking-item"
            >
              <div class="booking-info">
                <div class="booking-room">{{ booking.roomName }}</div>
                <div class="booking-time">
                  {{ formatDateTime(booking.startTime) }} - {{ formatTime(booking.endTime) }}
                </div>
              </div>
              <div class="booking-status">
                <el-tag 
                  :type="getStatusType(booking.status)"
                  size="small"
                >
                  {{ getStatusText(booking.status) }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 热门房间 -->
      <el-col :xs="24" :lg="12">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span>热门房间</span>
              <el-button type="text" @click="goToRooms">查看全部</el-button>
            </div>
          </template>
          
          <div v-if="loading.rooms" class="loading-container">
            <el-skeleton :rows="3" animated />
          </div>
          
          <div v-else-if="popularRooms.length === 0" class="empty-container">
            <el-empty description="暂无房间数据" />
          </div>
          
          <div v-else class="room-list">
            <div 
              v-for="room in popularRooms" 
              :key="room.id" 
              class="room-item"
              @click="bookRoom(room)"
            >
              <div class="room-info">
                <div class="room-name">{{ room.name }}</div>
                <div class="room-details">
                  <span class="room-capacity">容量: {{ room.capacity }}人</span>
                  <span class="room-location">{{ room.location }}</span>
                </div>
              </div>
              <div class="room-status">
                <el-tag 
                  :type="room.status === '可用' ? 'success' : 'danger'"
                  size="small"
                >
                  {{ room.status }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  OfficeBuilding,
  Calendar,
  DataBoard,
  SuccessFilled,
  Clock
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { useBookingStore } from '@/store/booking'
import { useRoomStore } from '@/store/room'
import { formatDateTime, formatTime, getToday } from '@/utils/date'

/**
 * 学生端首页组件
 * 功能：显示用户概览、统计信息、最近预约和热门房间
 */

const router = useRouter()
const userStore = useUserStore()
const bookingStore = useBookingStore()
const roomStore = useRoomStore()

// 响应式数据
const loading = reactive({
  bookings: false,
  rooms: false,
  stats: false
})

const stats = reactive({
  todayBookings: 0,
  totalBookings: 0,
  availableRooms: 0,
  upcomingBookings: 0
})

const recentBookings = ref([])
const popularRooms = ref([])

// 计算属性
const currentDate = computed(() => {
  const today = new Date()
  return today.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

const todayBookings = computed(() => stats.todayBookings)
const totalBookings = computed(() => stats.totalBookings)
const availableRooms = computed(() => stats.availableRooms)
const upcomingBookings = computed(() => stats.upcomingBookings)

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const statusMap = {
    '预约中': 'warning',
    '已取消': 'info',
    '已结束': 'success'
  }
  return statusMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  return status || '未知'
}

/**
 * 将后端英文状态映射为中文显示
 */
const toDisplayStatus = (raw) => {
  const map = {
    PENDING: '预约中',
    CANCELLED: '已取消',
    FINISHED: '已结束'
  }
  return map[raw] || raw || '未知'
}

/**
 * 跳转到房间列表
 */
const goToRooms = () => {
  router.push('/student/rooms')
}

/**
 * 跳转到我的预约
 */
const goToMyBookings = () => {
  router.push('/student/bookings')
}

/**
 * 预约房间
 */
const bookRoom = (room) => {
  if (room.status !== '可用') {
    ElMessage.warning('该房间当前不可用')
    return
  }
  
  // 跳转到房间详情或预约页面
  router.push('/student/rooms')
}

/**
 * 加载统计数据
 */
const loadStats = async () => {
  try {
    loading.stats = true
    // 拉取我的预约与可用房间，计算统计数据
    await Promise.all([
      bookingStore.fetchMyBookings({ page: 1, size: 50 }),
      roomStore.fetchAvailableRooms({ page: 1, size: 100 })
    ])

    const now = new Date()
    const myList = bookingStore.userBookings || []
    const rooms = roomStore.roomList || []

    // 兼容下划线与驼峰字段；按我的预约列表计算统计
    stats.totalBookings = myList.length
    stats.availableRooms = rooms.filter(r => r.status === '可用').length
    stats.todayBookings = myList.filter(b => {
      const startTime = b.start_time ?? b.startTime
      if (!startTime) return false
      const d = new Date(startTime)
      const todayStr = new Date().toDateString()
      return d.toDateString() === todayStr
    }).length
    stats.upcomingBookings = myList.filter(b => {
      const startTime = b.start_time ?? b.startTime
      return startTime && new Date(startTime) > now
    }).length
    
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
  } finally {
    loading.stats = false
  }
}

/**
 * 加载最近预约
 */
const loadRecentBookings = async () => {
  try {
    loading.bookings = true
    // 获取用户的最近预约（限制5条），并为房间名做映射
    await bookingStore.fetchMyBookings({ page: 1, size: 5 })
    if (roomStore.roomList.length === 0) {
      await roomStore.fetchAvailableRooms({ page: 1, size: 100 })
    }

    const getRoomName = (roomId) => {
      const r = roomStore.roomList.find(x => x.id === roomId)
      return r ? r.name : '未知房间'
    }

    const list = bookingStore.userBookings || []
    recentBookings.value = list.slice(0, 5).map(b => {
      const roomId = b.room_id ?? b.roomId
      const startTime = b.start_time ?? b.startTime
      const endTime = b.end_time ?? b.endTime
      const status = toDisplayStatus(b.status)
      return {
        id: b.id,
        roomName: getRoomName(roomId),
        startTime,
        endTime,
        status
      }
    })
    
  } catch (error) {
    console.error('加载预约数据失败:', error)
    ElMessage.error('加载预约数据失败')
  } finally {
    loading.bookings = false
  }
}

/**
 * 加载热门房间
 */
const loadPopularRooms = async () => {
  try {
    loading.rooms = true
    // 获取房间并展示前5个
    await roomStore.fetchAvailableRooms({ page: 1, size: 20 })
    popularRooms.value = (roomStore.roomList || []).slice(0, 5)
    
  } catch (error) {
    console.error('加载房间数据失败:', error)
    ElMessage.error('加载房间数据失败')
  } finally {
    loading.rooms = false
  }
}

/**
 * 初始化页面数据
 */
const initPageData = async () => {
  await Promise.all([
    loadStats(),
    loadRecentBookings(),
    loadPopularRooms()
  ])
}

/**
 * 组件挂载时初始化
 */
onMounted(() => {
  initPageData()
})
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
}

/* 欢迎区域 */
.welcome-section {
  margin-bottom: 20px;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
}

.welcome-card :deep(.el-card__body) {
  padding: 30px;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.welcome-text p {
  margin: 0;
  opacity: 0.9;
  font-size: 16px;
}

.welcome-actions .el-button {
  padding: 12px 24px;
  font-size: 16px;
}

/* 统计卡片区域 */
.stats-section {
  margin-bottom: 20px;
}

.stats-card {
  height: 120px;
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
  height: 100%;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: white;
}

.stats-icon.today {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.stats-icon.total {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.stats-icon.available {
  background: linear-gradient(135deg, #d299c2 0%, #fef9d7 100%);
}

.stats-icon.upcoming {
  background: linear-gradient(135deg, #89f7fe 0%, #66a6ff 100%);
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.stats-label {
  font-size: 14px;
  color: #909399;
}

/* 内容区域 */
.content-section {
  margin-top: 20px;
}

.content-card {
  height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.loading-container,
.empty-container {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 预约列表 */
.booking-list {
  max-height: 300px;
  overflow-y: auto;
}

.booking-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.booking-item:last-child {
  border-bottom: none;
}

.booking-info {
  flex: 1;
}

.booking-room {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.booking-time {
  font-size: 14px;
  color: #909399;
}

/* 房间列表 */
.room-list {
  max-height: 300px;
  overflow-y: auto;
}

.room-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.3s;
}

.room-item:hover {
  background-color: #f8f9fa;
}

.room-item:last-child {
  border-bottom: none;
}

.room-info {
  flex: 1;
}

.room-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.room-details {
  font-size: 14px;
  color: #909399;
}

.room-capacity {
  margin-right: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .welcome-content {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .welcome-text h2 {
    font-size: 20px;
  }
  
  .stats-number {
    font-size: 24px;
  }
  
  .content-card {
    height: auto;
    margin-bottom: 20px;
  }
}
</style>
