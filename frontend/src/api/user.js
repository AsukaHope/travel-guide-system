import request from './request'

/** 修改个人资料：body { nickname?, avatar?, email?, phone? } */
export function updateProfile(data) {
  return request.put('/user/profile', data)
}

/** 修改密码：body { oldPassword, newPassword } */
export function updatePassword(data) {
  return request.put('/user/password', data)
}
