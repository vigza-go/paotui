import request from '@/utils/request'

export function getWalletInfo() {
  return request({
    url: '/wallet',
    method: 'get'
  })
}

export function applyWithdraw(data) {
  return request({
    url: '/wallet/withdraw',
    method: 'post',
    data
  })
}

export function getTransactionRecords(params) {
  return request({
    url: '/wallet/transactions',
    method: 'get',
    params
  })
}

export function recharge(amount, payChannel) {
  return request({
    url: '/pay/recharge',
    method: 'post',
    params: { amount, payChannel }
  })
}

export function getPayStatus(orderNo) {
  return request({
    url: `/pay/status/${orderNo}`,
    method: 'get'
  })
}
