import request from './request'

export function getFeedbacks(params) {
  return request.get('/admin/feedbacks', { params })
}

export function replyFeedback(id, data) {
  return request.put(`/admin/feedbacks/${id}/reply`, data)
}
