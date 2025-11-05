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

