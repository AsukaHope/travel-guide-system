import request from './request'

/** 注册并自动登录：body { username, password, nickname?, email? } */
export function register(data) {
  return request.post('/auth/register', data)
}

/** 登录：body { username, password } */
export function login(data) {
  return request.post('/auth/login', data)
}

/** 当前登录用户信息 */
export function getMe() {
  return request.get('/auth/me')
}
