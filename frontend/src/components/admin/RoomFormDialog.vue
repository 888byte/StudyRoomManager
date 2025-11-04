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
          <el-radio label="AVAILABLE">可用</el-radio>
          <el-radio label="MAINTENANCE">维护中</el-radio>
        </el-radio-group>
      </el-form-item>
      
      <el-form-item label="房间设施" prop="facilities">
        <el-checkbox-group v-model="form.facilities">
          <el-checkbox label="空调">空调</el-checkbox>
          <el-checkbox label="投影仪">投影仪</el-checkbox>
          <el-checkbox label="白板">白板</el-checkbox>
          <el-checkbox label="WiFi">WiFi</el-checkbox>
          <el-checkbox label="插座">插座</el-checkbox>
          <el-checkbox label="饮水机">饮水机</el-checkbox>
          <el-checkbox label="音响设备">音响设备</el-checkbox>
          <el-checkbox label="电脑">电脑</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      
      <el-form-item label="房间图片" prop="image">
        <el-upload
          class="room-image-uploader"
          :action="uploadAction"
          :show-file-list="false"
          :on-success="handleImageSuccess"
          :before-upload="beforeImageUpload"
          :headers="uploadHeaders"
        >
          <img v-if="form.image" :src="form.image" class="room-image" />
          <el-icon v-else class="room-image-uploader-icon"><Plus /></el-icon>
        </el-upload>
        <div class="upload-tip">
          只能上传jpg/png文件，且不超过2MB
        </div>
      </el-form-item>
      
      <el-form-item label="备注信息">
        <el-input 
          v-model="form.description" 
          type="textarea" 
          :rows="3"
          placeholder="请输入备注信息（可选）"
          maxlength="500"
          show-word-limit
        />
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
  isEdit: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'submit'])

// 响应式数据
const formRef = ref(null)
const loading = ref(false)

// 表单数据
const form = reactive({
  name: '',
  capacity: 1,
  location: '',
  status: 'AVAILABLE',
  facilities: [],
  image: '',
  description: ''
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

// 上传配置
const uploadAction = ref('/api/upload/image') // 实际项目中需要配置真实的上传接口
const uploadHeaders = ref({
  'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
})

// 监听房间数据变化
watch(() => props.roomData, (newData) => {
  if (newData && Object.keys(newData).length > 0) {
    Object.assign(form, {
      name: newData.name || '',
      capacity: newData.capacity || 1,
      location: newData.location || '',
      status: newData.status || 'AVAILABLE',
      facilities: newData.facilities || [],
      image: newData.image || '',
      description: newData.description || ''
    })
  }
}, { immediate: true, deep: true })

// 监听对话框显示状态
watch(visible, (newVisible) => {
  if (newVisible && !props.isEdit) {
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
    status: 'AVAILABLE',
    facilities: [],
    image: '',
    description: ''
  })
  
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 处理图片上传成功
const handleImageSuccess = (response) => {
  if (response.code === 200) {
    form.image = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 上传前验证
const beforeImageUpload = (file) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPGOrPNG) {
    ElMessage.error('只能上传 JPG/PNG 格式的图片!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    // 构造提交数据
    const submitData = {
      ...form,
      id: props.isEdit ? props.roomData.id : undefined
    }
    
    // 触发提交事件
    emit('submit', submitData)
    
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