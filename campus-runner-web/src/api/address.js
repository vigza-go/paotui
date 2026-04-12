import request from '@/utils/request'

export function getAddresses() {
  return request({
    url: '/address',
    method: 'get'
  })
}

export function getAddress(id) {
  return request({
    url: `/address/${id}`,
    method: 'get'
  })
}

export function createAddress(data) {
  return request({
    url: '/address',
    method: 'post',
    data
  })
}

export function updateAddress(data) {
  return request({
    url: '/address',
    method: 'put',
    data
  })
}

export function deleteAddress(id) {
  return request({
    url: `/address/${id}`,
    method: 'delete'
  })
}

export function setDefaultAddress(id) {
  return request({
    url: `/address/${id}/default`,
    method: 'post'
  })
}
