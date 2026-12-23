// 过滤掉空参数，避免把 '' / null / undefined 传给后端
export function cleanParams(params = {}) {
  const result = {}
  Object.keys(params).forEach((key) => {
    const value = params[key]
    if (value === '' || value === null || value === undefined) return
    if (Array.isArray(value) && value.length === 0) return
    result[key] = value
  })
  return result
}
