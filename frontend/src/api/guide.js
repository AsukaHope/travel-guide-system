import request from './request'
import { cleanParams } from '@/utils/params'

/** 攻略多条件检索：keyword、destination、scenicSpotId、categoryId、tagId、budgetLevel、timeType、season、travelType、days、status、sort、page、size */
export function getGuideList(params) {
  return request.get('/guide/list', { params: cleanParams(params) })
}

/** 攻略详情（含 content、routeNodes、tags、author、favorited） */
export function getGuideDetail(id) {
  return request.get(`/guide/${id}`)
}

/** 发布攻略（需登录），创建后状态为 PENDING */
export function createGuide(data) {
  return request.post('/guide', data)
}

/** 编辑攻略（作者本人或管理员） */
export function updateGuide(id, data) {
  return request.put(`/guide/${id}`, data)
}

/** 删除攻略（作者本人或管理员） */
export function deleteGuide(id) {
  return request.delete(`/guide/${id}`)
}

/** 收藏攻略（需登录） */
export function favoriteGuide(id) {
  return request.post(`/guide/${id}/favorite`)
}

/** 取消收藏（需登录） */
export function unfavoriteGuide(id) {
  return request.delete(`/guide/${id}/favorite`)
}

/** 我的收藏（需登录，分页） */
export function getMyFavorites(params) {
  return request.get('/guide/favorites', { params: cleanParams(params) })
}

/** 我发布的攻略（需登录，分页） */
export function getMyGuides(params) {
  return request.get('/guide/my', { params: cleanParams(params) })
}

/** 发表评论（需登录）：body { content, parentId? } */
export function addComment(guideId, data) {
  return request.post(`/guide/${guideId}/comment`, data)
}

/** 评论分页（含用户昵称、头像） */
export function getComments(guideId, params) {
  return request.get(`/guide/${guideId}/comments`, { params: cleanParams(params) })
}

/** 删除评论（评论者本人或管理员） */
export function deleteComment(id) {
  return request.delete(`/comment/${id}`)
}

/** 上报浏览行为（需登录）：body { duration, isFullRead } */
export function reportRead(guideId, data) {
  return request.post(`/guide/${guideId}/read`, data)
}
