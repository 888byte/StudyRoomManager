import request from '@/utils/request'

// 操作日志API
export const operationLogApi = {
  // 分页获取操作日志
  getLogsByPage(params) {
    return request({
      url: '/admin/operation-logs',
      method: 'get',
      params
    })
  },

  // 根据ID获取操作日志详情
  getLogById(id) {
    return request({
      url: `/admin/operation-logs/${id}`,
      method: 'get'
    })
  },

  // 获取操作日志统计信息
  getLogStatistics() {
    return request({
      url: '/admin/operation-logs/statistics',
      method: 'get'
    })
  },

  // 清理历史日志
  cleanOldLogs(daysToKeep) {
    return request({
      url: '/admin/operation-logs/clean',
      method: 'delete',
      params: { daysToKeep }
    })
  },

  // 导出操作日志
  exportLogs(params) {
    return request({
      url: '/admin/operation-logs/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 获取操作类型列表
  getActionTypes() {
    return request({
      url: '/admin/operation-logs/action-types',
      method: 'get'
    })
  },

  // 根据用户ID获取操作日志
  getLogsByUserId(userId, params) {
    return request({
      url: `/admin/operation-logs/user/${userId}`,
      method: 'get',
      params
    })
  },

  // 根据操作类型获取日志
  getLogsByAction(action, params) {
    return request({
      url: `/admin/operation-logs/action/${action}`,
      method: 'get',
      params
    })
  },

  // 获取今日操作统计
  getTodayStatistics() {
    return request({
      url: '/admin/operation-logs/statistics/today',
      method: 'get'
    })
  },

  // 获取操作趋势数据
  getOperationTrend(days = 7) {
    return request({
      url: '/admin/operation-logs/trend',
      method: 'get',
      params: { days }
    })
  },

  // 批量删除操作日志
  batchDeleteLogs(ids) {
    return request({
      url: '/admin/operation-logs/batch',
      method: 'delete',
      data: { ids }
    })
  }
}

export default operationLogApi
