import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

/**
 * 路由配置
 * 包含基于角色的权限控制
 */

// 公共路由（无需登录）
const publicRoutes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { 
      title: '登录',
      requiresAuth: false 
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { 
      title: '注册',
      requiresAuth: false 
    }
  }
]

// 学生端路由
const studentRoutes = [
  {
    path: '/student',
    component: () => import('@/views/layout/StudentLayout.vue'),
    meta: { requiresAuth: true, role: 'STUDENT' },
    children: [
      {
        path: '',
        redirect: '/student/home'
      },
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('@/views/student/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'rooms',
        name: 'StudentRooms',
        component: () => import('@/views/student/RoomList.vue'),
        meta: { title: '房间列表' }
      },
      {
        path: 'bookings',
        name: 'StudentBookings',
        component: () => import('@/views/student/MyBookings.vue'),
        meta: { title: '我的预约' }
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('@/views/common/Profile.vue'),
        meta: { title: '个人资料' }
      }
    ]
  }
]

// 管理员路由
const adminRoutes = [
  {
    path: '/admin',
    component: () => import('@/views/layout/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'rooms',
        name: 'AdminRooms',
        component: () => import('@/views/admin/RoomManagement.vue'),
        meta: { title: '房间管理' }
      },
      {
        path: 'rooms/:id',
        name: 'AdminRoomDetail',
        component: () => import('@/views/admin/RoomDetail.vue'),
        meta: { title: '房间详情' }
      },
      {
        path: 'bookings',
        name: 'AdminBookings',
        component: () => import('@/views/admin/BookingManagement.vue'),
        meta: { title: '预约管理' }
      },
      {
        path: 'statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/Statistics.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'logs',
        name: 'AdminLogs',
        component: () => import('@/views/admin/OperationLogs.vue'),
        meta: { title: '操作日志' }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/common/Profile.vue'),
        meta: { title: '个人资料' }
      }
    ]
  }
]

// 404 路由
const notFoundRoute = {
  path: '/:pathMatch(.*)*',
  name: 'NotFound',
  component: () => import('@/views/error/NotFound.vue'),
  meta: { 
    title: '页面不存在' 
  }
}

// 合并所有路由
const routes = [
  ...publicRoutes,
  ...studentRoutes,
  ...adminRoutes,
  notFoundRoute
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 路由前置守卫 - 权限控制
 */
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 自习室预约系统`
  }
  
  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    // 未登录，跳转到登录页
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      return
    }
    
    // 已登录但用户信息为空，尝试获取用户信息
    if (!userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch (error) {
        console.error('获取用户信息失败:', error)
        ElMessage.error('登录状态异常，请重新登录')
        userStore.logout()
        next('/login')
        return
      }
    }
    
    // 检查角色权限（使用 meta.role 单值）
    if (to.meta.role) {
      const hasPermission = userStore.userInfo?.role === to.meta.role
      if (!hasPermission) {
        ElMessage.error('没有权限访问该页面')
        if (userStore.isAdmin) {
          next('/admin/dashboard')
        } else if (userStore.isStudent) {
          next('/student/home')
        } else {
          next('/login')
        }
        return
      }
    }
  }
  
  // 已登录用户访问登录/注册页，重定向到对应首页
  if (userStore.isLoggedIn && (to.path === '/login' || to.path === '/register')) {
    if (userStore.isAdmin) {
      next('/admin/dashboard')
    } else if (userStore.isStudent) {
      next('/student/home')
    } else {
      next('/')
    }
    return
  }
  
  next()
})

/**
 * 路由后置守卫
 */
router.afterEach((to, from) => {
  // 可以在这里添加页面访问统计等逻辑
  console.log(`路由跳转: ${from.path} -> ${to.path}`)
})

export default router
