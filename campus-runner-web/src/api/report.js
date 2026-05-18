import request from '@/utils/request'

export function submitReport(data) {
  return request({
    url: '/report',
    method: 'post',
    data
  })
}
