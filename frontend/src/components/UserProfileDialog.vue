<template>
  <!-- 个人信息对话框：仅展示 user 表字段 -->
  <el-dialog v-model="dialogVisible" title="个人信息" width="480px">
    <el-descriptions :column="1" border>
      <el-descriptions-item label="用户ID">{{ profile.id }}</el-descriptions-item>
      <el-descriptions-item label="用户名">{{ profile.username }}</el-descriptions-item>
      <el-descriptions-item label="角色">
        <el-tag :type="profile.role === 'ADMIN' ? 'danger' : 'primary'">
          {{ profile.role === 'ADMIN' ? '管理员' : '学生' }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="注册时间">{{ profile.create_time }}</el-descriptions-item>
    </el-descriptions>
    <template #footer>
      <el-button @click="close">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserProfile } from '@/api/auth'

/**
 * 用户个人信息对话框组件
 * 功能：展示当前登录用户的基础信息（严格遵循 user 表字段）
 */

// Props：使用 v-model 控制显示
const props = defineProps({
  modelValue: { type: Boolean, default: false }
})

// Emits
const emit = defineEmits(['update:modelValue'])

// 对话框可见性
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

// 用户信息（仅包含数据库字段）
const profile = ref({ id: '', username: '', role: '', create_time: '' })

// 监听打开事件，拉取用户信息
watch(() => props.modelValue, async (visible) => {
  if (!visible) return
  try {
    const data = await getUserProfile()
    // 仅取允许的字段，防御性处理
    profile.value = {
      // 后端可能返回 userId/createTime（驼峰）；统一映射到前端展示字段
      id: data?.id ?? data?.userId ?? '',
      username: data?.username ?? '',
      role: data?.role ?? '',
      create_time: data?.create_time ?? data?.createTime ?? ''
    }
  } catch (e) {
    console.error('获取用户信息失败', e)
    ElMessage.error('获取用户信息失败')
  }
})

const close = () => {
  dialogVisible.value = false
}
</script>

<style scoped>
.el-descriptions {
  margin-top: 10px;
}
</style>
