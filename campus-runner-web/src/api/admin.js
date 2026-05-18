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
    // blob 类型直接返回 ArrayBuffer，不经过 JSON 解析
    if (response.config.responseType === 'blob') {
      return response.data
    }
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
          message = error.response.data?.message || '请求参数错误'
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

export function adminLogin(username, password) {
  return adminRequest({
    url: `/statistics/login`,
    method: 'post',
    data: { username, password }
  })
}

export function getOverview() {
  return adminRequest({
    url: `/statistics/overview`,
    method: 'get'
  })
}

export function getTrend(days = 7) {
  return adminRequest({
    url: `/statistics/trend`,
    method: 'get',
    params: { days }
  })
}

export function getUserList(params) {
  return adminRequest({
    url: `/user/list`,
    method: 'get',
    params
  })
}

export function banUser(id) {
  return adminRequest({
    url: `/user/${id}/ban`,
    method: 'post'
  })
}

export function unbanUser(id) {
  return adminRequest({
    url: `/user/${id}/unban`,
    method: 'post'
  })
}

export function getUserDetail(id) {
  return adminRequest({
    url: `/user/${id}`,
    method: 'get'
  })
}

export function getOrderList(params) {
  return adminRequest({
    url: `/order/list`,
    method: 'get',
    params
  })
}

export function getOrderDetail(id) {
  return adminRequest({
    url: `/order/${id}`,
    method: 'get'
  })
}

export function getCategories() {
  return adminRequest({
    url: `/order/categories`,
    method: 'get'
  })
}

export function getWithdrawList(params) {
  return adminRequest({
    url: `/withdraw/list`,
    method: 'get',
    params
  })
}

export function approveWithdraw(id) {
  return adminRequest({
    url: `/withdraw/${id}/approve`,
    method: 'post'
  })
}

export function rejectWithdraw(id, reason) {
  return adminRequest({
    url: `/withdraw/${id}/reject`,
    method: 'post',
    data: { reason }
  })
}

export function transferWithdraw(id, transferNo) {
  return adminRequest({
    url: `/withdraw/${id}/transfer`,
    method: 'post',
    data: { transferNo }
  })
}

export function getReportList(params) {
  return adminRequest({
    url: `/report/list`,
    method: 'get',
    params
  })
}

export function handleReport(id, result) {
  return adminRequest({
    url: `/report/${id}/handle`,
    method: 'post',
    data: { result }
  })
}

export function rejectReport(id, result) {
  return adminRequest({
    url: `/report/${id}/reject`,
    method: 'post',
    data: { result }
  })
}

export function getAuthList(params) {
  return adminRequest({
    url: `/auth/list`,
    method: 'get',
    params
  })
}

export function getPendingAuthCount() {
  return adminRequest({
    url: `/auth/pending-count`,
    method: 'get'
  })
}

export function getAuthDetail(id) {
  return adminRequest({
    url: `/auth/${id}`,
    method: 'get'
  })
}

export function auditAuth(id, pass, rejectReason) {
  return adminRequest({
    url: `/auth/audit/${id}`,
    method: 'post',
    params: { pass, rejectReason }
  })
}

// 公告管理
export function getNoticeList(params) {
  return adminRequest({
    url: `/notice/list`,
    method: 'get',
    params
  })
}

export function getNoticeDetail(id) {
  return adminRequest({
    url: `/notice/${id}`,
    method: 'get'
  })
}

export function createNotice(data) {
  return adminRequest({
    url: `/notice/create`,
    method: 'post',
    data
  })
}

export function updateNotice(data) {
  return adminRequest({
    url: `/notice/update`,
    method: 'post',
    data
  })
}

export function deleteNotice(id) {
  return adminRequest({
    url: `/notice/delete/${id}`,
    method: 'post'
  })
}

export function toggleNoticeStatus(id) {
  return adminRequest({
    url: `/notice/${id}/toggle-status`,
    method: 'post'
  })
}

export function toggleNoticeTop(id) {
  return adminRequest({
    url: `/notice/${id}/toggle-top`,
    method: 'post'
  })
}

// 数据导出
export function exportOrders(params) {
  return adminRequest({
    url: `/export/orders`,
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function exportUsers() {
  return adminRequest({
    url: `/export/users`,
    method: 'get',
    responseType: 'blob'
  })
}
