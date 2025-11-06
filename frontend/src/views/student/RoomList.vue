<template>
  <!-- 学生端自习室列表页面 - 显示可预约的自习室列表 -->
  <div class="room-list-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>自习室列表</h2>
      <p>选择合适的自习室进行预约</p>
    </div>

    <!-- 搜索和筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="房间名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入房间名称"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <!-- 位置筛选移除：默认显示所有位置 -->
        
        <el-form-item label="容量">
          <el-select
            v-model="searchForm.capacity"
            placeholder="请选择容量范围"
            clearable
            size="large"
            style="min-width: 220px"
            @change="handleSearch"
          >
            <el-option label="全部" value="" />
            <el-option label="20人以下" value="small" />
            <el-option label="20-50人" value="medium" />
            <el-option label="50人以上" value="large" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            size="large"
            style="min-width: 220px"
            @change="handleSearch"
          >
            <el-option label="全部" value="" />
            <el-option label="可用" value="可用" />
            <el-option label="维护中" value="维护中" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 房间列表 -->
    <div class="room-grid">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-row :gutter="20">
          <el-col v-for="i in 6" :key="i" :xs="24" :sm="12" :md="8" :lg="6">
            <el-skeleton animated>
              <template #template>
                <el-skeleton-item variant="image" style="width: 100%; height: 200px" />
                <div style="padding: 14px">
                  <el-skeleton-item variant="h3" style="width: 50%" />
                  <div style="display: flex; align-items: center; justify-content: space-between; margin-top: 16px; height: 16px">
                    <el-skeleton-item variant="text" style="margin-right: 16px" />
                    <el-skeleton-item variant="text" style="width: 30%" />
                  </div>
                </div>
              </template>
            </el-skeleton>
          </el-col>
        </el-row>
      </div>

      <!-- 空状态 -->
      <div v-else-if="roomList.length === 0" class="empty-container">
        <el-empty description="暂无符合条件的自习室">
          <el-button type="primary" @click="handleReset">重置筛选条件</el-button>
        </el-empty>
      </div>

      <!-- 房间卡片列表 -->
      <el-row v-else :gutter="20">
        <el-col 
          v-for="room in roomList" 
          :key="room.id" 
          :xs="24" 
          :sm="12" 
          :md="8" 
          :lg="6"
          class="room-col"
        >
          <el-card 
            class="room-card" 
            :class="{ 'unavailable': room.status !== '可用' }"
            shadow="hover"
            @click="handleRoomClick(room)"
          >
            <!-- 房间图片 -->
            <div class="room-image">
              <img :src="getRoomImage(room)" :alt="room.name" @error="handleImageError($event, room)" />
              <div class="room-status-overlay">
                <el-tag 
                  :type="getStatusType(room.status)" 
                  size="small"
                  class="status-tag"
                >
                  {{ room.status }}
                </el-tag>
              </div>
            </div>
            
            <!-- 房间信息 -->
            <div class="room-info">
              <h3 class="room-name">{{ room.name }}</h3>
              
              <div class="room-details">
                <div class="detail-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ room.location }}</span>
                </div>
                
                <div class="detail-item">
                  <el-icon><User /></el-icon>
                  <span>容量 {{ room.capacity }} 人</span>
                </div>
              </div>
              
              <!-- 操作按钮 -->
              <div class="room-actions">
                <el-button 
                  type="primary" 
                  size="small"
                  :disabled="room.status !== '可用'"
                  @click.stop="handleBookRoom(room)"
                >
                  <el-icon><Calendar /></el-icon>
                  {{ room.status === '可用' ? '立即预约' : '暂不可用' }}
                </el-button>
                
                <el-button 
                  type="info" 
                  size="small" 
                  plain
                  @click.stop="handleViewDetails(room)"
                >
                  <el-icon><View /></el-icon>
                  查看详情
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分页 -->
    <div v-if="!loading && roomList.length > 0" class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[12, 24, 48]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 预约对话框 -->
    <BookingDialog
      v-model="bookingDialog.visible"
      :room="bookingDialog.room"
      @success="handleBookingSuccess"
    />

    <!-- 房间详情对话框 -->
    <RoomDetailDialog
      v-model="detailDialog.visible"
      :room="detailDialog.room"
      @book="handleBookFromDetail"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Search,
  Refresh,
  Location,
  User,
  Calendar,
  View
} from '@element-plus/icons-vue'
import { useRoomStore } from '@/store/room'
import BookingDialog from '@/components/BookingDialog.vue'
import RoomDetailDialog from '@/components/RoomDetailDialog.vue'

/**
 * 学生端自习室列表页面
 * 功能：展示可预约的自习室，支持搜索筛选和预约操作
 */

const router = useRouter()
const roomStore = useRoomStore()

// 响应式数据
const loading = ref(false)
const roomList = ref([])

// 搜索表单
const searchForm = reactive({
  name: '',
  capacity: '',
  status: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 12,
  total: 0
})

// 预约对话框
const bookingDialog = reactive({
  visible: false,
  room: null
})

// 详情对话框
const detailDialog = reactive({
  visible: false,
  room: null
})

/**
 * 获取房间图片
 * 优先使用后端返回的 img/image 字段；无则回退到占位图
 * 兼容后端 context-path `/api`：当返回 `/uploads/**` 时自动补齐 `/api`
 */
