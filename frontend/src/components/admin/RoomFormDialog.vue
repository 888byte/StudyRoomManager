<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑房间' : '添加房间'"
    width="600px"
    :before-close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="房间名称" prop="name">
        <el-input 
          v-model="form.name" 
          placeholder="请输入房间名称，如：A101"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>
      
      <el-form-item label="座位容量" prop="capacity">
        <el-input-number 
          v-model="form.capacity" 
          :min="1" 
          :max="200"
          placeholder="请输入座位容量"
          style="width: 100%"
        />
      </el-form-item>
      
      <el-form-item label="位置信息" prop="location">
        <el-input 
          v-model="form.location" 
          placeholder="请输入位置信息，如：图书馆1楼"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>
      
  <el-form-item label="房间状态" prop="status">
    <el-radio-group v-model="form.status">
      <el-radio label="可用">可用</el-radio>
      <el-radio label="维护中">维护中</el-radio>
    </el-radio-group>
  </el-form-item>
      
  <el-form-item label="房间图片" prop="img">
        <el-upload
          ref="uploadRef"
          class="room-image-uploader"
          :action="uploadAction"
          :show-file-list="false"
          :on-success="handleImageSuccess"
          :before-upload="beforeImageUpload"
          :headers="uploadHeaders"
          :http-request="uploadRequest"
          :multiple="false"
          :limit="1"
          accept="image/jpeg,image/png"
        >
          <img v-if="form.img" :src="form.img" class="room-image" />
          <el-icon v-else class="room-image-uploader-icon"><Plus /></el-icon>
        </el-upload>
        <div class="upload-tip">
          仅支持 JPG/PNG，大小不超过 2MB
        </div>
      </el-form-item>
      
  
    </el-form>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          {{ isEdit ? '保存' : '添加' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'
import request from '@/utils/request'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  roomData: {
    type: Object,
    default: () => ({})
  },
  // 兼容父组件可能传入的 room 字段
  room: {
    type: Object,
    default: () => ({})
  },
  // 兼容父组件传入的模式：add/edit
  mode: {
    type: String,
    default: 'add'
  },
  isEdit: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'submit', 'success'])

// 响应式数据
const formRef = ref(null)
const loading = ref(false)
const uploadRef = ref(null)

