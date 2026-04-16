import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const adminRequest = axios.create({
  baseURL: '/admin',
  timeout: 15000
})

adminRequest.interceptors.request.use(
  config => {
    const token = localStorage.getItem('adminToken')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

adminRequest.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    let message = '网络错误，请稍后重试'
    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = '请求参数错误'
          break
        case 401:
          message = '未授权，请重新登录'
          localStorage.removeItem('adminToken')
          router.push('/admin/login')
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = '请求地址不存在'
          break
        case 500:
          message = '服务器内部错误'
          break
        default:
          message = error.response.data?.message || '请求失败'
      }
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default adminRequest

const ADMIN_BASE = '/admin'

export function adminLogin(username, password) {
  return adminRequest({
    url: `${ADMIN_BASE}/statistics/login`,
    method: 'post',
    params: { username, password }
  })
}

export function getOverview() {
  return adminRequest({
    url: `${ADMIN_BASE}/statistics/overview`,
    method: 'get'
  })
}

export function getUserList(params) {
  return adminRequest({
    url: `${ADMIN_BASE}/user/list`,
    method: 'get',
    params
  })
}

export function banUser(id) {
  return adminRequest({
    url: `${ADMIN_BASE}/user/${id}/ban`,
    method: 'post'
  })
}

export function unbanUser(id) {
  return adminRequest({
    url: `${ADMIN_BASE}/user/${id}/unban`,
    method: 'post'
  })
}

export function getOrderList(params) {
  return adminRequest({
    url: `${ADMIN_BASE}/order/list`,
    method: 'get',
    params
  })
}

export function getWithdrawList(params) {
  return adminRequest({
    url: `${ADMIN_BASE}/withdraw/list`,
    method: 'get',
    params
  })
}

export function approveWithdraw(id) {
  return adminRequest({
    url: `${ADMIN_BASE}/withdraw/${id}/approve`,
    method: 'post'
  })
}

export function rejectWithdraw(id, reason) {
  return adminRequest({
    url: `${ADMIN_BASE}/withdraw/${id}/reject`,
    method: 'post',
    params: { reason }
  })
}

export function getReportList(params) {
  return adminRequest({
    url: `${ADMIN_BASE}/report/list`,
    method: 'get',
    params
  })
}

export function handleReport(id, result) {
  return adminRequest({
    url: `${ADMIN_BASE}/report/${id}/handle`,
    method: 'post',
    params: { result }
  })
}
