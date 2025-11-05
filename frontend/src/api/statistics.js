import request from '@/utils/request'

/**
 * 统计相关 API 接口
 */

/**
 * 获取系统统计信息
 */
export function getSystemStats() {
  return request({
    url: '/statistics/system',
    method: 'get'
  })
}

/**
 * 获取自习室使用统计
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 * @param {number} params.roomId 自习室ID（可选）
 */
export function getRoomUsageStats(params = {}) {
  // 兼容前端传入的 startDate/endDate，与后端要求的 start/end 参数名
  const query = {}
  if (params) {
    if (params.start || params.startDate) query.start = params.start || params.startDate
    if (params.end || params.endDate) query.end = params.end || params.endDate
  }
  return request({
    url: '/statistics/room-usage',
    method: 'get',
    params: query
  })
}

/**
 * 获取预约趋势统计
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 * @param {string} params.period 统计周期（day/week/month）
 */
export function getBookingTrends(params) {
  return request({
    url: '/statistics/booking-trends',
    method: 'get',
    params
  })
}

/**
 * 获取用户活跃度统计
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 */
export function getUserActivityStats(params) {
  return request({
    url: '/statistics/user-activity',
    method: 'get',
    params
  })
}

/**
 * 获取热门时段统计
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 */
export function getPopularTimeSlots(params) {
  return request({
    url: '/statistics/popular-time-slots',
    method: 'get',
    params
  })
}

/**
 * 获取取消率统计
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 */
export function getCancellationStats(params) {
  return request({
    url: '/statistics/cancellation-rate',
    method: 'get',
    params
  })
}

/**
 * 导出统计报告
 * @param {Object} params 查询参数
 * @param {string} params.type 报告类型
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 * @param {string} params.format 导出格式（excel/pdf）
 */
export function exportStatisticsReport(params) {
  return request({
    url: '/statistics/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/**
 * 获取实时统计数据
 */
export function getRealTimeStats() {
  return request({
    url: '/statistics/realtime',
    method: 'get'
  })
}
