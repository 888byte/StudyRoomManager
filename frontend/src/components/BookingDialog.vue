<template>
  <el-dialog
    v-model="visible"
    title="预约自习室"
    width="600px"
    :before-close="handleClose"
  >
    <div v-if="room" class="booking-content">
      <!-- 房间信息 -->
      <div class="room-info">
        <h3>房间信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="房间名称">{{ room.name }}</el-descriptions-item>
          <el-descriptions-item label="容量">{{ room.capacity }}人</el-descriptions-item>
          <el-descriptions-item label="位置">{{ room.location }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(room.status)">
              {{ getStatusText(room.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="剩余座位">
            <el-tag type="info">{{ room.unused ?? 0 }} 个</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 预约表单 -->
      <div class="booking-form">
        <h3>预约信息</h3>
        <el-form
          ref="formRef"
          :model="bookingForm"
          :rules="formRules"
          label-width="100px"
        >
          <el-alert
            type="warning"
            :closable="false"
            show-icon
            style="margin-bottom: 12px"
            :title="`当前时间：${nowText}；营业时间：08:00 - 22:00`"
          />
          <el-form-item label="预约日期" prop="date">
            <el-date-picker
              v-model="bookingForm.date"
              type="date"
              placeholder="选择预约日期"
              :disabled-date="disabledDate"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="开始时间" prop="startTime">
            <el-time-picker
              v-model="bookingForm.startTime"
              placeholder="选择开始时间"
              format="HH:mm"
              value-format="HH:mm"
              :disabled-hours="disabledStartHours"
              :disabled-minutes="disabledStartMinutes"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="结束时间" prop="endTime">
            <el-time-picker
              v-model="bookingForm.endTime"
              placeholder="选择结束时间"
              format="HH:mm"
              value-format="HH:mm"
              :disabled-hours="disabledEndHours"
              :disabled-minutes="disabledEndMinutes"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="预约时长">
            <el-input
              :value="duration"
              readonly
              placeholder="自动计算"
              style="width: 100%"
            >
              <template #suffix>小时</template>
            </el-input>
          </el-form-item>
        </el-form>
      </div>

      <!-- 预约须知 -->
      <div class="booking-notice">
        <h3>预约须知</h3>
        <el-alert
          title="重要提醒"
          type="info"
          :closable="false"
          show-icon
        >
          <ul class="notice-list">
            <li>请按时到达，超时15分钟将自动取消预约</li>
            <li>使用期间请保持安静，不得影响他人学习</li>
            <li>请爱护公共设施，损坏需要赔偿</li>
            <li>每日最多可预约3个时段</li>
            <li>取消预约请提前30分钟操作</li>
          </ul>
        </el-alert>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button 
          type="primary" 
          @click="confirmBooking"
          :disabled="!canSubmit"
          :loading="loading"
        >
          确认预约
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useBookingStore } from '@/store/booking'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  room: {
    type: Object,
    default: () => ({})
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'success'])

// Store
const bookingStore = useBookingStore()

// 响应式数据
const formRef = ref()
const room = ref({})
const loading = ref(false)

const bookingForm = ref({
  date: '',
  startTime: '',
  endTime: ''
})

// 当前时间（每分钟更新一次）
const nowText = ref('')
let timer = null
const updateNowText = () => {
  const now = new Date()
  const hh = String(now.getHours()).padStart(2, '0')
  const mm = String(now.getMinutes()).padStart(2, '0')
  nowText.value = `${hh}:${mm}`
}
onMounted(() => {
  updateNowText()
  timer = setInterval(updateNowText, 60 * 1000)
})
onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})

