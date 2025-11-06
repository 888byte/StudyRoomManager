<template>
  <!-- 房间卡片组件 -->
  <el-card 
    class="room-card" 
    :class="{ 'room-card--disabled': !room.available }"
    shadow="hover"
    @click="handleCardClick"
  >
    <!-- 房间图片 -->
    <div class="room-image">
      <img 
        :src="(room.img || room.image || defaultImage)" 
        :alt="room.name"
        @error="handleImageError"
      />
      
      <!-- 状态标签 -->
      <div class="room-status">
        <el-tag 
          :type="getStatusType(room.status)" 
          size="small"
          effect="dark"
        >
          {{ room.status }}
        </el-tag>
      </div>
      
      <!-- 收藏按钮 -->
      <div v-if="showFavorite" class="room-favorite" @click.stop="handleFavorite">
        <el-icon :class="{ 'is-favorite': room.isFavorite }">
          <StarFilled v-if="room.isFavorite" />
          <Star v-else />
        </el-icon>
      </div>
    </div>

    <!-- 房间信息 -->
    <div class="room-info">
      <!-- 房间名称和容量 -->
      <div class="room-header">
        <h3 class="room-name">{{ room.name }}</h3>
        <div class="room-capacity">
          <el-icon><User /></el-icon>
          <span>{{ room.capacity }}人</span>
        </div>
      </div>
      
      <!-- 房间位置 -->
      <div class="room-location">
        <el-icon><Location /></el-icon>
        <span>{{ room.location }}</span>
      </div>
      
      <!-- 房间设施 -->
      <div v-if="room.facilities && room.facilities.length > 0" class="room-facilities">
        <el-tag
          v-for="facility in room.facilities.slice(0, 3)"
          :key="facility"
          size="small"
          class="facility-tag"
        >
          {{ facility }}
        </el-tag>
        <span v-if="room.facilities.length > 3" class="more-facilities">
          +{{ room.facilities.length - 3 }}
        </span>
      </div>
      
      <!-- 使用率（管理端显示） -->
      <div v-if="showUsageRate && room.usageRate !== undefined" class="room-usage">
        <div class="usage-label">使用率</div>
        <el-progress 
          :percentage="room.usageRate" 
          :stroke-width="6"
          :show-text="false"
        />
        <span class="usage-text">{{ room.usageRate }}%</span>
      </div>
      
      <!-- 今日预约（管理端显示） -->
      <div v-if="showTodayBookings && room.todayBookings !== undefined" class="room-bookings">
        <div class="bookings-info">
          <span class="bookings-label">今日预约</span>
          <span class="bookings-count">{{ room.todayBookings }}次</span>
        </div>
      </div>
      
      <!-- 价格信息 -->
      <div v-if="room.price" class="room-price">
        <span class="price-label">价格</span>
        <span class="price-value">¥{{ room.price }}/小时</span>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="room-actions">
      <slot name="actions" :room="room">
        <!-- 默认操作按钮 -->
        <el-button 
          v-if="showBookButton"
          type="primary" 
          size="small"
          :disabled="!room.available"
          @click.stop="handleBook"
        >
          <el-icon><Calendar /></el-icon>
          {{ room.available ? '立即预约' : '不可预约' }}
        </el-button>
        
        <el-button 
          v-if="showDetailButton"
          size="small"
          @click.stop="handleViewDetail"
        >
          <el-icon><View /></el-icon>
          查看详情
        </el-button>
      </slot>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="room-loading">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User,
  Location,
  Calendar,
  View,
  Star,
  StarFilled,
  Loading
} from '@element-plus/icons-vue'

/**
 * 房间卡片组件
 * 功能：展示房间信息，支持预约、查看详情等操作
 */

// Props
const props = defineProps({
  room: {
    type: Object,
    required: true
  },
  showFavorite: {
    type: Boolean,
    default: false
  },
  showUsageRate: {
    type: Boolean,
    default: false
  },
  showTodayBookings: {
    type: Boolean,
    default: false
  },
  showBookButton: {
    type: Boolean,
    default: true
  },
  showDetailButton: {
    type: Boolean,
    default: true
  },
  loading: {
    type: Boolean,
    default: false
  },
  clickable: {
    type: Boolean,
    default: true
  }
})

