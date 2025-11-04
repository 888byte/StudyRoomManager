<template>
  <el-dialog
    v-model="visible"
    title="房间详情"
    width="700px"
    :before-close="handleClose"
  >
    <div v-if="room" class="room-detail-content">
      <!-- 房间图片和基本信息 -->
      <div class="room-header">
        <div class="room-image">
          <img :src="room.image || getDefaultImage(room.name)" :alt="room.name" />
        </div>
        <div class="room-basic-info">
          <h2>{{ room.name }}</h2>
          <div class="room-meta">
            <el-tag :type="getStatusType(room.status)" size="large">
              {{ getStatusText(room.status) }}
            </el-tag>
            <span class="capacity">容量：{{ room.capacity }}人</span>
            <span class="location">位置：{{ room.location }}</span>
          </div>
          <div class="room-stats">
            <div class="stat-item">
              <span class="stat-label">使用率</span>
              <span class="stat-value">{{ room.usageRate }}%</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">今日预约</span>
              <span class="stat-value">{{ room.todayBookings }}次</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 房间设施 -->
      <div class="facilities-section">
        <h3>房间设施</h3>
        <div class="facilities-grid">
          <div 
            v-for="facility in room.facilities" 
            :key="facility"
            class="facility-item"
          >
            <el-icon class="facility-icon">
              <component :is="getFacilityIcon(facility)" />
            </el-icon>
            <span>{{ facility }}</span>
          </div>
        </div>
      </div>

      <!-- 今日预约时间表 -->
      <div class="schedule-section">
        <h3>今日预约时间表</h3>
        <div class="time-slots">
          <div 
            v-for="slot in timeSlots" 
            :key="slot.time"
            :class="['time-slot', { 
              'occupied': slot.status === 'occupied',
              'available': slot.status === 'available',
              'maintenance': slot.status === 'maintenance'
            }]"
          >
            <div class="slot-time">{{ slot.time }}</div>
            <div class="slot-status">{{ slot.statusText }}</div>
            <div v-if="slot.username" class="slot-user">{{ slot.username }}</div>
          </div>
        </div>
      </div>

      <!-- 预约须知 -->
      <div class="notice-section">
        <h3>预约须知</h3>
        <ul class="notice-list">
          <li>每次预约时长不超过4小时</li>
          <li>请提前15分钟到达，超时15分钟自动取消</li>
          <li>保持房间整洁，禁止吸烟和大声喧哗</li>
          <li>如需取消预约，请提前30分钟操作</li>
          <li>恶意占用或频繁爽约将被限制预约权限</li>
        </ul>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
        <el-button 
          type="primary" 
          @click="bookRoom"
          :disabled="room.status !== 'AVAILABLE'"
        >
          立即预约
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Monitor, 
  VideoCamera, 
  Microphone, 
  Coffee, 
  Connection,
  Lightning,
  Phone,
  Printer
} from '@element-plus/icons-vue'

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
const emit = defineEmits(['update:modelValue', 'book'])

const router = useRouter()

// 响应式数据
const room = ref({})
const timeSlots = ref([])

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 监听房间数据变化
watch(() => props.roomData, (newData) => {
  if (newData && Object.keys(newData).length > 0) {
    room.value = { ...newData }
    generateTimeSlots()
  }
}, { immediate: true, deep: true })

// 生成时间段
const generateTimeSlots = () => {
  const slots = []
  const startHour = 8
  const endHour = 22
  
  for (let hour = startHour; hour < endHour; hour += 2) {
    const timeStr = `${hour.toString().padStart(2, '0')}:00-${(hour + 2).toString().padStart(2, '0')}:00`
    
    // 模拟预约状态
    const random = Math.random()
    let status, statusText, username
    
    if (room.value.status === 'MAINTENANCE') {
      status = 'maintenance'
      statusText = '维护中'
    } else if (random < 0.3) {
      status = 'occupied'
      statusText = '已预约'
      username = ['张三', '李四', '王五', '赵六'][Math.floor(Math.random() * 4)]
    } else {
      status = 'available'
      statusText = '可预约'
    }
    
    slots.push({
      time: timeStr,
      status,
      statusText,
      username
    })
  }
  
  timeSlots.value = slots
}

// 预约房间
const bookRoom = () => {
  if (room.value.status !== 'AVAILABLE') {
    ElMessage.warning('房间当前不可预约')
    return
  }
  
  emit('book', room.value)
  visible.value = false
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
}

// 获取设施图标
const getFacilityIcon = (facility) => {
  const iconMap = {
    '空调': Lightning,
    '投影仪': VideoCamera,
    '白板': Monitor,
    'WiFi': Connection,
    '插座': Lightning,
    '饮水机': Coffee,
    '音响设备': Microphone,
    '电话': Phone,
    '打印机': Printer
  }
  return iconMap[facility] || Monitor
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

const getDefaultImage = (name) => {
  return `https://via.placeholder.com/400x250/409EFF/FFFFFF?text=${encodeURIComponent(name)}`
}
</script>

<style scoped>
.room-detail-content {
  max-height: 70vh;
  overflow-y: auto;
}

.room-header {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
}

.room-image {
  flex-shrink: 0;
  width: 250px;
  height: 180px;
  border-radius: 8px;
  overflow: hidden;
}

.room-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.room-basic-info {
  flex: 1;
}

.room-basic-info h2 {
  margin: 0 0 12px 0;
  font-size: 24px;
  color: #303133;
}

.room-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.capacity,
.location {
  color: #606266;
  font-size: 14px;
}

.room-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  min-width: 80px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.facilities-section,
.schedule-section,
.notice-section {
  margin-bottom: 24px;
}

.facilities-section h3,
.schedule-section h3,
.notice-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 8px;
}

.facilities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 12px;
}

.facility-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f0f9ff;
  border: 1px solid #e1f5fe;
  border-radius: 6px;
  color: #0277bd;
}

.facility-icon {
  font-size: 16px;
}

.time-slots {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 8px;
}

.time-slot {
  padding: 12px;
  border-radius: 6px;
  text-align: center;
  border: 1px solid #ebeef5;
}

.time-slot.available {
  background: #f0f9ff;
  border-color: #409EFF;
  color: #409EFF;
}

.time-slot.occupied {
  background: #fef0f0;
  border-color: #f56c6c;
  color: #f56c6c;
}

.time-slot.maintenance {
  background: #fdf6ec;
  border-color: #e6a23c;
  color: #e6a23c;
}

.slot-time {
  font-weight: 600;
  margin-bottom: 4px;
}

.slot-status {
  font-size: 12px;
  margin-bottom: 2px;
}

.slot-user {
  font-size: 11px;
  opacity: 0.8;
}

.notice-list {
  margin: 0;
  padding-left: 20px;
  color: #606266;
  line-height: 1.8;
}

.notice-list li {
  margin-bottom: 8px;
}

.dialog-footer {
  text-align: right;
}

@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 95% !important;
    margin: 2vh auto;
  }
  
  .room-header {
    flex-direction: column;
  }
  
  .room-image {
    width: 100%;
    height: 200px;
  }
  
  .room-stats {
    justify-content: space-around;
  }
  
  .facilities-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .time-slots {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>