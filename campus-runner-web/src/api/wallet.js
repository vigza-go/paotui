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
