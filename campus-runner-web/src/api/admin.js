import request from '@/utils/request'

const ADMIN_BASE = '/admin'

export function adminLogin(username, password) {
  return request({
    url: `${ADMIN_BASE}/statistics/login`,
    method: 'post',
    params: { username, password }
  })
}

export function getOverview() {
  return request({
    url: `${ADMIN_BASE}/statistics/overview`,
    method: 'get'
  })
}

export function getUserList(params) {
  return request({
    url: `${ADMIN_BASE}/user/list`,
    method: 'get',
    params
  })
}

export function banUser(id) {
  return request({
    url: `${ADMIN_BASE}/user/${id}/ban`,
    method: 'post'
  })
}

export function unbanUser(id) {
  return request({
    url: `${ADMIN_BASE}/user/${id}/unban`,
    method: 'post'
  })
}

export function getOrderList(params) {
  return request({
    url: `${ADMIN_BASE}/order/list`,
    method: 'get',
    params
  })
}

export function getWithdrawList(params) {
  return request({
    url: `${ADMIN_BASE}/withdraw/list`,
    method: 'get',
    params
  })
}

export function approveWithdraw(id) {
  return request({
    url: `${ADMIN_BASE}/withdraw/${id}/approve`,
    method: 'post'
  })
}

export function rejectWithdraw(id, reason) {
  return request({
    url: `${ADMIN_BASE}/withdraw/${id}/reject`,
    method: 'post',
    params: { reason }
  })
}

export function getReportList(params) {
  return request({
    url: `${ADMIN_BASE}/report/list`,
    method: 'get',
    params
  })
}

export function handleReport(id, result) {
  return request({
    url: `${ADMIN_BASE}/report/${id}/handle`,
    method: 'post',
    params: { result }
  })
}
