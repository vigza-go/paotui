import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function sendSmsCode(phone) {
  return request({
    url: '/auth/sms/code',
    method: 'post',
    params: { phone }
  })
}

export function getCurrentUser() {
  return request({
    url: '/user/current',
    method: 'get'
  })
}

export function updateUser(data) {
  return request({
    url: '/user',
    method: 'put',
    data
  })
}

export function updatePassword(oldPassword, newPassword) {
  return request({
    url: '/user/password',
    method: 'put',
    params: { oldPassword, newPassword }
  })
}

export function getMyAuthInfo() {
  return request({
    url: '/user/auth/info',
    method: 'get'
  })
}

export function applyAuth(data) {
  return request({
    url: '/user/auth/apply',
    method: 'post',
    data
  })
}

export function updatePhone(data) {
  return request({
    url: '/user/phone',
    method: 'put',
    data
  })
}
