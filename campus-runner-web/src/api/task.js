import request from '@/utils/request'

export function getTaskList(params) {
  return request({
    url: '/task/list',
    method: 'get',
    params
  })
}

export function getTaskDetail(id) {
  return request({
    url: `/task/${id}`,
    method: 'get'
  })
}

export function createTask(data) {
  return request({
    url: '/task',
    method: 'post',
    data
  })
}

export function cancelTask(id, reason) {
  return request({
    url: `/task/${id}/cancel`,
    method: 'post',
    params: { reason }
  })
}

export function acceptTask(id) {
  return request({
    url: `/task/${id}/accept`,
    method: 'post'
  })
}

export function pickupTask(id, pickupImage) {
  return request({
    url: `/task/${id}/pickup`,
    method: 'post',
    params: { pickupImage }
  })
}

export function completeTask(id, deliveryImage) {
  return request({
    url: `/task/${id}/complete`,
    method: 'post',
    params: { deliveryImage }
  })
}

export function cancelAccept(id) {
  return request({
    url: `/task/${id}/cancel-accept`,
    method: 'post'
  })
}

export function confirmTask(id) {
  return request({
    url: `/task/${id}/confirm`,
    method: 'post'
  })
}

export function getMyPublishedTasks(params) {
  return request({
    url: '/task/my/published',
    method: 'get',
    params
  })
}

export function getMyAcceptedTasks(params) {
  return request({
    url: '/task/my/accepted',
    method: 'get',
    params
  })
}
