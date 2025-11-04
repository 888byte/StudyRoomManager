/**
 * 认证相关工具函数
 */

const TOKEN_KEY = 'study_room_token'
const USER_INFO_KEY = 'study_room_user_info'

/**
 * 获取本地存储的 Token
 */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/**
 * 设置 Token 到本地存储
 */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/**
 * 移除本地存储的 Token
 */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/**
 * 获取本地存储的用户信息
 */
export function getUserInfo() {
  const userInfo = localStorage.getItem(USER_INFO_KEY)
  // 防御性处理：避免解析 'undefined' 或 'null' 字符串
  if (!userInfo || userInfo === 'undefined' || userInfo === 'null') {
    return null
  }
  try {
    return JSON.parse(userInfo)
  } catch (e) {
    // 如果存储异常，清理并返回空
    localStorage.removeItem(USER_INFO_KEY)
    return null
  }
}

/**
 * 设置用户信息到本地存储
 */
export function setUserInfo(userInfo) {
  // 防御性处理：不写入 undefined，写入 null 时保持一致
  if (userInfo === undefined) {
    localStorage.removeItem(USER_INFO_KEY)
    return
  }
  localStorage.setItem(USER_INFO_KEY, JSON.stringify(userInfo))
}

/**
 * 移除本地存储的用户信息
 */
export function removeUserInfo() {
  localStorage.removeItem(USER_INFO_KEY)
}

/**
 * 清除所有认证信息
 */
export function clearAuth() {
  removeToken()
  removeUserInfo()
}

/**
 * 检查用户是否已登录
 */
export function isLoggedIn() {
  return !!getToken()
}

/**
 * 检查用户角色
 */
export function hasRole(role) {
  const userInfo = getUserInfo()
  return userInfo && userInfo.role === role
}

/**
 * 检查是否为管理员
 */
export function isAdmin() {
  return hasRole('ADMIN')
}

/**
 * 检查是否为学生
 */
export function isStudent() {
  return hasRole('STUDENT')
}
