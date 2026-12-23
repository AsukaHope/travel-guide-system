import request from './request'
import { cleanParams } from '@/utils/params'

/** 攻略审核列表（可含全部状态）：status、page、size */
export function getAdminGuides(params) {
  return request.get('/admin/guides', { params: cleanParams(params) })
}

/** 审核攻略：status 取值 'PUBLISHED' | 'REJECTED' */
export function auditGuide(id, status) {
  return request.put(`/admin/guide/${id}/audit`, { status })
}

/** 数据概览：{ userCount, guideCount, pendingCount, publishedCount, commentCount, scenicCount } */
export function getAdminStats() {
  return request.get('/admin/stats')
}

/** 评论管理分页 */
export function getAdminComments(params) {
  return request.get('/admin/comments', { params: cleanParams(params) })
}

/** 隐藏 / 恢复评论：status 取值 0 | 1 */
export function updateCommentStatus(id, status) {
  return request.put(`/admin/comment/${id}/status`, { status })
}
