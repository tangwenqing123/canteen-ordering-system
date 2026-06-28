import request from './request'

// ---- 菜品 ----
export function getDishes(params) {
  return request.get('/dishes', { params })
}

export function getAdminDishes(params) {
  return request.get('/admin/dishes', { params })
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

// ---- 分类 ----
export function getCategories() {
  return request.get('/admin/dishes/categories')
}

export function createCategory(data) {
  return request.post('/admin/dishes/categories', data)
}

export function updateCategory(id, data) {
  return request.put(`/admin/dishes/categories/${id}`, data)
}

export function deleteCategory(id) {
  return request.delete(`/admin/dishes/categories/${id}`)
}

// ---- 规格 ----
export function getSpecs(params) {
  return request.get('/admin/dishes/specs', { params })
}

export function createSpec(data) {
  return request.post('/admin/dishes/specs', data)
}

export function updateSpec(id, data) {
  return request.put(`/admin/dishes/specs/${id}`, data)
}

export function deleteSpec(id) {
  return request.delete(`/admin/dishes/specs/${id}`)
}

// ---- 菜谱 ----
export function getMenus(params) {
  return request.get('/menus', { params })
}

export function getWeeklyMenus(params) {
  return request.get('/menus/weekly', { params })
}

export function getAdminMenus(params) {
  return request.get('/admin/menus', { params })
}

export function createMenu(data) {
  return request.post('/admin/menus', data)
}

export function updateMenu(id, data) {
  return request.put(`/admin/menus/${id}`, data)
}