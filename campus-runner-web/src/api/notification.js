import request from '@/utils/request'

export function getNotifications(params) {
  return request({
    url: '/notification/list',
    method: 'get',
    params
  })
}

export function markAsRead(id) {
  return request({
    url: `/notification/${id}/read`,
    method: 'post'
  })
}

export function markAllAsRead() {
  return request({
    url: '/notification/read-all',
    method: 'post'
  })
}
