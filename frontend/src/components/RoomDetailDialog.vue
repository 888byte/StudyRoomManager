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
          <!-- 修复图片显示：优先后端img，兼容 /uploads/** 前缀与错误回退 -->
          <img :src="getRoomImage(room)" :alt="room.name" @error="handleImageError" />
        </div>
        <div class="room-basic-info">
          <h2>{{ room.name }}</h2>
          <div class="room-meta">
            <!-- 统一中文状态映射 -->
            <el-tag :type="getStatusType(room.status)" size="large">
              {{ getStatusText(room.status) }}
            </el-tag>
            <span class="capacity">容量：{{ room.capacity }}人</span>
            <span class="location">位置：{{ room.location }}</span>
            <span v-if="room.unused !== undefined" class="unused">剩余座位：{{ room.unused }}个</span>
          </div>
        </div>
      </div>
      <!-- 预约须知（保留静态说明） -->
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
          :disabled="room.status !== '可用'"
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

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 原有 roomData 保留
  roomData: {
    type: Object,
    default: () => ({})
  },
  // 新增：兼容父组件传入的 room
  room: {
    type: Object,
    default: () => ({})
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'book'])

const router = useRouter()

// 响应式数据
const room = ref({})
// 仅保留房间对象

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 监听房间数据变化（优先使用 props.room，其次 props.roomData）
const pickIncomingRoom = () => {
  const r = props.room && Object.keys(props.room).length > 0 ? props.room : props.roomData
  return r && Object.keys(r).length > 0 ? r : null
}

watch(() => ({ a: props.room, b: props.roomData }), () => {
  const incoming = pickIncomingRoom()
  if (incoming) {
    room.value = { ...incoming }
  }
}, { immediate: true, deep: true })

// 移除模拟时间段与设施等非表字段逻辑

// 预约房间
const bookRoom = () => {
  // 中文状态判断：仅“可用”允许预约
  if (room.value.status !== '可用') {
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

// 删除设施图标相关代码

// 工具函数
/**
 * 状态与图片工具函数
 * - 统一使用中文状态：可用/维护中/已使用
 * - 图片URL兼容：当为 /uploads/** 时自动补齐 /api 前缀
 */
const getStatusType = (status) => {
  const map = {
    '可用': 'success',
    '维护中': 'warning',
    '已使用': 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => status || '未知'

const defaultImage = (name) => {
  // 使用内联 SVG data URI 作为占位图，避免外链证书问题
  const title = encodeURIComponent(name || 'Study Room')
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='400' height='250'>
    <rect width='100%' height='100%' fill='#409EFF'/>
    <text x='50%' y='50%' font-size='22' fill='#ffffff' text-anchor='middle' dominant-baseline='middle'>${title}</text>
  </svg>`
  return `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`
}

const getRoomImage = (r) => {
  const url = r?.img || r?.image
  if (!url) return defaultImage(r?.name)
  if (url.startsWith('http')) return url
  if (url.startsWith('/api/')) return url
  if (url.startsWith('/uploads/')) return `/api${url}`
  return url
}

const handleImageError = (e) => {
  e.target.src = defaultImage(room.value?.name)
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

.notice-section,
.notice-section {
  margin-bottom: 24px;
}
.notice-section h3,
.notice-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 8px;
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
  
}
</style>
