<template>
  <!-- 通用确认对话框 -->
  <el-dialog
    v-model="dialogVisible"
    :title="title"
    :width="width"
    :before-close="handleClose"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
  >
    <div class="confirm-content">
      <!-- 图标 -->
      <div class="confirm-icon" :class="iconClass">
        <el-icon :size="48">
          <component :is="iconComponent" />
        </el-icon>
      </div>
      
      <!-- 消息内容 -->
      <div class="confirm-message">
        <div class="message-title">{{ messageTitle }}</div>
        <div v-if="messageContent" class="message-content">
          {{ messageContent }}
        </div>
        
        <!-- 详细信息 -->
        <div v-if="details && details.length > 0" class="message-details">
          <el-collapse v-model="activeDetails">
            <el-collapse-item title="查看详细信息" name="details">
              <ul class="details-list">
                <li v-for="(detail, index) in details" :key="index">
                  {{ detail }}
                </li>
              </ul>
            </el-collapse-item>
          </el-collapse>
        </div>
        
        <!-- 输入框（用于需要用户输入的确认） -->
        <div v-if="requireInput" class="confirm-input">
          <el-input
            v-model="inputValue"
            :placeholder="inputPlaceholder"
            :type="inputType"
            clearable
            @keyup.enter="handleConfirm"
          />
          <div v-if="inputError" class="input-error">
            {{ inputError }}
          </div>
        </div>
        
        <!-- 复选框（用于重要操作的二次确认） -->
        <div v-if="requireCheck" class="confirm-check">
          <el-checkbox v-model="checkValue">
            {{ checkText }}
          </el-checkbox>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" :disabled="loading">
          {{ cancelText }}
        </el-button>
        <el-button 
          :type="confirmButtonType" 
          @click="handleConfirm"
          :loading="loading"
          :disabled="!canConfirm"
        >
          {{ confirmText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { 
  WarningFilled, 
  QuestionFilled, 
  InfoFilled, 
  SuccessFilled,
  CircleCloseFilled
} from '@element-plus/icons-vue'

/**
 * 通用确认对话框组件
 * 功能：提供统一的确认对话框，支持多种类型和自定义配置
 */

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  type: {
    type: String,
    default: 'warning', // warning, question, info, success, error
    validator: (value) => ['warning', 'question', 'info', 'success', 'error'].includes(value)
  },
  title: {
    type: String,
    default: '确认操作'
  },
  messageTitle: {
    type: String,
    required: true
  },
  messageContent: {
    type: String,
    default: ''
  },
  details: {
    type: Array,
    default: () => []
  },
  confirmText: {
    type: String,
    default: '确定'
  },
  cancelText: {
    type: String,
    default: '取消'
  },
  width: {
    type: String,
    default: '420px'
  },
  requireInput: {
    type: Boolean,
    default: false
  },
  inputPlaceholder: {
    type: String,
    default: '请输入'
  },
  inputType: {
    type: String,
    default: 'text'
  },
  inputValidator: {
    type: Function,
    default: null
  },
  requireCheck: {
    type: Boolean,
    default: false
  },
  checkText: {
    type: String,
    default: '我已确认此操作'
  },
  loading: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'confirm', 'cancel'])

// 响应式数据
const activeDetails = ref([])
const inputValue = ref('')
const inputError = ref('')
const checkValue = ref(false)

// 计算属性
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const iconComponent = computed(() => {
  const iconMap = {
    warning: WarningFilled,
    question: QuestionFilled,
    info: InfoFilled,
    success: SuccessFilled,
    error: CircleCloseFilled
  }
  return iconMap[props.type] || WarningFilled
})

const iconClass = computed(() => {
  return `icon-${props.type}`
})

const confirmButtonType = computed(() => {
  const typeMap = {
    warning: 'warning',
    question: 'primary',
    info: 'primary',
    success: 'success',
    error: 'danger'
  }
  return typeMap[props.type] || 'primary'
})

const canConfirm = computed(() => {
  // 如果需要输入，检查输入是否有效
  if (props.requireInput) {
    if (!inputValue.value.trim()) return false
    if (inputError.value) return false
  }
  
  // 如果需要复选框确认，检查是否已勾选
  if (props.requireCheck && !checkValue.value) {
    return false
  }
  
  return true
})

/**
 * 验证输入
 */
const validateInput = () => {
  if (!props.requireInput) return true
  
  inputError.value = ''
  
  if (!inputValue.value.trim()) {
    inputError.value = '请输入内容'
    return false
  }
  
  if (props.inputValidator) {
    const result = props.inputValidator(inputValue.value)
    if (result !== true) {
      inputError.value = result || '输入格式不正确'
      return false
    }
  }
  
  return true
}

/**
 * 处理确认
 */
const handleConfirm = () => {
  if (!validateInput()) return
  
  const data = {
    inputValue: props.requireInput ? inputValue.value : null,
    checkValue: props.requireCheck ? checkValue.value : null
  }
  
  emit('confirm', data)
}

/**
 * 处理取消
 */
const handleCancel = () => {
  emit('cancel')
  handleClose()
}

/**
 * 处理关闭
 */
const handleClose = () => {
  // 重置状态
  inputValue.value = ''
  inputError.value = ''
  checkValue.value = false
  activeDetails.value = []
  
  dialogVisible.value = false
}

// 监听输入变化，实时验证
const watchInput = () => {
  if (props.requireInput && inputValue.value) {
    validateInput()
  }
}
</script>

<style scoped>
.confirm-content {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px 0;
}

/* 图标样式 */
.confirm-icon {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 50%;
}

.icon-warning {
  background: #fdf6ec;
  color: #e6a23c;
}

.icon-question {
  background: #ecf5ff;
  color: #409eff;
}

.icon-info {
  background: #f0f9ff;
  color: #909399;
}

.icon-success {
  background: #f0f9ff;
  color: #67c23a;
}

.icon-error {
  background: #fef0f0;
  color: #f56c6c;
}

/* 消息内容 */
.confirm-message {
  flex: 1;
  min-width: 0;
}

.message-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  line-height: 1.4;
}

.message-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 16px;
}

/* 详细信息 */
.message-details {
  margin-bottom: 16px;
}

.details-list {
  margin: 0;
  padding-left: 20px;
  color: #606266;
  font-size: 13px;
}

.details-list li {
  margin-bottom: 4px;
  line-height: 1.4;
}

/* 输入框 */
.confirm-input {
  margin-bottom: 16px;
}

.input-error {
  color: #f56c6c;
  font-size: 12px;
  margin-top: 4px;
}

/* 复选框 */
.confirm-check {
  margin-bottom: 16px;
}

/* 对话框底部 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .confirm-content {
    flex-direction: column;
    text-align: center;
  }
  
  .confirm-icon {
    align-self: center;
  }
  
  .dialog-footer {
    flex-direction: column;
  }
  
  .dialog-footer .el-button {
    width: 100%;
  }
}
</style>