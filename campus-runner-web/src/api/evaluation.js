import request from '@/utils/request'

export function submitEvaluation(data) {
  return request({
    url: '/evaluation',
    method: 'post',
    data
  })
}

export function replyEvaluation(data) {
  return request({
    url: '/evaluation/reply',
    method: 'post',
    data
  })
}

export function getOrderEvaluation(orderId) {
  return request({
    url: `/evaluation/order/${orderId}`,
    method: 'get'
  })
}

export function getUserEvaluations(userId, params) {
  return request({
    url: `/evaluation/user/${userId}`,
    method: 'get',
    params
  })
}
