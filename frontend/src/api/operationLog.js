import request from '@/utils/request'

/**
 * 操作日志 API
 * 后端路径：GET `/logs`
 */
export const operationLogApi = {
  /**
   * 获取所有操作日志（管理员）
   * 返回字段严格遵循表 operation_log：id, user_id, action, time, detail
   */
  listLogs() {
    return request({
      url: '/logs',
      method: 'get'
    })
  }
}

export default operationLogApi