const makeSvgPlaceholder = (text, color = '#409EFF') => {
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='300' height='200'>
    <rect width='100%' height='100%' fill='${color}'/>
    <text x='50%' y='50%' font-size='20' fill='#ffffff' text-anchor='middle' dominant-baseline='middle'>${text}</text>
  </svg>`
  return `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`
}

const defaultImages = [
  makeSvgPlaceholder('Study Room', '#409EFF'),
  makeSvgPlaceholder('Reading Room', '#67C23A'),
  makeSvgPlaceholder('Meeting Room', '#E6A23C'),
  makeSvgPlaceholder('Group Study', '#F56C6C')
]

const getRoomImage = (room) => {
  const url = room?.img || room?.image
  if (!url) return defaultImages[room.id % defaultImages.length]
  // 已是完整 http(s) 或已包含 /api 的相对路径，直接返回
  if (url.startsWith('http')) return url
  if (url.startsWith('/api/')) return url
  // 兼容旧记录：/uploads/** 需要补齐 /api 前缀
  if (url.startsWith('/uploads/')) return `/api${url}`
  // 其它情况直接返回（如已是相对路径但由服务器统一处理）
  return url
}

// 加载失败时切换到占位图
const handleImageError = (e, room) => {
  e.target.src = defaultImages[room.id % defaultImages.length]
}

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const statusMap = {
    '可用': 'success',
    '维护中': 'warning',
    '已使用': 'danger'
  }
  return statusMap[status] || 'info'
}

/**
 * 处理搜索
 */
const handleSearch = () => {
  pagination.page = 1
  loadRoomList()
}

/**
 * 处理重置
 */
const handleReset = () => {
  Object.assign(searchForm, {
    name: '',
    capacity: '',
    status: ''
  })
  pagination.page = 1
  loadRoomList()
}

/**
 * 处理房间卡片点击
 */
const handleRoomClick = (room) => {
  if (room.status === '可用') {
    handleBookRoom(room)
  } else {
    handleViewDetails(room)
  }
}

/**
 * 处理预约房间
 */
const handleBookRoom = (room) => {
  if (room.status !== '可用') {
    ElMessage.warning('该房间当前不可用')
    return
  }
  
  bookingDialog.room = room
  bookingDialog.visible = true
}

/**
 * 处理查看详情
 */
const handleViewDetails = (room) => {
  detailDialog.room = room
  detailDialog.visible = true
}

/**
 * 处理从详情页预约
 */
const handleBookFromDetail = (room) => {
  detailDialog.visible = false
  handleBookRoom(room)
}

/**
 * 处理预约成功
 */
const handleBookingSuccess = () => {
  ElMessage.success('预约成功！')
  bookingDialog.visible = false
  // 可以选择刷新列表或跳转到我的预约页面
  router.push('/student/bookings')
}

/**
 * 处理页码变化
 */
const handlePageChange = (page) => {
  pagination.page = page
  loadRoomList()
}

/**
 * 处理页面大小变化
 */
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  loadRoomList()
}

/**
 * 加载房间列表
 */
const loadRoomList = async () => {
  try {
    loading.value = true
    
    // 构建查询参数
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    // 处理容量筛选
    if (searchForm.capacity) {
      switch (searchForm.capacity) {
        case 'small':
          params.maxCapacity = 20
          break
        case 'medium':
          params.minCapacity = 20
          params.maxCapacity = 50
          break
        case 'large':
          params.minCapacity = 50
          break
      }
      delete params.capacity
    }
    
    // 调用后端筛选接口，默认返回全部房间
    const resp = await roomStore.searchRooms(params)
    // 使用后端返回数据
    roomList.value = resp.records || roomStore.roomList
    pagination.total = resp.total || roomStore.total || roomList.value.length
    
  } catch (error) {
    console.error('加载房间列表失败:', error)
    ElMessage.error('加载房间列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 组件挂载时初始化
 */
onMounted(() => {
  loadRoomList()
})
</script>

<style scoped>
.room-list-container {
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

/* 房间网格 */
.room-grid {
  margin-bottom: 20px;
}

.room-col {
  margin-bottom: 20px;
}

/* 房间卡片 */
.room-card {
  height: 100%;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
  overflow: hidden;
}

.room-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.room-card.unavailable {
  opacity: 0.7;
}

.room-card.unavailable:hover {
  transform: none;
}

.room-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.room-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.room-card:hover .room-image img {
  transform: scale(1.05);
}

.room-status-overlay {
  position: absolute;
  top: 12px;
  right: 12px;
}

.status-tag {
  backdrop-filter: blur(4px);
  background-color: rgba(255, 255, 255, 0.9);
}

/* 房间信息 */
.room-info {
  padding: 16px;
}

.room-name {
  margin: 0 0 12px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.room-details {
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
}

.detail-item:last-child {
  margin-bottom: 0;
}

.detail-item .el-icon {
  margin-right: 6px;
  color: #909399;
}

/* 房间操作 */
.room-actions {
  display: flex;
  gap: 8px;
}

.room-actions .el-button {
  flex: 1;
}

/* 加载和空状态 */
.loading-container,
.empty-container {
  padding: 40px 0;
  text-align: center;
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
  
  .search-form {
    display: block;
  }
  
  .search-form .el-form-item {
    display: block;
    margin-bottom: 16px;
  }
  
  .room-actions {
    flex-direction: column;
  }
  
  .room-actions .el-button {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .room-list-container {
    padding: 0 10px;
  }
  
  .room-image {
    height: 150px;
  }
  
  .room-info {
    padding: 12px;
  }
  
  .room-name {
    font-size: 16px;
  }
}
</style>
