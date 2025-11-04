<template>
  <!-- 预约详情对话框 -->
  <el-dialog
    v-model="dialogVisible"
    title="预约详情"
    width="600px"
    :before-close="handleClose"
  >
    <div v-if="booking" class="booking-detail">
      <!-- 基本信息 -->
      <div class="detail-section">
        <h3 class="section-title">基本信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预约ID">
            {{ booking.id }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(booking.status)" size="small">
              {{ booking.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户">
            <div class="user-info">
              <el-avatar :size="24" :src="booking.userAvatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ booking.username }}</span>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="房间">
            <el-link type="primary" @click="handleViewRoom">
              {{ booking.roomName }}
            </el-link>
          </el-descriptions-item>
          <el-descriptions-item label="预约时间" :span="2">
            <div class="time-info">
              <div class="date">{{ formatDate(booking.startTime) }}</div>
              <div class="time-range">
                {{ formatTime(booking.startTime) }} - {{ formatTime(booking.endTime) }}
              </div>
              <div class="duration">
                时长：{{ getDuration(booking.startTime, booking.endTime) }}
              </div>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(booking.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="联系方式">
            {{ booking.userPhone || '未提供' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 房间信息 -->
      <div class="detail-section">
        <h3 class="section-title">房间信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="房间名称">
            {{ booking.roomName }}
          </el-descriptions-item>
          <el-descriptions-item label="容量">
            {{ booking.roomCapacity }}人
          </el-descriptions-item>
          <el-descriptions-item label="位置">
            {{ booking.roomLocation }}
          </el-descriptions-item>
          <el-descriptions-item label="设施">
            <el-tag
              v-for="facility in booking.roomFacilities"
              :key="facility"
              size="small"
              class="facility-tag"
            >
              {{ facility }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 预约历史 -->
      <div v-if="booking.history && booking.history.length > 0" class="detail-section">
        <h3 class="section-title">操作历史</h3>
        <el-timeline>
          <el-timeline-item
            v-for="item in booking.history"
            :key="item.id"
            :timestamp="formatDateTime(item.time)"
            :type="getHistoryType(item.action)"
          >
            <div class="history-item">
              <div class="history-action">{{ item.action }}</div>
              <div class="history-operator">操作人：{{ item.operator }}</div>
              <div v-if="item.remark" class="history-remark">{{ item.remark }}</div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <!-- 备注信息 -->
      <div v-if="booking.remark" class="detail-section">
        <h3 class="section-title">备注信息</h3>
        <el-input
          v-model="booking.remark"
          type="textarea"
          :rows="3"
          readonly
          placeholder="无备注"
        />
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">关闭</el-button>
        <el-button 
          v-if="canCancel"
          type="warning" 
          @click="handleCancel"
        >
          <el-icon><Close /></el-icon>
          取消预约
        </el-button>
        <el-button 
          v-if="canComplete"
          type="success" 
          @click="handleComplete"
        >
          <el-icon><Check /></el-icon>
          标记完成
        </el-button>
        <el-button 
          v-if="canEdit"
          type="primary" 
          @click="handleEdit"
        >
          <el-icon><Edit /></el-icon>
          编辑预约
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Close, Check, Edit } from '@element-plus/icons-vue'
import { formatDateTime, formatDate, formatTime } from '@/utils/date'

/**
 * 预约详情对话框组件
 * 功能：显示预约的详细信息，支持取消、完成等操作
 */

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  booking: {
    type: Object,
    default: null
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'cancel', 'complete', 'edit'])

// 计算属性
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const canCancel = computed(() => {
  return props.booking && props.booking.status === '预约中'
})

const canComplete = computed(() => {
  if (!props.booking || props.booking.status !== '预约中') return false
  
  // 只有当前时间超过结束时间才能标记为完成
  const now = new Date()
  const endTime = new Date(props.booking.endTime)
  return now >= endTime
})

const canEdit = computed(() => {
  return props.booking && props.booking.status === '预约中'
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
 * 获取历史操作类型
 */
const getHistoryType = (action) => {
  const actionMap = {
    '创建预约': 'primary',
    '修改预约': 'warning',
    '取消预约': 'danger',
    '完成预约': 'success'
  }
  return actionMap[action] || 'info'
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
 * 处理关闭
 */
const handleClose = () => {
  dialogVisible.value = false
}

/**
 * 处理查看房间
 */
const handleViewRoom = () => {
  ElMessage.info('跳转到房间详情页面')
  // 这里可以实现跳转到房间详情页面的逻辑
}

/**
 * 处理取消预约
 */
const handleCancel = () => {
  emit('cancel', props.booking)
}

/**
 * 处理完成预约
 */
const handleComplete = () => {
  emit('complete', props.booking)
}

/**
 * 处理编辑预约
 */
const handleEdit = () => {
  emit('edit', props.booking)
}
</script>

<style scoped>
.booking-detail {
  max-height: 600px;
  overflow-y: auto;
}

/* 详情区域 */
.detail-section {
  margin-bottom: 24px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.section-title {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  border-left: 4px solid #409eff;
  padding-left: 12px;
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
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.time-info .time-range {
  color: #606266;
  margin-bottom: 4px;
}

.time-info .duration {
  font-size: 12px;
  color: #909399;
}

/* 设施标签 */
.facility-tag {
  margin-right: 8px;
  margin-bottom: 4px;
}

/* 历史记录 */
.history-item {
  padding: 8px 0;
}

.history-action {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.history-operator {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.history-remark {
  font-size: 12px;
  color: #606266;
  background: #f5f7fa;
  padding: 8px;
  border-radius: 4px;
}

/* 对话框底部 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .dialog-footer {
    flex-direction: column;
  }
  
  .dialog-footer .el-button {
    width: 100%;
  }
}
</style>