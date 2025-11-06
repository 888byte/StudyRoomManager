<template>
  <el-dialog
    v-model="visible"
    title="房间详情"
    width="800px"
    :before-close="handleClose"
  >
    <div v-if="room" class="room-detail-content">
      <!-- 房间基本信息 -->
      <div class="room-info-section">
        <h3>基本信息</h3>
        <el-row :gutter="20">
          <el-col :span="12">
        <div class="room-image">
          <img :src="room.img || room.image || getDefaultImage(room.name)" :alt="room.name" />
        </div>
          </el-col>
          <el-col :span="12">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="房间名称">{{ room.name }}</el-descriptions-item>
              <el-descriptions-item label="座位容量">{{ room.capacity }}人</el-descriptions-item>
              <el-descriptions-item label="位置">{{ room.location }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="getStatusType(room.status)">
                  {{ getStatusText(room.status) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="使用率">{{ room.usageRate }}%</el-descriptions-item>
              <el-descriptions-item label="今日预约">{{ room.todayBookings }}次</el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>
      </div>

      <!-- 房间设施 -->
      <div class="facilities-section">
        <h3>房间设施</h3>
        <div class="facilities-list">
          <el-tag 
            v-for="facility in room.facilities" 
            :key="facility" 
            class="facility-tag"
          >
            {{ facility }}
          </el-tag>
        </div>
      </div>

      <!-- 使用统计 -->
      <div class="stats-section">
        <h3>使用统计</h3>
        <el-row :gutter="16">
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ room.totalBookings || 0 }}</div>
              <div class="stat-label">总预约次数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ room.activeBookings || 0 }}</div>
              <div class="stat-label">进行中预约</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ room.todayBookings || 0 }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ room.usageRate || 0 }}%</div>
              <div class="stat-label">使用率</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 最近预约记录 -->
      <div class="recent-bookings-section">
        <h3>最近预约记录</h3>
        <el-table :data="recentBookings" size="small" max-height="300">
          <el-table-column prop="id" label="预约ID" width="80" />
          <el-table-column prop="username" label="用户" width="100" />
          <el-table-column label="预约时间" width="280">
            <template #default="{ row }">
              {{ formatDateTime(row.startTime) }} - {{ formatDateTime(row.endTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getBookingStatusType(row.status)" size="small">
                {{ getBookingStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.createTime) }}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 备注信息 -->
      <div v-if="room.description" class="description-section">
        <h3>备注信息</h3>
        <p>{{ room.description }}</p>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
        <el-button type="primary" @click="editRoom">编辑房间</el-button>
        <el-button type="info" @click="viewFullDetail">查看完整详情</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  roomData: {
    type: Object,
    default: () => ({})
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'edit'])

const router = useRouter()

// 响应式数据
const room = ref({})
const recentBookings = ref([])

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 监听房间数据变化
watch(() => props.roomData, (newData) => {
  if (newData && Object.keys(newData).length > 0) {
    room.value = { ...newData }
    loadRecentBookings()
  }
}, { immediate: true, deep: true })

// 加载最近预约记录
const loadRecentBookings = async () => {
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 300))
    
    // 模拟数据
    recentBookings.value = [
      {
        id: 1,
        username: '张三',
        startTime: '2024-01-20 09:00:00',
        endTime: '2024-01-20 11:00:00',
        status: 'COMPLETED',
        createTime: '2024-01-19 15:30:00'
      },
      {
        id: 2,
        username: '李四',
        startTime: '2024-01-20 14:00:00',
        endTime: '2024-01-20 16:00:00',
        status: 'ACTIVE',
        createTime: '2024-01-20 08:30:00'
      },
      {
        id: 3,
        username: '王五',
        startTime: '2024-01-19 10:00:00',
        endTime: '2024-01-19 12:00:00',
        status: 'CANCELLED',
        createTime: '2024-01-18 16:20:00'
      }
    ]
  } catch (error) {
    console.error('加载预约记录失败:', error)
  }
}

// 编辑房间
const editRoom = () => {
  emit('edit', room.value)
  visible.value = false
}

// 查看完整详情
const viewFullDetail = () => {
  router.push(`/admin/rooms/${room.value.id}`)
  visible.value = false
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
}

// 工具函数
const getStatusType = (status) => {
  const types = {
    'AVAILABLE': 'success',
    'MAINTENANCE': 'warning',
    'OCCUPIED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'AVAILABLE': '可用',
    'MAINTENANCE': '维护中',
    'OCCUPIED': '使用中'
  }
  return texts[status] || '未知'
}

const getBookingStatusType = (status) => {
  const types = {
    'ACTIVE': 'success',
    'COMPLETED': 'info',
    'CANCELLED': 'danger'
  }
  return types[status] || 'info'
}

const getBookingStatusText = (status) => {
  const texts = {
    'ACTIVE': '进行中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return texts[status] || '未知'
}

const formatDateTime = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

const getDefaultImage = (name) => {
  const title = encodeURIComponent(name || 'Study Room')
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='300' height='200'>
    <rect width='100%' height='100%' fill='#409EFF'/>
    <text x='50%' y='50%' font-size='20' fill='#ffffff' text-anchor='middle' dominant-baseline='middle'>${title}</text>
  </svg>`
  return `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`
}
</script>

<style scoped>
.room-detail-content {
  max-height: 70vh;
  overflow-y: auto;
}

.room-info-section,
.facilities-section,
.stats-section,
.recent-bookings-section,
.description-section {
  margin-bottom: 24px;
}

.room-info-section h3,
.facilities-section h3,
.stats-section h3,
.recent-bookings-section h3,
.description-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 8px;
}

.room-image {
  width: 100%;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
}

.room-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.facilities-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.facility-tag {
  margin: 0;
}

.stats-section .el-row {
  margin-bottom: 0;
}

.stat-card {
  text-align: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.description-section p {
  margin: 0;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  color: #606266;
  line-height: 1.6;
}

.dialog-footer {
  text-align: right;
}

@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 95% !important;
    margin: 2vh auto;
  }
  
  .room-detail-content {
    max-height: 80vh;
  }
  
  .stat-card {
    margin-bottom: 12px;
  }
}
</style>
