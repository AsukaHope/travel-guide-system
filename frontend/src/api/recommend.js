import request from './request'

/** 个性化推荐（可选登录，未登录/冷启动回退热门）：返回 { strategy, reason, items } */
export function getRecommendGuides(limit = 6) {
  return request.get('/recommend/guides', { params: { limit } })
}

/** 热门攻略：返回 { strategy, reason, items } */
export function getHotGuides(limit = 6) {
  return request.get('/recommend/hot', { params: { limit } })
}
