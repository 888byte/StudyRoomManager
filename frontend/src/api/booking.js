import request from '@/utils/request'

/**
 * 预约相关 API 接口
 */

/**
 * 获取预约列表（管理员用）
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页大小
 * @param {string} params.status 状态筛选
 * @param {number} params.roomId 自习室ID筛选
 * @param {number} params.userId 用户ID筛选
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 */
export function getBookingList(params) {
  return request({
    url: '/booking/list',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取预约详情
 * @param {number} bookingId 预约ID
 */
export function getBookingById(bookingId) {
  return request({
    url: `/booking/${bookingId}`,
    method: 'get'
  })
}

/**
 * 创建预约
 * @param {Object} bookingData 预约数据
 * @param {number} bookingData.roomId 自习室ID
 * @param {string} bookingData.startTime 开始时间
 * @param {string} bookingData.endTime 结束时间
 */
export function createBooking(bookingData) {
  return request({
    url: '/booking',
    method: 'post',
    data: bookingData
  })
}

/**
 * 取消预约
 * @param {number} bookingId 预约ID
 */
export function cancelBooking(bookingId) {
  return request({
    url: `/booking/${bookingId}`,
    method: 'delete'
  })
}

/**
 * 获取用户预约记录
 * @param {number} userId 用户ID
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页大小
 * @param {string} params.status 状态筛选
 */
export function getUserBookings(userId, params = {}) {
  return request({
    url: `/booking/user/${userId}`,
    method: 'get',
    params
  })
}

/**
 * 获取当前用户的预约记录
 * @param {Object} params 查询参数
 */
export function getMyBookings(params = {}) {
  return request({
    url: '/booking/my',
    method: 'get',
    params
  })
}

/**
 * 检查时间段是否可预约
 * @param {Object} params 查询参数
 * @param {number} params.roomId 自习室ID
 * @param {string} params.startTime 开始时间
 * @param {string} params.endTime 结束时间
 */
export function checkAvailability(params) {
  return request({
    url: '/booking/check-availability',
    method: 'get',
    params
  })
}

/**
 * 获取预约统计信息
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 * @param {number} params.roomId 自习室ID（可选）
 * @param {number} params.userId 用户ID（可选）
 */
export function getBookingStats(params) {
  return request({
    url: '/booking/stats',
    method: 'get',
    params
  })
}

/**
 * 批量取消预约
 * @param {Array} bookingIds 预约ID数组
 */
export function batchCancelBookings(bookingIds) {
  return request({
    url: '/booking/batch-cancel',
    method: 'post',
    data: { bookingIds }
  })
}

/**
 * 获取今日预约列表
 */
export function getTodayBookings() {
  return request({
    url: '/booking/today',
    method: 'get'
  })
}

/**
 * 获取即将到期的预约
 * @param {number} minutes 提前多少分钟
 */
export function getUpcomingBookings(minutes = 30) {
  return request({
    url: '/booking/upcoming',
    method: 'get',
    params: { minutes }
  })
}
