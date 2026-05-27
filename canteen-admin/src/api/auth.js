import request from './request'

export function login(data) {
  return request.post('/auth/admin/login', data)
}