import request from './request'

export function getOrders(params) {
  return request.get('/admin/orders', { params })
}

export function getOrderStatistics() {
  return request.get('/admin/orders/statistics')
}

export function markPickup(id) {
  return request.put(`/admin/orders/${id}/pickup`)
}