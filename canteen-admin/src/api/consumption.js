import request from './request'

export function getConsumptions(params) {
  return request.get('/admin/consumptions', { params })
}
