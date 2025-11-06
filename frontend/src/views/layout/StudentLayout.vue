<template>
  <!-- 学生端布局组件 - 包含导航栏、侧边栏和主内容区域 -->
  <el-container class="student-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <h3>自习室预约系统</h3>
      </div>
      
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-icon><User /></el-icon>
            {{ userStore.username }}
            <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item command="changePassword">修改密码</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-container>
      <!-- 侧边导航栏 -->
      <el-aside width="200px" class="sidebar">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          router
          @select="handleMenuSelect"
        >
          <el-menu-item index="/student/home">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <el-menu-item index="/student/rooms">
            <el-icon><OfficeBuilding /></el-icon>
            <span>自习室列表</span>
          </el-menu-item>
          
          <el-menu-item index="/student/bookings">
            <el-icon><Calendar /></el-icon>
            <span>我的预约</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 主内容区域 -->
      <el-main class="main-content">
        <router-view />
        <!-- 全局对话框组件挂载在主内容区域末尾 -->
        <UserProfileDialog v-model="showProfileDialog" />
        <ChangePasswordDialog v-model="showPasswordDialog" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  User, 
  ArrowDown, 
  House, 
  OfficeBuilding, 
  Calendar 
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import UserProfileDialog from '@/components/UserProfileDialog.vue'
import ChangePasswordDialog from '@/components/ChangePasswordDialog.vue'

/**
 * 学生端布局组件
 * 功能：提供学生端的整体布局结构，包含导航和用户操作
 */

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 当前激活的菜单项
const activeMenu = computed(() => route.path)

// 对话框可见性
const showProfileDialog = ref(false)
const showPasswordDialog = ref(false)

/**
 * 处理菜单选择
 */
const handleMenuSelect = (index) => {
  console.log('选择菜单:', index)
}

/**
 * 处理用户下拉菜单命令
 */
const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      showProfileDialog.value = true
      break
      
    case 'changePassword':
      showPasswordDialog.value = true
      break
      
    case 'logout':
      await handleLogout()
      break
  }
}

/**
 * 处理退出登录
 */
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 执行登出
    userStore.logout()
    ElMessage.success('已退出登录')
    
    // 跳转到登录页
    router.push('/login')
    
  } catch (error) {
    // 用户取消操作
    console.log('用户取消退出登录')
  }
}

/**
 * 组件挂载时的初始化
 */
onMounted(() => {
  // 确保用户信息已加载
  if (!userStore.userInfo) {
    userStore.fetchUserInfo().catch(() => {
      // 获取用户信息失败，可能需要重新登录
      router.push('/login')
    })
  }
})
</script>

<style scoped>
.student-layout {
  height: 100vh;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left h3 {
  margin: 0;
  color: #303133;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
  color: #606266;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.user-info .el-icon {
  margin-right: 4px;
}

.sidebar {
  background-color: #fff;
  border-right: 1px solid #e4e7ed;
}

.sidebar-menu {
  border-right: none;
  height: 100%;
}

.sidebar-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
}

.sidebar-menu .el-menu-item.is-active {
  background-color: #ecf5ff;
  color: #409eff;
}

.main-content {
  background-color: #f5f5f5;
  padding: 20px;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 0 10px;
  }
  
  .header-left h3 {
    font-size: 16px;
  }
  
  .sidebar {
    width: 60px !important;
  }
  
  .sidebar-menu .el-menu-item span {
    display: none;
  }
  
  .main-content {
    padding: 10px;
  }
}
</style>
