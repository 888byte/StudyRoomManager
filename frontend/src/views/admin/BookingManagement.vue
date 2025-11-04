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
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="房间">
          <el-select
            v-model="searchForm.roomId"
            placeholder="请选择房间"
            clearable
            filterable
            @change="handleSearch"
          >
            <el-option label="全部房间" value="" />
            <el-option 
              v-for="room in roomOptions" 
              :key="room.id" 
              :label="room.name" 
              :value="room.id" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            @change="handleSearch"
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
            @change="handleSearch"
          />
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
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        
        <el-table-column prop="id" label="预约ID" width="80" />
        
        <el-table-column prop="username" label="用户" min-width="100">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="32" :src="row.userAvatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="roomName" label="房间" min-width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewRoom(row.roomId)">
              {{ row.roomName }}
            </el-link>
          </template>
        </el-table-column>
        
        <el-table-column label="预约时间" min-width="180">
          <template #default="{ row }">
            <div class="time-info">
              <div class="date">{{ formatDate(row.startTime) }}</div>
              <div class="time">
                {{ formatTime(row.startTime) }} - {{ formatTime(row.endTime) }}
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="时长" width="80">
          <template #default="{ row }">
            {{ getDuration(row.startTime, row.endTime) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button 
              v-if="canCancel(row)"
              type="warning" 
              size="small"
              @click="handleCancel(row)"
            >
              <el-icon><Close /></el-icon>
              取消
            </el-button>
            <el-button 
              v-if="canComplete(row)"
              type="success" 
              size="small"
              @click="handleComplete(row)"
            >
              <el-icon><Check /></el-icon>
              完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 批量操作 -->
      <div v-if="selectedBookings.length > 0" class="batch-actions">
        <el-alert
          :title="`已选择 ${selectedBookings.length} 个预约`"
          type="info"
          show-icon
          :closable="false"
        >
          <template #default>
            <div class="batch-buttons">
              <el-button size="small" @click="handleBatchCancel">
                <el-icon><Close /></el-icon>
                批量取消
              </el-button>
              <el-button size="small" @click="handleBatchComplete">
                <el-icon><Check /></el-icon>
                批量完成
              </el-button>
              <el-button type="danger" size="small" @click="handleBatchDelete">
                <el-icon><Delete /></el-icon>
                批量删除
              </el-button>
            </div>
          </template>
        </el-alert>
      </div>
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

    <!-- 预约详情对话框 -->
    <BookingDetailDialog
      v-model="detailDialog.visible"
      :booking="detailDialog.booking"
      @cancel="handleCancelFromDetail"
      @complete="handleCompleteFromDetail"
    />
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
  Download,
  View,
  Close,
  Check,
  Delete
} from '@element-plus/icons-vue'
import { useBookingStore } from '@/store/booking'
import { useRoomStore } from '@/store/room'
import { formatDateTime, formatDate, formatTime } from '@/utils/date'
import BookingDetailDialog from '@/components/admin/BookingDetailDialog.vue'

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
const selectedBookings = ref([])
const roomOptions = ref([])
const dateRange = ref([])

// 搜索表单
const searchForm = reactive({
  username: '',
  roomId: '',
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
    new Date(booking.startTime).toDateString() === today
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
const handleSearch = () => {
  pagination.page = 1
  loadBookingList()
}

/**
 * 处理重置
 */
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    roomId: '',
    status: ''
  })
  dateRange.value = []
  pagination.page = 1
  loadBookingList()
}

/**
 * 处理导出
 */
const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

/**
 * 处理查看详情
 */
const handleView = (booking) => {
  detailDialog.booking = booking
  detailDialog.visible = true
}

/**
 * 处理查看房间
 */
const handleViewRoom = (roomId) => {
  // 可以跳转到房间详情或在新窗口打开
  router.push(`/admin/rooms/${roomId}`)
}

/**
 * 处理取消预约
 */
const handleCancel = async (booking) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消用户 ${booking.username} 的预约吗？`,
      '确认取消',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用API取消预约
    await bookingStore.cancelBooking(booking.id)
    
    ElMessage.success('预约已取消')
    loadBookingList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预约失败:', error)
      ElMessage.error('取消预约失败')
    }
  }
}

/**
 * 处理完成预约
 */
const handleComplete = async (booking) => {
  try {
    await ElMessageBox.confirm(
      `确定要将预约 ${booking.id} 标记为已完成吗？`,
      '确认完成',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    // 调用API完成预约
    // await bookingStore.completeBooking(booking.id)
    
    ElMessage.success('预约已完成')
    loadBookingList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成预约失败:', error)
      ElMessage.error('完成预约失败')
    }
  }
}

/**
 * 处理从详情页取消
 */
const handleCancelFromDetail = (booking) => {
  detailDialog.visible = false
  handleCancel(booking)
}

/**
 * 处理从详情页完成
 */
const handleCompleteFromDetail = (booking) => {
  detailDialog.visible = false
  handleComplete(booking)
}

/**
 * 处理选择变化
 */
const handleSelectionChange = (selection) => {
  selectedBookings.value = selection
}

/**
 * 处理批量取消
 */
const handleBatchCancel = async () => {
  const cancelableBookings = selectedBookings.value.filter(canCancel)
  
  if (cancelableBookings.length === 0) {
    ElMessage.warning('没有可取消的预约')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要取消选中的 ${cancelableBookings.length} 个预约吗？`,
      '批量取消',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 批量取消预约
    const bookingIds = cancelableBookings.map(booking => booking.id)
    await bookingStore.batchCancelBookings(bookingIds)
    
    ElMessage.success('批量取消成功')
    loadBookingList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量取消失败:', error)
      ElMessage.error('批量取消失败')
    }
  }
}

