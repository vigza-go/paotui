import request from '@/utils/request'

export function getMyFavorites(params) {
  return request({
    url: '/favorite/list',
    method: 'get',
    params
  })
}

export function addFavorite(taskId) {
  return request({
    url: `/favorite/${taskId}`,
    method: 'post'
  })
}

export function removeFavorite(taskId) {
  return request({
    url: `/favorite/${taskId}`,
    method: 'delete'
  })
}

export function checkFavorite(taskId) {
  return request({
    url: `/favorite/${taskId}/check`,
    method: 'get'
  })
}
