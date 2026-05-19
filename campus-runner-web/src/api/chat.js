import request from '@/utils/request'

export function getOrCreateSession(orderId) {
  return request({
    url: `/chat/session/${orderId}`,
    method: 'get'
  })
}

export function sendMessage(data) {
  return request({
    url: '/chat/send',
    method: 'post',
    data
  })
}

export function getMessageHistory(sessionId, pageNum = 1, pageSize = 20) {
  return request({
    url: `/chat/history/${sessionId}`,
    method: 'get',
    params: { pageNum, pageSize }
  })
}

export function markAsRead(sessionId) {
  return request({
    url: `/chat/read/${sessionId}`,
    method: 'post'
  })
}

export function getUnreadCount() {
  return request({
    url: '/chat/unread',
    method: 'get'
  })
}
