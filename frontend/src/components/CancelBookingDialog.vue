<template>
  <el-dialog
    v-model="visible"
    title="取消预约"
    width="500px"
    :before-close="handleClose"
  >
    <div v-if="booking" class="cancel-booking-content">
      <!-- 预约信息 -->
      <div class="booking-info">
        <h3>预约信息</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="房间">{{ booking.roomName }}</el-descriptions-item>
          <el-descriptions-item label="预约时间">
            {{ formatDateTime(booking.startTime) }} - {{ formatDateTime(booking.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="预约状态">
            <el-tag :type="getStatusType(booking.status)">
              {{ getStatusText(booking.status) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 取消原因 -->
      <div class="cancel-reason">
        <h3>取消原因</h3>
        <el-radio-group v-model="cancelReason" class="reason-group">
          <el-radio label="临时有事">临时有事，无法按时到达</el-radio>
          <el-radio label="计划变更">学习计划有变更</el-radio>
          <el-radio label="身体不适">身体不适，无法前往</el-radio>
          <el-radio label="其他原因">其他原因</el-radio>
        </el-radio-group>
        
        <el-input
          v-if="cancelReason === '其他原因'"
          v-model="customReason"
          type="textarea"
          :rows="3"
          placeholder="请详细说明取消原因"
          maxlength="200"
          show-word-limit
          class="custom-reason-input"
        />
      </div>

      <!-- 取消须知 -->
      <div class="cancel-notice">
        <h3>取消须知</h3>
        <el-alert
          title="重要提醒"
          type="warning"
          :closable="false"
          show-icon
        >
          <ul class="notice-list">
            <li>取消预约后不可恢复，请谨慎操作</li>
            <li>频繁取消预约可能影响您的信用评级</li>
            <li>建议提前30分钟以上取消，避免资源浪费</li>
            <li>如有紧急情况，请联系管理员处理</li>
          </ul>
        </el-alert>
      </div>

      <!-- 确认信息 -->
      <div class="confirm-section">
        <el-checkbox v-model="confirmed">
          我已阅读并同意上述取消须知，确认取消此次预约
        </el-checkbox>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">保留预约</el-button>
        <el-button 
          type="danger" 
          @click="confirmCancel"
          :disabled="!canConfirm"
          :loading="loading"
        >
          确认取消
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useBookingStore } from '@/store/booking'
// 初始化预约 Store（之前遗漏，且错误地出现在 <style> 之后）
const bookingStore = useBookingStore()

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  booking: {
    type: Object,
    default: () => ({})
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'success'])

// 响应式数据
const booking = ref({})
const cancelReason = ref('')
const customReason = ref('')
const confirmed = ref(false)
const loading = ref(false)

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const canConfirm = computed(() => {
  const hasReason = cancelReason.value && 
    (cancelReason.value !== '其他原因' || customReason.value.trim())
  return hasReason && confirmed.value
})

// 监听预约数据变化
watch(() => props.booking, (newData) => {
  if (newData && Object.keys(newData).length > 0) {
    booking.value = { ...newData }
  }
}, { immediate: true, deep: true })

// 监听对话框显示状态
watch(visible, (newVisible) => {
  if (newVisible) {
    resetForm()
  }
})

// 重置表单
const resetForm = () => {
  cancelReason.value = ''
  customReason.value = ''
  confirmed.value = false
}

// 确认取消
const confirmCancel = async () => {
  if (!canConfirm.value) {
    ElMessage.warning('请完善取消信息')
    return
  }

  try {
    await ElMessageBox.confirm(
      '确定要取消这个预约吗？此操作不可撤销。',
      '确认取消',
      {
        confirmButtonText: '确定取消',
        cancelButtonText: '再想想',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )

    loading.value = true

    // 调用真实取消预约接口（后端无需原因参数）
    await bookingStore.removeBooking(booking.value.id)
    emit('success')
    
    ElMessage.success('预约已取消')
    visible.value = false

  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消预约失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

// 关闭对话框
const handleClose = () => {
  if (loading.value) {
    ElMessage.warning('正在处理中，请稍候...')
    return
  }
  
  visible.value = false
}

// 工具函数
const getStatusType = (status) => {
  const types = {
    '预约中': 'warning',
    '已结束': 'success',
    '已取消': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    '预约中': '预约中',
    '已结束': '已结束',
    '已取消': '已取消'
  }
  return texts[status] || '未知'
}

const formatDateTime = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}
</script>

<style scoped>
.cancel-booking-content {
  max-height: 60vh;
  overflow-y: auto;
}

.booking-info,
.cancel-reason,
.cancel-notice,
.confirm-section {
  margin-bottom: 24px;
}

.booking-info h3,
.cancel-reason h3,
.cancel-notice h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.reason-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reason-group :deep(.el-radio) {
  margin-right: 0;
  margin-bottom: 0;
}

.custom-reason-input {
  margin-top: 12px;
}

.notice-list {
  margin: 8px 0 0 0;
  padding-left: 20px;
  color: #606266;
  line-height: 1.6;
}

.notice-list li {
  margin-bottom: 6px;
}

.confirm-section {
  padding: 16px;
  background: #fafafa;
  border-radius: 6px;
  border-left: 4px solid #409EFF;
}

.dialog-footer {
  text-align: right;
}

:deep(.el-alert__content) {
  padding-left: 0;
}

:deep(.el-descriptions__body .el-descriptions__table) {
  border-collapse: collapse;
}

@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 95% !important;
    margin: 5vh auto;
  }
  
  .cancel-booking-content {
    max-height: 70vh;
  }
}
</style>
 
