// 常用数据格式化 / 归一化工具（防御空数据与分页结构差异）

export function toArray(data) {
  if (Array.isArray(data)) return data
  if (data && Array.isArray(data.records)) return data.records
  if (data && Array.isArray(data.list)) return data.list
  return []
}

/**
 * 统一分页结构为 { records, total, page, size, pages }
 * 兼容后端直接返回数组或字段缺失的情况
 */
export function normalizePage(data, fallback = {}) {
  if (Array.isArray(data)) {
    const size = Number(fallback.size) || data.length || 10
    return {
      records: data,
      total: data.length,
      page: Number(fallback.page) || 1,
      size,
      pages: data.length ? Math.ceil(data.length / size) : 0
    }
  }

  const records = data && Array.isArray(data.records)
    ? data.records
    : data && Array.isArray(data.list)
      ? data.list
      : []
  const size = Number(data && data.size) || Number(fallback.size) || 10
  const totalRaw = Number(data && data.total)
  const total = Number.isFinite(totalRaw) ? totalRaw : records.length
  const page = Number(data && data.page) || Number(fallback.page) || 1
  let pages = Number(data && data.pages)
  if (!Number.isFinite(pages)) {
    pages = total > 0 ? Math.ceil(total / size) : 0
  }
  return { records, total, page, size, pages }
}

/** 推荐接口返回 { strategy, reason, items }，这里同时兼容直接返回数组 */
export function normalizeRecommend(data) {
  if (Array.isArray(data)) return { strategy: '', reason: '', items: data }
  return {
    strategy: (data && data.strategy) || '',
    reason: (data && data.reason) || '',
    items: data && Array.isArray(data.items) ? data.items : []
  }
}

/** 人均预算展示：¥800-1500 / ¥800 起 / ¥1500 以内 / 预算灵活 */
export function formatBudget(min, max) {
  const hasMin = min !== null && min !== undefined && min !== ''
  const hasMax = max !== null && max !== undefined && max !== ''
  if (hasMin && hasMax) {
    return Number(min) === Number(max) ? `¥${min}` : `¥${min}-${max}`
  }
  if (hasMin) return `¥${min} 起`
  if (hasMax) return `¥${max} 以内`
  return '预算灵活'
}

/** 将 '2026-12-24 10:00:00' / ISO 时间裁剪为 'YYYY-MM-DD HH:mm' 展示 */
export function formatDate(value) {
  if (!value) return ''
  const text = String(value).replace('T', ' ')
  return text.length > 16 ? text.slice(0, 16) : text
}

/** 把可能为 null / 字符串的 id 安全转成数字，否则返回 null */
export function toId(value) {
  if (value === null || value === undefined || value === '') return null
  const num = Number(value)
  return Number.isFinite(num) && num > 0 ? num : null
}

/** 数字或 null（用于表单回填） */
export function numberOrNull(value) {
  if (value === null || value === undefined || value === '') return null
  const num = Number(value)
  return Number.isFinite(num) ? num : null
}
