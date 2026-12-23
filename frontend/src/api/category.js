import request from './request'
import { cleanParams } from '@/utils/params'

/** 分类列表：type 可空（返回全部，按 type、sort 排序） */
export function getCategoryList(type) {
  return request.get('/category/list', { params: cleanParams({ type }) })
}

/** 新增分类（管理员）：{ name, type, sort, status } */
export function createCategory(data) {
  return request.post('/category', data)
}

/** 修改分类（管理员） */
export function updateCategory(id, data) {
  return request.put(`/category/${id}`, data)
}

/** 删除分类（管理员） */
export function deleteCategory(id) {
  return request.delete(`/category/${id}`)
}
