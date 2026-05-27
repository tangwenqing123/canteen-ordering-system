import request from './request'

export function getDishes(params) {
  return request.get('/dishes', { params })
}

export function getCategories() {
  return request.get('/dishes/categories')
}

export function createDish(data) {
  return request.post('/admin/dishes', data)
}

export function updateDish(id, data) {
  return request.put(`/admin/dishes/${id}`, data)
}

export function deleteDish(id) {
  return request.delete(`/admin/dishes/${id}`)
}

export function getMenus(params) {
  return request.get('/menus', { params })
}

export function getWeeklyMenus(params) {
  return request.get('/menus/weekly', { params })
}

export function publishMenu(data) {
  return request.post('/admin/menus', data)
}

export function updateMenu(id, data) {
  return request.put(`/admin/menus/${id}`, data)
}