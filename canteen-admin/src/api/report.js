import request from './request'

export function getDailyReport(date) {
  return request.get('/admin/reports/daily', { params: { date } })
}

export function getWeeklyReport(weekStart) {
  return request.get('/admin/reports/weekly', { params: { weekStart } })
}

export function getCustomReport(startDate, endDate) {
  return request.get('/admin/reports/custom', { params: { startDate, endDate } })
}

export function exportReport(startDate, endDate) {
  return request.get('/admin/reports/export', {
    params: { startDate, endDate },
    responseType: 'blob'
  })
}
