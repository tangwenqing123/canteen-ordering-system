import request from './request'

export function getNotifications(params) {
  return request.get('/admin/notifications', { params })
}

export function createNotification(data) {
  return request.post('/admin/notifications', data)
}

export function publishNotification(id) {
  return request.put(`/admin/notifications/${id}/publish`)
}

export function deleteNotification(id) {
  return request.delete(`/admin/notifications/${id}`)
}