// Emits
const emit = defineEmits(['book', 'view-detail', 'favorite', 'card-click'])

// 计算属性
const defaultImage = computed(() => {
  // 根据房间名称生成默认图片
  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  const colorIndex = props.room.name.charCodeAt(0) % colors.length
  const color = colors[colorIndex]
  
  return `data:image/svg+xml;base64,${btoa(`
    <svg width="300" height="200" xmlns="http://www.w3.org/2000/svg">
      <rect width="100%" height="100%" fill="${color}"/>
      <text x="50%" y="50%" font-family="Arial" font-size="24" fill="white" text-anchor="middle" dy=".3em">
        ${props.room.name}
      </text>
    </svg>
  `)}`
})

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const statusMap = {
    '可用': 'success',
    '维护中': 'warning',
    '已使用': 'danger',
    '不可用': 'info'
  }
  return statusMap[status] || 'info'
}

/**
 * 处理图片加载错误
 */
const handleImageError = (event) => {
  event.target.src = defaultImage.value
}

/**
 * 处理卡片点击
 */
const handleCardClick = () => {
  if (props.clickable) {
    emit('card-click', props.room)
  }
}

/**
 * 处理预约
 */
const handleBook = () => {
  if (!props.room.available) {
    ElMessage.warning('该房间当前不可预约')
    return
  }
  emit('book', props.room)
}

/**
 * 处理查看详情
 */
const handleViewDetail = () => {
  emit('view-detail', props.room)
}

/**
 * 处理收藏
 */
const handleFavorite = () => {
  emit('favorite', props.room)
}
</script>

<style scoped>
.room-card {
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.room-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.room-card--disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.room-card--disabled:hover {
  transform: none;
  box-shadow: none;
}

/* 房间图片 */
.room-image {
  position: relative;
  width: 100%;
  height: 160px;
  overflow: hidden;
  border-radius: 4px 4px 0 0;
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

/* 状态标签 */
.room-status {
  position: absolute;
  top: 8px;
  left: 8px;
}

/* 收藏按钮 */
.room-favorite {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  color: #909399;
}

.room-favorite:hover {
  background: white;
  transform: scale(1.1);
}

.room-favorite .is-favorite {
  color: #f56c6c;
}

/* 房间信息 */
.room-info {
  flex: 1;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 房间头部 */
.room-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
}

.room-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  line-height: 1.2;
  flex: 1;
}

.room-capacity {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 14px;
  white-space: nowrap;
}

/* 房间位置 */
.room-location {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #606266;
  font-size: 14px;
}

/* 房间设施 */
.room-facilities {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  align-items: center;
}

.facility-tag {
  font-size: 12px;
}

.more-facilities {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
}

/* 使用率 */
.room-usage {
  display: flex;
  align-items: center;
  gap: 8px;
}

.usage-label {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.usage-text {
  font-size: 12px;
  color: #606266;
  white-space: nowrap;
}

/* 今日预约 */
.room-bookings {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.bookings-label {
  font-size: 12px;
  color: #909399;
}

.bookings-count {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
}

/* 价格信息 */
.room-price {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.price-label {
  font-size: 12px;
  color: #909399;
}

.price-value {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

/* 操作按钮 */
.room-actions {
  padding: 0 16px 16px;
  display: flex;
  gap: 8px;
}

.room-actions .el-button {
  flex: 1;
}

/* 加载状态 */
.room-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.room-loading .el-icon {
  font-size: 24px;
  color: #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .room-image {
    height: 120px;
  }
  
  .room-name {
    font-size: 16px;
  }
  
  .room-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .room-actions {
    flex-direction: column;
  }
}

@media (max-width: 480px) {
  .room-info {
    padding: 12px;
    gap: 8px;
  }
  
  .room-actions {
    padding: 0 12px 12px;
  }
}
</style>
