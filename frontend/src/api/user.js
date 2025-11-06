import request from '@/utils/request'

/**
 * 获取用户简易列表（管理员）
 * 返回字段：id、username、role、create_time
 */
export function getUserSimpleList() {
  return request({
    url: '/user/admin/simple-list',
    method: 'get'
  })
}

/**
 * 更新用户角色（管理员）
 * @param {number} id 用户ID
 * @param {string} role 角色（STUDENT/ADMIN）
 */
export function updateUserRole(id, role) {
  return request({
    url: `/user/admin/${id}/role`,
    method: 'put',
    data: { role }
  })
}

/**
 * 删除用户（管理员）
 * @param {number} id 用户ID
 */
export function deleteUser(id) {
  return request({
    url: `/user/admin/${id}`,
    method: 'delete'
  })
}

