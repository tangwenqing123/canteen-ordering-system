import request from './request'

export function getSurveys() {
  return request.get('/admin/surveys')
}

export function createSurvey(data) {
  return request.post('/admin/surveys', data)
}

export function updateSurvey(id, data) {
  return request.put(`/admin/surveys/${id}`, data)
}

export function publishSurvey(id) {
  return request.put(`/admin/surveys/${id}/publish`)
}

export function getSurveyStatistics(id) {
  return request.get(`/admin/surveys/${id}/statistics`)
}

export function getSurveyDetail(id) {
  return request.get(`/surveys/${id}`)
}
