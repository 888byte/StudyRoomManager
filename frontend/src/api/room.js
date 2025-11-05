import request from '@/utils/request'

/**
 * 自习室相关 API 接口
 */

/**
 * 获取自习室列表
 * @param {Object} params 查询参数
 * @param {number} params.page 页码
 * @param {number} params.size 每页大小
 * @param {string} params.name 自习室名称（模糊查询）
 * @param {string} params.status 状态筛选
 */
export function getRoomList(params) {
  return request({
    url: '/room/admin/list',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取自习室详情
 * @param {number} roomId 自习室ID
 */
export function getRoomById(roomId) {
  return request({
    url: `/room/${roomId}`,
    method: 'get'
  })
}

/**
 * 创建自习室
 * @param {Object} roomData 自习室数据
 * @param {string} roomData.name 自习室名称
 * @param {number} roomData.capacity 座位容量
 * @param {string} roomData.location 位置信息
 * @param {string} roomData.status 状态
 */
export function createRoom(roomData) {
  return request({
    url: '/room',
    method: 'post',
    data: roomData
  })
}

/**
 * 更新自习室信息
 * @param {number} roomId 自习室ID
 * @param {Object} roomData 自习室数据
 */
export function updateRoom(roomId, roomData) {
  return request({
    url: `/room/${roomId}`,
    method: 'put',
    data: roomData
  })
}

/**
 * 删除自习室
 * @param {number} roomId 自习室ID
 */
export function deleteRoom(roomId) {
  return request({
    url: `/room/${roomId}`,
    method: 'delete'
  })
}

/**
 * 获取可用的自习室列表
 * @param {Object} params 查询参数
 * @param {string} params.startTime 开始时间
 * @param {string} params.endTime 结束时间
 */
export function getAvailableRooms(params) {
  return request({
    url: '/room/list',
    method: 'get',
    params
  })
}

/**
 * 更新自习室状态（启用/维护）
 * @param {number} roomId 自习室ID
 * @param {string} status 新状态（可用/维护中/已使用）
 */
export function updateRoomStatus(roomId, status) {
  return request({
    url: `/room/${roomId}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 批量更新自习室状态
 * @param {Array} roomIds 自习室ID数组
 * @param {string} status 新状态
 */
export function batchUpdateRoomStatus(roomIds, status) {
  return request({
    url: '/room/batch-status',
    method: 'put',
    data: {
      roomIds,
      status
    }
  })
}

/**
 * 获取自习室使用统计
 * @param {number} roomId 自习室ID
 * @param {Object} params 查询参数
 * @param {string} params.startDate 开始日期
 * @param {string} params.endDate 结束日期
 */
export function getRoomUsageStats(roomId, params) {
  return request({
    url: `/room/${roomId}/stats`,
    method: 'get',
    params
  })
}

/**
 * 按条件筛选房间（默认返回全部）
 * @param {Object} params { page, size, status, minCapacity, maxCapacity, name }
 */
export function searchRooms(params) {
  return request({
    url: '/room/search',
    method: 'get',
    params
  })
}

/**
 * 统计指定状态的房间数量（管理员）
 * @param {string} status 房间状态（可用/维护中/已使用）
 */
export function countRoomsByStatus(status) {
  return request({
    url: `/room/admin/count/${encodeURIComponent(status)}`,
    method: 'get'
  })
}

/**
 * 根据状态查询自习室列表（管理员）
 * @param {string} status 房间状态（可用/维护中/已使用）
 * @param {number} size 默认最大拉取条数（后端若分页）
 * @returns {Promise<Array>} 房间数组
 */
export function getRoomsByStatus(status, size = 1000) {
  // 优先使用专用端点（返回列表）
  return request({
    url: `/room/admin/status/${encodeURIComponent(status)}`,
    method: 'get'
  }).then(res => res ?? [])
  .catch(() => {
    // 回退：使用列表分页接口
    return request({
      url: '/room/admin/list',
      method: 'get',
      params: { status, page: 1, size }
    }).then(res => res?.records ?? [])
  })
}
