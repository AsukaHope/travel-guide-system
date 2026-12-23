import request from './request'
import { cleanParams } from '@/utils/params'

/** 景区分页列表：keyword、categoryId、region、tagId、page、size */
export function getScenicList(params) {
  return request.get('/scenic/list', { params: cleanParams(params) })
}

/** 景区详情（含 tags 数组、categoryName） */
export function getScenicDetail(id) {
  return request.get(`/scenic/${id}`)
}

/** 新增景区（管理员）：body 含 tagIds */
export function createScenic(data) {
  return request.post('/scenic', data)
}

/** 修改景区（管理员）：body 含 tagIds */
export function updateScenic(id, data) {
  return request.put(`/scenic/${id}`, data)
}

/** 删除景区（管理员） */
export function deleteScenic(id) {
  return request.delete(`/scenic/${id}`)
}