// 表单数据
const form = reactive({
  name: '',
  capacity: 1,
  location: '',
  // 与数据库 status 字段保持一致（中文值）
  status: '可用',
  img: ''
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入房间名称', trigger: 'blur' },
    { min: 2, max: 50, message: '房间名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  capacity: [
    { required: true, message: '请输入座位容量', trigger: 'blur' },
    { type: 'number', min: 1, max: 200, message: '座位容量必须在 1 到 200 之间', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入位置信息', trigger: 'blur' },
    { min: 2, max: 100, message: '位置信息长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择房间状态', trigger: 'change' }
  ]
}

// 计算属性
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 是否编辑模式（兼容 isEdit 与 mode="edit"）
const isEdit = computed(() => props.isEdit || props.mode === 'edit')

// 上传配置
const uploadAction = ref('/api/upload/image') // 上传接口，返回可访问URL
// 使用统一的 getToken()，避免与本地存储键不一致导致 401
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken() || ''}`
}))

// 监听房间数据变化
// 兼容父组件传入的 room 或 roomData
watch(() => (props.roomData && Object.keys(props.roomData).length > 0 ? props.roomData : props.room), (newData) => {
  if (newData && Object.keys(newData).length > 0) {
    Object.assign(form, {
      name: newData.name || '',
      capacity: newData.capacity || 1,
      location: newData.location || '',
      status: newData.status || '可用',
      // 兼容旧字段 image，优先使用后端img
      img: newData.img || newData.image || ''
    })
  }
}, { immediate: true, deep: true })

// 监听对话框显示状态
watch(visible, (newVisible) => {
  if (newVisible && !isEdit.value) {
    // 新增时重置表单
    resetForm()
  }
})

// 重置表单
const resetForm = () => {
  Object.assign(form, {
    name: '',
    capacity: 1,
    location: '',
    status: '可用',
    img: ''
  })
  
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 处理图片上传成功
const handleImageSuccess = (response) => {
  if (response.code === 200) {
    form.img = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 上传前验证
const beforeImageUpload = (file) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  if (!isJPGOrPNG) {
    ElMessage.error('只能上传 JPG/PNG 格式的图片!')
    return false
  }
  // 前置大小校验，与后端限制保持一致（2MB）
  const maxSizeMB = 2
  const fileSizeMB = file.size / 1024 / 1024
  if (fileSizeMB > maxSizeMB) {
    ElMessage.error(`图片大小不能超过 ${maxSizeMB}MB`)
    return false
  }
  return true
}

// 使用 axios 自定义上传，增强稳定性并复用统一请求拦截器
const uploadRequest = async ({ file, onError, onSuccess, onProgress }) => {
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await request({
      url: '/upload/image',
      method: 'post',
      data: formData,
      // 不手动设置 Content-Type，让浏览器自动附加 boundary，避免服务端解析异常
      timeout: 30000,
      onUploadProgress: (e) => {
        if (e.total) {
          const percent = Math.round((e.loaded / e.total) * 100)
          onProgress && onProgress({ percent })
        }
      }
    })
    // 统一处理返回，将图片URL写入表单
    const url = res?.url || res?.data?.url || res
    if (url) {
      onSuccess && onSuccess({ code: 200, data: { url } })
    } else {
      throw new Error('上传返回异常，无图片URL')
    }
  } catch (err) {
    // 精细化错误提示，减少“网络错误”困惑
    const status = err?.response?.status
    const serverMsg = err?.response?.data?.message
    const msg = serverMsg
      || (String(err?.message || '').includes('ERR_CONNECTION_RESET') ? '网络连接被重置，请检查后端服务或减小图片大小' : null)
      || '图片上传失败，请稍后重试'
    ElMessage.error(msg)
    onError && onError(err)
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    // 构造提交数据（严格遵循数据库字段：name、capacity、location、status、id）
    // 兼容父组件可能通过 room 或 roomData 传入对象
    const currentId = (props.roomData && props.roomData.id) || (props.room && props.room.id)
    const submitData = {
      name: form.name,
      capacity: form.capacity,
      location: form.location,
      status: form.status,
      img: form.img || undefined,
      // 使用 isEdit 计算属性判断是否为编辑模式，避免 props.isEdit 为 false 时漏传 ID
      id: isEdit.value ? currentId : undefined
    }
    
    // 触发提交事件
    emit('submit', submitData)
    // 兼容父组件使用@success
    emit('success', submitData)
    
  } catch (error) {
    console.error('表单验证失败:', error)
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
  
  // 延迟重置表单，避免关闭动画时看到表单重置
  setTimeout(() => {
    if (!props.isEdit) {
      resetForm()
    }
  }, 300)
}

// 暴露方法给父组件
defineExpose({
  resetForm,
  setLoading: (value) => {
    loading.value = value
  }
})
</script>

<style scoped>
.room-image-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
  width: 200px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.room-image-uploader:hover {
  border-color: #409EFF;
}

.room-image-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.room-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  /* 避免图片元素拦截点击事件，保证点击打开文件选择框 */
  pointer-events: none;
}

.upload-tip {
  font-size: 12px;
  color: #606266;
  margin-top: 8px;
}

.dialog-footer {
  text-align: right;
}

:deep(.el-checkbox-group) {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 12px;
}

:deep(.el-checkbox) {
  margin-right: 0;
}

:deep(.el-form-item__content) {
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 90% !important;
    margin: 5vh auto;
  }
  
  :deep(.el-checkbox-group) {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
