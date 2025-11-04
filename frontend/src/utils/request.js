import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from '@/utils/auth'

// 创建 axios 实例
const request = axios.create({
  baseURL: '/api', // 走 Vite 代理，避免跨域与环境硬编码
  timeout: 10000 // 请求超时时间
})

// 请求拦截器 - 添加 Token
request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一处理响应
request.interceptors.response.use(
  response => {
    const { code, message, data } = response.data
    
    // 请求成功
    if (code === 200) {
      return data
    }
    
    // 业务错误
    ElMessage.error(message || '请求失败')
    const bizError = new Error(message || '请求失败')
    bizError.code = code
    return Promise.reject(bizError)
  },
  error => {
    // 增强错误日志，包含状态码与接口路径
    const reqUrl = error?.config?.url || ''
    const status = error?.response?.status
    const serverMsg = error?.response?.data?.message
    console.error('响应错误:', { status, url: reqUrl, message: serverMsg || error.message })

    // 处理 HTTP 状态码错误
    if (error.response) {
      switch (status) {
        case 401: {
          // 登录/注册接口的401属于业务失败，不应强制登出或重定向
          const isAuthPath = reqUrl?.startsWith('/auth/login') || reqUrl?.startsWith('/auth/register')
          if (isAuthPath) {
            ElMessage.error(serverMsg || '用户名或密码错误')
            break
          }
          ElMessage.error(serverMsg || '登录已过期，请重新登录')
          // 避免依赖 router 与 store，防止循环依赖导致白屏
          clearAuth()
          const redirect = encodeURIComponent(window.location.pathname + window.location.search)
          window.location.assign(`/login?redirect=${redirect}`)
          break
        }
        case 400:
          ElMessage.error(serverMsg || '请求参数错误')
          break
        case 403:
          ElMessage.error(serverMsg || '没有权限访问')
          break
        case 404:
          ElMessage.error(serverMsg || '请求的资源不存在')
          break
        case 500:
          ElMessage.error(serverMsg || '服务器内部错误')
          break
        default:
          ElMessage.error(serverMsg || '网络错误，请稍后重试')
      }
    } else {
      ElMessage.error('网络连接失败')
    }

    return Promise.reject(error)
  }
)

export default request
