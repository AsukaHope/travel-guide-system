import request from './request'

/** 全部标签：[{ id, name, sort }] */
export function getTagList() {
  return request.get('/tag/list')
}

/** 新增标签（管理员）：{ name, sort } */
export function createTag(data) {
  return request.post('/tag', data)
}

/** 修改标签（管理员） */
export function updateTag(id, data) {
  return request.put(`/tag/${id}`, data)
}

/** 删除标签（管理员） */
export function deleteTag(id) {
  return request.delete(`/tag/${id}`)
}
