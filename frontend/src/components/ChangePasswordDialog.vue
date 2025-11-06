<template>
  <!-- 修改密码对话框：仅提交旧密码与新密码 -->
  <el-dialog v-model="dialogVisible" title="修改密码" width="480px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="当前密码" prop="oldPassword">
        <el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入当前密码" />
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="form.newPassword" type="password" show-password placeholder="请输入新密码" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="close">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/auth'

/**
 * 修改密码对话框组件
 * 功能：提交旧密码与新密码到后端 /auth/change-password
 */

// Props & Emits
const props = defineProps({ modelValue: { type: Boolean, default: false } })
const emit = defineEmits(['update:modelValue', 'changed'])

// 可见性
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

// 表单
const formRef = ref()
const form = ref({ oldPassword: '', newPassword: '' })
const loading = ref(false)

// 校验规则
const rules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码长度至少 6 位', trigger: 'blur' }
  ]
}

const close = () => {
  dialogVisible.value = false
}

const reset = () => {
  form.value = { oldPassword: '', newPassword: '' }
  formRef.value?.resetFields()
}

const submit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    await changePassword(form.value)
    ElMessage.success('密码修改成功')
    emit('changed')
    reset()
    close()
  } catch (e) {
    ElMessage.error(e?.message || '密码修改失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.el-input {
  width: 260px;
}
</style>

