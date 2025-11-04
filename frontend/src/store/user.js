import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken, getUserInfo, setUserInfo, clearAuth } from '@/utils/auth'
import { login as loginApi, register as registerApi, getUserProfile } from '@/api/auth'

/**
 * 用户状态管理 Store
 * 管理用户登录状态、用户信息、权限等
 */
export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(getToken())
  const userInfo = ref(getUserInfo())
  const loading = ref(false)

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')
  const isStudent = computed(() => userInfo.value?.role === 'STUDENT')
  const username = computed(() => userInfo.value?.username || '')

  /**
   * 用户登录
   * @param {Object} loginForm 登录表单数据
   */
  const login = async (loginForm) => {
    loading.value = true
    try {
      const response = await loginApi(loginForm)
      
      // 构建用户信息对象
      const userData = {
        id: response.userId,
        username: response.username,
        role: response.role
      }
      
      // 保存 token 和用户信息
      token.value = response.token
      userInfo.value = userData
      
      setToken(response.token)
      setUserInfo(userData)
      
      return response
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 用户注册
   * @param {Object} registerForm 注册表单数据
   */
  const register = async (registerForm) => {
    loading.value = true
    try {
      const response = await registerApi(registerForm)
      return response
    } catch (error) {
      console.error('注册失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取用户信息
   */
  const fetchUserInfo = async () => {
    if (!token.value) return null
    
    try {
      const response = await getUserProfile()
      userInfo.value = response
      setUserInfo(response)
      return response
    } catch (error) {
      console.error('获取用户信息失败:', error)
      // 如果获取用户信息失败，可能是 token 过期，执行登出
      logout()
      throw error
    }
  }

  /**
   * 用户登出
   */
  const logout = () => {
    token.value = null
    userInfo.value = null
    clearAuth()
  }

  /**
   * 更新用户信息
   * @param {Object} newUserInfo 新的用户信息
   */
  const updateUserInfo = (newUserInfo) => {
    userInfo.value = { ...userInfo.value, ...newUserInfo }
    setUserInfo(userInfo.value)
  }

  /**
   * 检查用户权限
   * @param {string} role 角色名称
   */
  const hasRole = (role) => {
    return userInfo.value?.role === role
  }

  return {
    // 状态
    token,
    userInfo,
    loading,
    
    // 计算属性
    isLoggedIn,
    isAdmin,
    isStudent,
    username,
    
    // 方法
    login,
    register,
    logout,
    fetchUserInfo,
    updateUserInfo,
    hasRole
  }
})