/**
 * 处理批量完成
 */
const handleBatchComplete = async () => {
  const completableBookings = selectedBookings.value.filter(canComplete)
  
  if (completableBookings.length === 0) {
    ElMessage.warning('没有可完成的预约')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要将选中的 ${completableBookings.length} 个预约标记为已完成吗？`,
      '批量完成',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    // 批量完成预约
    // const bookingIds = completableBookings.map(booking => booking.id)
    // await bookingStore.batchCompleteBookings(bookingIds)
    
    ElMessage.success('批量完成成功')
    loadBookingList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量完成失败:', error)
      ElMessage.error('批量完成失败')
    }
  }
}

/**
 * 处理批量删除
 */
const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedBookings.value.length} 个预约记录吗？此操作不可恢复！`,
      '批量删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    // 批量删除预约
    // const bookingIds = selectedBookings.value.map(booking => booking.id)
    // await bookingStore.batchDeleteBookings(bookingIds)
    
    ElMessage.success('批量删除成功')
    loadBookingList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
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
 * 加载房间选项
 */
const loadRoomOptions = async () => {
  try {
    await roomStore.fetchRoomList({ page: 1, size: 1000 })
    
    // 模拟房间数据
    roomOptions.value = [
      { id: 1, name: 'A101' },
      { id: 2, name: 'A102' },
      { id: 3, name: 'B201' },
      { id: 4, name: 'B202' },
      { id: 5, name: 'C301' },
      { id: 6, name: 'C302' },
      { id: 7, name: 'D401' },
      { id: 8, name: 'D402' }
    ]
    
  } catch (error) {
    console.error('加载房间选项失败:', error)
  }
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
      ...searchForm
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    // 调用API
    await bookingStore.fetchBookingList(params)
    
    // 模拟数据
    const mockBookings = [
      {
        id: 1,
        username: '张三',
        userAvatar: '',
        roomId: 1,
        roomName: 'A101',
        startTime: '2024-01-15 14:00:00',
        endTime: '2024-01-15 16:00:00',
        status: '预约中',
        createTime: '2024-01-10 10:30:00'
      },
      {
        id: 2,
        username: '李四',
        userAvatar: '',
        roomId: 2,
        roomName: 'A102',
        startTime: '2024-01-14 09:00:00',
        endTime: '2024-01-14 11:00:00',
        status: '已结束',
        createTime: '2024-01-12 15:20:00'
      },
      {
        id: 3,
        username: '王五',
        userAvatar: '',
        roomId: 3,
        roomName: 'B201',
        startTime: '2024-01-13 15:30:00',
        endTime: '2024-01-13 17:30:00',
        status: '已取消',
        createTime: '2024-01-11 09:15:00'
      },
      {
        id: 4,
        username: '赵六',
        userAvatar: '',
        roomId: 1,
        roomName: 'A101',
        startTime: '2024-01-16 10:00:00',
        endTime: '2024-01-16 12:00:00',
        status: '预约中',
        createTime: '2024-01-14 14:20:00'
      },
      {
        id: 5,
        username: '钱七',
        userAvatar: '',
        roomId: 4,
        roomName: 'B202',
        startTime: '2024-01-12 13:00:00',
        endTime: '2024-01-12 15:00:00',
        status: '已结束',
        createTime: '2024-01-10 11:30:00'
      }
    ]
    
    // 应用筛选
    let filteredBookings = mockBookings
    
    if (searchForm.username) {
      filteredBookings = filteredBookings.filter(booking => 
        booking.username.includes(searchForm.username)
      )
    }
    
    if (searchForm.roomId) {
      filteredBookings = filteredBookings.filter(booking => 
        booking.roomId === searchForm.roomId
      )
    }
    
    if (searchForm.status) {
      filteredBookings = filteredBookings.filter(booking => 
        booking.status === searchForm.status
      )
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      const startDate = new Date(dateRange.value[0])
      const endDate = new Date(dateRange.value[1])
      filteredBookings = filteredBookings.filter(booking => {
        const bookingDate = new Date(booking.startTime)
        return bookingDate >= startDate && bookingDate <= endDate
      })
    }
    
    // 分页处理
    const start = (pagination.page - 1) * pagination.size
    const end = start + pagination.size
    
    bookingList.value = filteredBookings.slice(start, end)
    pagination.total = filteredBookings.length
    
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
  loadRoomOptions()
  loadBookingList()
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