// 表单验证规则
const formRules = {
  date: [
    { required: true, message: '请选择预约日期', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ]
}

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const duration = computed(() => {
  if (!bookingForm.value.startTime || !bookingForm.value.endTime) {
    return '0'
  }
  
  const start = new Date(`2000-01-01 ${bookingForm.value.startTime}`)
  const end = new Date(`2000-01-01 ${bookingForm.value.endTime}`)
  
  if (end <= start) {
    return '0'
  }
  
  const diff = (end - start) / (1000 * 60 * 60)
  return diff.toFixed(1)
})

const canSubmit = computed(() => {
  return bookingForm.value.date && 
         bookingForm.value.startTime && 
         bookingForm.value.endTime && 
         parseFloat(duration.value) > 0
})

// 监听房间数据变化
watch(() => props.room, (newData) => {
  if (newData && Object.keys(newData).length > 0) {
    room.value = { ...newData }
  }
}, { immediate: true, deep: true })

// 监听对话框显示状态
watch(visible, (newVisible) => {
  if (newVisible) {
    resetForm()
    initDefaultDateTime()
  }
})

// 重置表单
const resetForm = () => {
  bookingForm.value = {
    date: '',
    startTime: '',
    endTime: ''
  }
  
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 初始化默认日期与开始时间（当前时间向上取最近半小时；不在营业时间则取次日08:00）
const initDefaultDateTime = () => {
  const now = new Date()
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  bookingForm.value.date = today

  let hour = now.getHours()
  let minute = now.getMinutes()
  // 默认开始时间：当前时间向上取1分钟，允许分钟自由选择
  minute = minute + 1
  if (minute >= 60) { minute = 0; hour = hour + 1 }

  // 仅营业时间 08:00 - 22:00
  if (hour < 8) {
    hour = 8
    minute = 0
  }
  if (hour >= 22) {
    // 次日08:00
    const tomorrow = new Date(today)
    tomorrow.setDate(tomorrow.getDate() + 1)
    bookingForm.value.date = tomorrow
    hour = 8
    minute = 0
  }

  bookingForm.value.startTime = `${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}`
  // 默认结束时间为开始时间+1小时（若超出22点，则设为22:00）
  let endHour = hour + 1
  if (endHour > 22) endHour = 22
  bookingForm.value.endTime = `${String(endHour).padStart(2, '0')}:${String(minute).padStart(2, '0')}`
}

// 禁用日期（只能预约今天及以后7天内的日期）
const disabledDate = (time) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  const maxDate = new Date()
  maxDate.setDate(maxDate.getDate() + 7)
  maxDate.setHours(23, 59, 59, 999)
  
  return time < today || time > maxDate
}

// 公共：判断是否选择的是今天
const isTodaySelected = () => {
  if (!bookingForm.value.date) return false
  const d = new Date(bookingForm.value.date)
  const t = new Date()
  return d.getFullYear() === t.getFullYear() &&
         d.getMonth() === t.getMonth() &&
         d.getDate() === t.getDate()
}

// 开始时间：禁用小时（营业时间 08-22；若是今天，则禁用当前小时之前）
const disabledStartHours = () => {
  const hours = []
  // 非营业时间禁用
  for (let i = 0; i < 8; i++) hours.push(i)
  for (let i = 22; i < 24; i++) hours.push(i)
  if (isTodaySelected()) {
    const nowHour = new Date().getHours()
    for (let i = 8; i < nowHour; i++) hours.push(i)
  }
  return Array.from(new Set(hours)).sort((a,b) => a-b)
}

// 开始时间：禁用分钟（若选择今天且为当前小时，禁用早于当前分钟的选项）
const disabledStartMinutes = (hour) => {
  const disabled = []
  if (isTodaySelected()) {
    const now = new Date()
    const nowHour = now.getHours()
    const nowMinute = now.getMinutes()
    if (hour === nowHour) {
      for (let i = 0; i < nowMinute; i++) disabled.push(i)
    }
  }
  return Array.from(new Set(disabled)).sort((a,b) => a-b)
}

// 结束时间：禁用小时（营业时间 08-22；且必须晚于开始时间）
const disabledEndHours = () => {
  const hours = []
  for (let i = 0; i < 8; i++) hours.push(i)
  for (let i = 22; i < 24; i++) hours.push(i)
  const start = bookingForm.value.startTime
  if (start) {
    const [sh] = start.split(':').map(Number)
    for (let i = 8; i <= sh; i++) hours.push(i) // 禁用 <= 开始小时
  }
  return Array.from(new Set(hours)).sort((a,b) => a-b)
}

// 结束时间：禁用分钟（若与开始时间同小时，禁用小于等于开始分钟的选项）
const disabledEndMinutes = (hour) => {
  const disabled = []
  const start = bookingForm.value.startTime
  if (start) {
    const [sh, sm] = start.split(':').map(Number)
    if (hour === sh) {
      for (let i = 0; i <= sm; i++) disabled.push(i)
    }
  }
  return Array.from(new Set(disabled)).sort((a,b) => a-b)
}

// 确认预约
const confirmBooking = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()

    // 额外校验：若选择今天，开始时间不得早于当前时间（精确到分钟）
    if (isTodaySelected()) {
      const now = new Date()
      const [sh, sm] = bookingForm.value.startTime.split(':').map(Number)
      const startCompare = sh * 60 + sm
      const nowCompare = now.getHours() * 60 + now.getMinutes()
      if (startCompare < nowCompare) {
        ElMessage.error('开始时间不得早于当前时间')
        return
      }
    }
    
    loading.value = true
    
    // 格式化时间为后端要求：yyyy-MM-dd'T'HH:mm:ss
    const formatDate = (d) => {
      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
    const dateObj = bookingForm.value.date instanceof Date
      ? bookingForm.value.date
      : new Date(bookingForm.value.date)
    const dateStr = formatDate(dateObj)
    const startStr = `${dateStr}T${bookingForm.value.startTime}:00`
    const endStr = `${dateStr}T${bookingForm.value.endTime}:00`

    // 调用真实创建预约接口（userId 后端从 JWT 提取）
    await bookingStore.addBooking({
      roomId: room.value.id,
      startTime: startStr,
      endTime: endStr
    })

    emit('success')
    ElMessage.success('预约成功！')
    visible.value = false
    
  } catch (error) {
    console.error('预约失败:', error)
    ElMessage.error('预约失败，请重试')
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
    '可用': 'success',
    '已使用': 'warning',
    '维护中': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    '可用': '可用',
    '已使用': '使用中',
    '维护中': '维护中'
  }
  return texts[status] || '未知'
}
</script>

<style scoped>
.booking-content {
  max-height: 70vh;
  overflow-y: auto;
}

.room-info,
.booking-form,
.booking-notice,
.fee-info {
  margin-bottom: 24px;
}

.room-info h3,
.booking-form h3,
.booking-notice h3,
.fee-info h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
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

.fee-details { display: none; }
.fee-item { display: none; }
.fee-value { display: none; }
.total-fee { display: none; }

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
  
  .booking-content {
    max-height: 75vh;
  }
  
  :deep(.el-descriptions) {
    font-size: 12px;
  }
}
</style>
