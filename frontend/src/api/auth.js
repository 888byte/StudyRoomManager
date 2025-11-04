import request from '@/utils/request'

/**
 * 认证相关 API 接口
 */

/**
 * 用户登录
 * @param {Object} loginForm 登录表单数据
 * @param {string} loginForm.username 用户名
 * @param {string} loginForm.password 密码
 */
export function login(loginForm) {
  return request({
    url: '/auth/login',
    method: 'post',
    data: loginForm
  })
}

/**
 * 用户注册
 * @param {Object} registerForm 注册表单数据
 * @param {string} registerForm.username 用户名
 * @param {string} registerForm.password 密码
 * @param {string} registerForm.role 角色
 */
export function register(registerForm) {
  return request({
    url: '/auth/register',
    method: 'post',
    data: registerForm
  })
}

/**
 * 获取用户信息
 */
export function getUserProfile() {
  return request({
    url: '/auth/me',
    method: 'get'
  })
}

/**
 * 用户登出
 */
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

/**
 * 刷新 Token
 */
export function refreshToken() {
  return request({
    url: '/auth/refresh',
    method: 'post'
  })
}

/**
 * 修改密码
 * @param {Object} passwordForm 密码表单数据
 * @param {string} passwordForm.oldPassword 旧密码
 * @param {string} passwordForm.newPassword 新密码
 */
export function changePassword(passwordForm) {
  return request({
    url: '/auth/change-password',
    method: 'post',
    data: passwordForm
  })
}
