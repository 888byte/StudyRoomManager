<template>
  <!-- 管理员端布局组件 - 包含导航栏、侧边栏和主内容区域 -->
  <el-container class="admin-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <h3>自习室管理系统</h3>
        <el-tag type="danger" size="small" class="admin-tag">管理员</el-tag>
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
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataBoard /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/rooms">
            <el-icon><OfficeBuilding /></el-icon>
            <span>房间管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/bookings">
            <el-icon><Calendar /></el-icon>
            <span>预约管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/statistics">
            <el-icon><TrendCharts /></el-icon>
            <span>统计分析</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/users">
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/logs">
            <el-icon><Document /></el-icon>
            <span>操作日志</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 主内容区域 -->
      <el-main class="main-content">
        <router-view />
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
  DataBoard,
  OfficeBuilding, 
  Calendar,
  TrendCharts,
  UserFilled,
  Document
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

/**
 * 管理员端布局组件
 * 功能：提供管理员端的整体布局结构，包含管理功能导航
 */

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 当前激活的菜单项
const activeMenu = computed(() => route.path)

/**
 * 处理菜单选择
 * 直接按 index 进行路由跳转，确保菜单点击生效
 */
const handleMenuSelect = (index) => {
  router.push(index)
}

/**
 * 处理用户下拉菜单命令
 */
const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      // 显示个人信息（这里可以打开一个对话框）
      ElMessage.info('个人信息功能待开发')
      break
      
    case 'changePassword':
      // 修改密码（这里可以打开一个对话框）
      ElMessage.info('修改密码功能待开发')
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
.admin-layout {
  height: 100vh;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h3 {
  margin: 0;
  color: white;
  font-weight: 600;
}

.admin-tag {
  font-size: 12px;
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
  color: white;
}

.user-info:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.user-info .el-icon {
  margin-right: 4px;
}

.sidebar {
  background-color: #fff;
  border-right: 1px solid #e4e7ed;
  box-shadow: 2px 0 6px rgba(0, 0, 0, 0.1);
}

.sidebar-menu {
  border-right: none;
  height: 100%;
}

.sidebar-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  margin: 4px 8px;
  border-radius: 6px;
  transition: all 0.3s;
}

.sidebar-menu .el-menu-item:hover {
  background-color: #f0f9ff;
  color: #409eff;
}

.sidebar-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #409eff 0%, #36cfc9 100%);
  color: white;
}

.sidebar-menu .el-menu-item.is-active .el-icon {
  color: white;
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
  
  .admin-tag {
    display: none;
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
