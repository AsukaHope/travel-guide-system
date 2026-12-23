// 枚举统一映射：字段取值以 docs/接口契约.md 为准
// 导出 label 映射函数 + 下拉选项数组，供筛选、表单、状态展示复用

export const budgetLevelMap = {
  ECONOMY: '经济型',
  COMFORT: '舒适型',
  LUXURY: '高端型'
}

export const timeTypeMap = {
  ONE_DAY: '一日游',
  WEEKEND: '周末游',
  LONG_HOLIDAY: '长假游'
}

export const travelTypeMap = {
  SOLO: '独自',
  COUPLE: '情侣',
  FAMILY: '亲子',
  FRIENDS: '朋友'
}

export const seasonMap = {
  SPRING: '春',
  SUMMER: '夏',
  AUTUMN: '秋',
  WINTER: '冬',
  ALL: '四季皆宜'
}

export const guideStatusMap = {
  PENDING: '待审核',
  PUBLISHED: '已发布',
  REJECTED: '已驳回'
}

export const categoryTypeMap = {
  REGION: '地域',
  SCENIC_TYPE: '景区类型',
  AUDIENCE: '适合人群',
  SEASON: '游玩季节'
}

export const roleMap = {
  USER: '普通用户',
  ADMIN: '管理员'
}

function mapToOptions(map) {
  return Object.keys(map).map((value) => ({ label: map[value], value }))
}

export const budgetLevelOptions = mapToOptions(budgetLevelMap)
export const timeTypeOptions = mapToOptions(timeTypeMap)
export const travelTypeOptions = mapToOptions(travelTypeMap)
export const seasonOptions = mapToOptions(seasonMap)
export const guideStatusOptions = mapToOptions(guideStatusMap)
export const categoryTypeOptions = mapToOptions(categoryTypeMap)

/** 通用枚举取文案：找不到时返回 fallback */
export function enumLabel(map, value, fallback = '—') {
  if (value === null || value === undefined || value === '') return fallback
  return map[value] || fallback
}

export const budgetLevelLabel = (value, fallback) => enumLabel(budgetLevelMap, value, fallback)
export const timeTypeLabel = (value, fallback) => enumLabel(timeTypeMap, value, fallback)
export const travelTypeLabel = (value, fallback) => enumLabel(travelTypeMap, value, fallback)
export const seasonLabel = (value, fallback) => enumLabel(seasonMap, value, fallback)
export const guideStatusLabel = (value, fallback) => enumLabel(guideStatusMap, value, fallback)
export const categoryTypeLabel = (value, fallback) => enumLabel(categoryTypeMap, value, fallback)
export const roleLabel = (value, fallback) => enumLabel(roleMap, value, fallback)

/** 攻略状态对应的 el-tag type */
export function guideStatusType(status) {
  const typeMap = { PENDING: 'warning', PUBLISHED: 'success', REJECTED: 'danger' }
  return typeMap[status] || 'info'
}

export const seasonEmojiMap = {
  SPRING: '🌸',
  SUMMER: '🌿',
  AUTUMN: '🍁',
  WINTER: '❄️',
  ALL: '🌈'
}

export function seasonIcon(value) {
  return seasonEmojiMap[value] || '🗓️'
}
