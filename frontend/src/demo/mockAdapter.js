/**
 * GitHub Pages 静态演示用的「模拟后端」。
 *
 * 仅在构建时设置 VITE_DEMO=true 时启用（见 src/api/request.js）。
 * 数据来自 ./seed.json（由真实后端导出的示例数据），运行期间的修改（注册、收藏、
 * 评论、发布攻略、审核等）保存在浏览器 localStorage 的 tg_demo_db_v1 中。
 * 这里不连数据库、不连网络，仅用于在 GitHub Pages 上展示完整交互流程。
 */
import seed from './seed.json'

const DB_KEY = 'tg_demo_db_v1'

let memoryDb = null

function clone(o) {
  return JSON.parse(JSON.stringify(o))
}

function loadDb() {
  if (typeof localStorage === 'undefined') {
    if (!memoryDb) {
      memoryDb = clone(seed)
      memoryDb.sessions = memoryDb.sessions || {}
    }
    return memoryDb
  }
  try {
    const raw = localStorage.getItem(DB_KEY)
    if (raw) {
      const db = JSON.parse(raw)
      if (db && Array.isArray(db.guides) && Array.isArray(db.users)) return db
    }
  } catch (e) {
    /* localStorage 不可用时退回内存数据 */
  }
  const db = clone(seed)
  db.sessions = {}
  if (!db.nextIds) db.nextIds = {}
  if (!db.nextIds.routeNode) {
    const maxNodeId = Math.max(0, ...db.guides.flatMap((g) => (g.routeNodes || []).map((n) => n.id || 0)))
    db.nextIds.routeNode = maxNodeId + 1
  }
  saveDb(db)
  return db
}

function saveDb(db) {
  if (typeof localStorage === 'undefined') {
    memoryDb = db
    return
  }
  try {
    localStorage.setItem(DB_KEY, JSON.stringify(db))
  } catch (e) {
    /* 忽略存储失败（如隐私模式） */
  }
}

class HttpError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

function pad2(n) {
  return String(n).padStart(2, '0')
}

function nowStr() {
  const d = new Date()
  return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())} ${pad2(d.getHours())}:${pad2(d.getMinutes())}:${pad2(d.getSeconds())}`
}

function getHeader(config, name) {
  const h = config.headers || {}
  if (typeof h.get === 'function') {
    try {
      return h.get(name)
    } catch (e) {
      /* ignore */
    }
  }
  const lower = name.toLowerCase()
  const key = Object.keys(h).find((k) => k.toLowerCase() === lower)
  return key ? h[key] : undefined
}

function num(v, def) {
  if (v === undefined || v === null || v === '') return def
  const x = Number(v)
  return Number.isFinite(x) ? x : def
}

function str(v) {
  return v === undefined || v === null ? '' : String(v)
}

function paginate(list, params) {
  const page = Math.max(1, num(params.page, 1))
  const size = Math.min(100, Math.max(1, num(params.size, 10)))
  const total = list.length
  const pages = Math.ceil(total / size)
  return {
    records: list.slice((page - 1) * size, page * size),
    total,
    page,
    size,
    pages,
  }
}

function toUserVo(u) {
  if (!u) return null
  return {
    id: u.id,
    username: u.username,
    nickname: u.nickname,
    avatar: u.avatar ?? null,
    email: u.email ?? null,
    phone: u.phone ?? null,
    role: u.role,
  }
}

function findUser(db, uid) {
  return db.users.find((u) => u.id === uid) || null
}

function isAdminUid(db, uid) {
  const u = uid ? findUser(db, uid) : null
  return Boolean(u && u.role === 'ADMIN')
}

function authUser(db, uid) {
  const u = uid ? findUser(db, uid) : null
  if (!u) throw new HttpError(401, '请先登录')
  if (u.status === 0) throw new HttpError(401, '账号已被禁用')
  return u
}

function adminUser(db, uid) {
  const u = authUser(db, uid)
  if (u.role !== 'ADMIN') throw new HttpError(403, '无权限访问')
  return u
}

function getUid(db, config) {
  const raw = getHeader(config, 'Authorization')
  if (!raw) return null
  const token = String(raw).replace(/^Bearer\s+/i, '')
  const uid = db.sessions && db.sessions[token]
  return uid || null
}

function newToken(db, uid) {
  const token = 'demo.' + uid + '.' + Date.now().toString(36) + Math.random().toString(36).slice(2, 8)
  db.sessions[token] = uid
  return token
}

function displayName(u) {
  return u ? u.nickname || u.username : null
}

function tagObjects(db, refs) {
  return (refs || [])
    .map((r) => {
      const id = typeof r === 'object' ? r.id : r
      const t = db.tags.find((x) => x.id === id)
      if (t) return { id: t.id, name: t.name }
      return typeof r === 'object' ? { id: r.id, name: r.name } : null
    })
    .filter(Boolean)
}

function guideVo(db, g) {
  const author = findUser(db, g.userId)
  const scenic = g.scenicSpotId ? db.scenics.find((s) => s.id === g.scenicSpotId) : null
  return {
    id: g.id,
    title: g.title,
    coverImage: g.coverImage ?? null,
    destination: g.destination ?? null,
    scenicSpotId: g.scenicSpotId ?? null,
    scenicSpotName: scenic ? scenic.name : g.scenicSpotName ?? null,
    days: g.days ?? null,
    season: g.season ?? null,
    budgetLevel: g.budgetLevel ?? null,
    budgetMin: g.budgetMin ?? null,
    budgetMax: g.budgetMax ?? null,
    travelType: g.travelType ?? null,
    timeType: g.timeType ?? null,
    summary: g.summary ?? null,
    views: g.views ?? 0,
    favoriteCount: g.favoriteCount ?? 0,
    commentCount: g.commentCount ?? 0,
    status: g.status,
    createdAt: g.createdAt,
    authorId: g.userId,
    authorNickname: displayName(author) ?? g.authorNickname ?? null,
    tags: tagObjects(db, g.tags),
  }
}

function guideDetailVo(db, g, uid) {
  const author = findUser(db, g.userId)
  const base = guideVo(db, g)
  return {
    ...clone(g),
    ...base,
    content: g.content ?? '',
    routeNodes: clone(g.routeNodes || []),
    author: author
      ? { id: author.id, nickname: displayName(author), avatar: author.avatar ?? null }
      : g.author ?? null,
    favorited: uid ? db.favorites.some((f) => f.userId === uid && f.guideId === g.id) : false,
  }
}

function commentVo(db, c) {
  const u = findUser(db, c.userId)
  return {
    id: c.id,
    guideId: c.guideId,
    userId: c.userId,
    parentId: c.parentId ?? null,
    content: c.content,
    createdAt: c.createdAt,
    nickname: u ? displayName(u) : c.nickname ?? null,
    avatar: u ? u.avatar ?? null : c.avatar ?? null,
  }
}

function visibleCommentCount(db, guideId) {
  return db.comments.filter((c) => c.guideId === guideId && c.status === 1).length
}

function refreshGuideCommentCount(db, guide) {
  if (guide) guide.commentCount = visibleCommentCount(db, guide.id)
}

function hotScore(g) {
  return (g.views || 0) + (g.favoriteCount || 0) * 3 + (g.commentCount || 0) * 2
}

function hotGuides(db, limit) {
  return db.guides
    .filter((g) => g.status === 'PUBLISHED')
    .slice()
    .sort((a, b) => hotScore(b) - hotScore(a) || (b.id - a.id))
    .slice(0, limit)
}

function hotResult(db, limit, reason) {
  return {
    strategy: 'HOT',
    reason,
    items: hotGuides(db, limit).map((g) => guideVo(db, g)),
  }
}

function normalizeLimit(v) {
  const x = num(v, 6)
  if (x < 1) return 6
  return Math.min(x, 20)
}

function recommendResult(db, uid, limit) {
  const n = normalizeLimit(limit)
  if (!uid) return hotResult(db, n, '热门攻略推荐')

  const all = db.guides.filter((g) => g.status === 'PUBLISHED')
  if (!all.length) return { strategy: 'HOT', reason: '暂无已发布攻略', items: [] }

  // 1) 隐式反馈 -> 每篇攻略权重（同一攻略取最大权重）
  const weights = {}
  for (const f of db.favorites.filter((x) => x.userId === uid)) {
    weights[f.guideId] = Math.max(weights[f.guideId] || 0, 3)
  }
  for (const r of db.reads.filter((x) => x.userId === uid)) {
    weights[r.guideId] = Math.max(weights[r.guideId] || 0, r.isFullRead === 1 ? 2 : 1)
  }
  for (const c of db.comments.filter((x) => x.userId === uid && x.status === 1)) {
    weights[c.guideId] = Math.max(weights[c.guideId] || 0, 2)
  }
  if (!Object.keys(weights).length) return hotResult(db, n, '冷启动：为你推荐热门攻略')

  // 2) 攻略标签向量
  const guideTags = {}
  for (const g of all) guideTags[g.id] = (g.tags || []).map((t) => t.id)

  // 3) 用户标签偏好向量
  const pref = {}
  for (const gid of Object.keys(weights)) {
    for (const tid of guideTags[gid] || []) {
      pref[tid] = (pref[tid] || 0) + weights[gid]
    }
  }
  if (!Object.keys(pref).length) return hotResult(db, n, '冷启动：为你推荐热门攻略')

  const prefNorm = Math.sqrt(Object.values(pref).reduce((s, v) => s + v * v, 0))
  const maxHot = Math.max(1, ...all.map(hotScore))

  // 4) 评分：0.7 * 余弦相似度 + 0.3 * 热度归一化
  const scored = []
  let anySimilarity = false
  for (const g of all) {
    if (weights[g.id] != null) continue
    const tags = guideTags[g.id] || []
    let dot = 0
    for (const tid of tags) dot += pref[tid] || 0
    const guideNorm = Math.sqrt(tags.length)
    const similarity = prefNorm === 0 || guideNorm === 0 ? 0 : dot / (prefNorm * guideNorm)
    if (similarity > 0) anySimilarity = true
    scored.push({ g, score: 0.7 * similarity + (0.3 * hotScore(g)) / maxHot })
  }
  if (!scored.length || !anySimilarity) return hotResult(db, n, '热门攻略推荐')

  scored.sort((a, b) => b.score - a.score || hotScore(b.g) - hotScore(a.g))
  const top = scored.slice(0, n).map((s) => s.g)

  // 5) 推荐理由：只从本次命中结果中取偏好值最高的前两个标签
  const hitTagIds = new Set()
  for (const g of top) {
    for (const t of g.tags || []) {
      if ((pref[t.id] || 0) > 0) hitTagIds.add(t.id)
    }
  }
  const topTagIds = [...hitTagIds].sort((a, b) => (pref[b] || 0) - (pref[a] || 0)).slice(0, 2)
  const names = topTagIds
    .map((id) => (db.tags.find((t) => t.id === id) || {}).name)
    .filter(Boolean)
    .join('、')
  const reason = names ? `根据你浏览、收藏过的【${names}】类攻略推荐` : '根据你的兴趣偏好推荐'

  return { strategy: 'PERSONALIZED', reason, items: top.map((g) => guideVo(db, g)) }
}

function scenicVo(db, s) {
  const cat = db.categories.find((c) => c.id === s.categoryId)
  return {
    ...clone(s),
    categoryName: cat ? cat.name : s.categoryName ?? null,
    tags: tagObjects(db, s.tags),
  }
}

function applyGuideFields(g, body, db) {
  g.title = String(body.title || '').trim()
  g.coverImage = body.coverImage || null
  g.destination = body.destination || null
  g.scenicSpotId = body.scenicSpotId ? Number(body.scenicSpotId) : null
  const scenic = g.scenicSpotId ? db.scenics.find((s) => s.id === g.scenicSpotId) : null
  g.scenicSpotId = scenic ? scenic.id : null
  g.scenicSpotName = scenic ? scenic.name : null
  g.days = body.days === undefined || body.days === null || body.days === '' ? null : Number(body.days)
  g.season = body.season || null
  g.budgetLevel = body.budgetLevel || null
  g.budgetMin = body.budgetMin === undefined || body.budgetMin === null || body.budgetMin === '' ? null : Number(body.budgetMin)
  g.budgetMax = body.budgetMax === undefined || body.budgetMax === null || body.budgetMax === '' ? null : Number(body.budgetMax)
  g.travelType = body.travelType || null
  g.timeType = body.timeType || null
  g.summary = body.summary || null
  g.content = String(body.content || '')
  g.tags = tagObjects(db, body.tagIds || [])
  const now = nowStr()
  g.routeNodes = (body.routeNodes || [])
    .filter((node) => node && String(node.name || '').trim())
    .map((node, i) => ({
      id: db.nextIds.routeNode++,
      guideId: g.id,
      seq: node.seq == null ? i + 1 : Number(node.seq),
      name: String(node.name).trim(),
      description: node.description || null,
      duration: node.duration || null,
      cost: node.cost === undefined || node.cost === null || node.cost === '' ? null : Number(node.cost),
      tips: node.tips || null,
      createdAt: now,
    }))
}

function validateGuideBody(body) {
  if (!String(body.title || '').trim()) throw new HttpError(400, '标题不能为空')
  if (!String(body.content || '').trim()) throw new HttpError(400, '攻略正文不能为空')
  if (body.budgetMin != null && body.budgetMin !== '' && Number(body.budgetMin) < 0) {
    throw new HttpError(400, '预算不能为负数')
  }
  if (body.budgetMax != null && body.budgetMax !== '' && Number(body.budgetMax) < 0) {
    throw new HttpError(400, '预算不能为负数')
  }
  if (
    body.budgetMin != null &&
    body.budgetMin !== '' &&
    body.budgetMax != null &&
    body.budgetMax !== '' &&
    Number(body.budgetMin) > Number(body.budgetMax)
  ) {
    throw new HttpError(400, '预算下限不能大于预算上限')
  }
}

async function dispatch(db, uid, method, p, params, body, config) {
  // --------------------------- auth ---------------------------
  if (method === 'post' && p === '/auth/login') {
    const user = db.users.find((u) => u.username === String(body.username || '').trim())
    if (!user || user.password !== body.password) throw new HttpError(400, '用户名或密码错误')
    if (user.status === 0) throw new HttpError(400, '账号已被禁用')
    const token = newToken(db, user.id)
    return { token, user: toUserVo(user) }
  }

  if (method === 'post' && p === '/auth/register') {
    const username = String(body.username || '').trim()
    const password = String(body.password || '')
    if (!/^[a-zA-Z0-9_]{3,20}$/.test(username)) throw new HttpError(400, 'username: 用户名长度需在 3-20 位之间，且只能包含字母、数字和下划线')
    if (password.length < 6 || password.length > 32) throw new HttpError(400, 'password: 密码长度需在 6-32 位之间')
    if (db.users.some((u) => u.username === username)) throw new HttpError(400, '用户名已存在')
    const user = {
      id: db.nextIds.user++,
      username,
      password,
      nickname: String(body.nickname || '').trim() || username,
      avatar: null,
      email: body.email || null,
      phone: null,
      role: 'USER',
      status: 1,
    }
    db.users.push(user)
    const token = newToken(db, user.id)
    return { token, user: toUserVo(user) }
  }

  if (method === 'get' && p === '/auth/me') {
    const u = authUser(db, uid)
    return toUserVo(u)
  }

  // --------------------------- user ---------------------------
  if (method === 'put' && p === '/user/profile') {
    const u = authUser(db, uid)
    if (body.nickname !== undefined) u.nickname = body.nickname
    if (body.avatar !== undefined) u.avatar = body.avatar
    if (body.email !== undefined) u.email = body.email
    if (body.phone !== undefined) u.phone = body.phone
    return toUserVo(u)
  }

  if (method === 'put' && p === '/user/password') {
    const u = authUser(db, uid)
    if (u.password !== body.oldPassword) throw new HttpError(400, '原密码错误')
    if (!body.newPassword || String(body.newPassword).length < 6) throw new HttpError(400, '新密码长度需在 6-32 位之间')
    u.password = body.newPassword
    return null
  }

  // --------------------------- category ---------------------------
  if (method === 'get' && p === '/category/list') {
    let list = db.categories.filter((c) => c.status === 1)
    if (str(params.type)) list = list.filter((c) => c.type === params.type)
    list = list.slice().sort((a, b) => (a.type < b.type ? -1 : a.type > b.type ? 1 : 0) || a.sort - b.sort || a.id - b.id)
    return clone(list)
  }

  if (method === 'post' && p === '/category') {
    adminUser(db, uid)
    const name = String(body.name || '').trim()
    const type = String(body.type || '').trim()
    if (!name || !type) throw new HttpError(400, '分类名称和分类维度不能为空')
    if (db.categories.some((c) => c.type === type && c.name === name)) throw new HttpError(400, '该维度下已存在同名分类')
    const c = { id: db.nextIds.category++, name, type, sort: num(body.sort, 0), status: body.status == null ? 1 : body.status, createdAt: nowStr() }
    db.categories.push(c)
    return clone(c)
  }

  let m = p.match(/^\/category\/(\d+)$/)
  if (m && method === 'put') {
    adminUser(db, uid)
    const c = db.categories.find((x) => x.id === Number(m[1]))
    if (!c) throw new HttpError(404, '分类不存在')
    if (String(body.name || '').trim()) c.name = String(body.name).trim()
    if (String(body.type || '').trim()) c.type = String(body.type).trim()
    if (body.sort != null) c.sort = Number(body.sort)
    if (body.status != null) c.status = Number(body.status)
    return clone(c)
  }
  if (m && method === 'delete') {
    adminUser(db, uid)
    const id = Number(m[1])
    db.categories = db.categories.filter((x) => x.id !== id)
    for (const s of db.scenics) if (s.categoryId === id) s.categoryId = null
    return null
  }

  // --------------------------- tag ---------------------------
  if (method === 'get' && p === '/tag/list') {
    return clone(db.tags.filter((t) => t.status === 1).slice().sort((a, b) => a.sort - b.sort || a.id - b.id))
  }

  if (method === 'post' && p === '/tag') {
    adminUser(db, uid)
    const name = String(body.name || '').trim()
    if (!name) throw new HttpError(400, '标签名称不能为空')
    if (db.tags.some((t) => t.name === name)) throw new HttpError(400, '标签已存在')
    const t = { id: db.nextIds.tag++, name, sort: num(body.sort, 0), status: body.status == null ? 1 : body.status, createdAt: nowStr() }
    db.tags.push(t)
    return clone(t)
  }

  m = p.match(/^\/tag\/(\d+)$/)
  if (m && method === 'put') {
    adminUser(db, uid)
    const t = db.tags.find((x) => x.id === Number(m[1]))
    if (!t) throw new HttpError(404, '标签不存在')
    if (String(body.name || '').trim()) t.name = String(body.name).trim()
    if (body.sort != null) t.sort = Number(body.sort)
    if (body.status != null) t.status = Number(body.status)
    return clone(t)
  }
  if (m && method === 'delete') {
    adminUser(db, uid)
    const id = Number(m[1])
    db.tags = db.tags.filter((x) => x.id !== id)
    for (const g of db.guides) g.tags = (g.tags || []).filter((t) => t.id !== id)
    for (const s of db.scenics) s.tags = (s.tags || []).filter((t) => t.id !== id)
    return null
  }

  // --------------------------- scenic ---------------------------
  if (method === 'get' && p === '/scenic/list') {
    let list = db.scenics.filter((s) => s.status === 1)
    const keyword = str(params.keyword).trim()
    if (keyword) {
      list = list.filter(
        (s) => (s.name || '').includes(keyword) || (s.summary || '').includes(keyword) || (s.region || '').includes(keyword)
      )
    }
    if (params.categoryId != null && params.categoryId !== '') {
      list = list.filter((s) => s.categoryId === Number(params.categoryId))
    }
    if (str(params.region).trim()) list = list.filter((s) => (s.region || '').includes(String(params.region).trim()))
    if (params.tagId != null && params.tagId !== '') {
      list = list.filter((s) => (s.tags || []).some((t) => t.id === Number(params.tagId)))
    }
    list = list.slice().sort((a, b) => (b.views || 0) - (a.views || 0) || a.id - b.id)
    const page = paginate(list.map((s) => scenicVo(db, s)), params)
    return page
  }

  m = p.match(/^\/scenic\/(\d+)$/)
  if (m && method === 'get') {
    const s = db.scenics.find((x) => x.id === Number(m[1]))
    if (!s) throw new HttpError(404, '景区不存在')
    s.views = (s.views || 0) + 1
    return scenicVo(db, s)
  }
  if (p === '/scenic' && method === 'post') {
    adminUser(db, uid)
    if (!String(body.name || '').trim()) throw new HttpError(400, '景区名称不能为空')
    const s = {
      id: db.nextIds.scenic++,
      name: String(body.name).trim(),
      categoryId: body.categoryId ? Number(body.categoryId) : null,
      region: body.region || null,
      summary: body.summary || null,
      openTime: body.openTime || null,
      ticketInfo: body.ticketInfo || null,
      traffic: body.traffic || null,
      tips: body.tips || null,
      coverImage: body.coverImage || null,
      views: 0,
      status: 1,
      tags: tagObjects(db, body.tagIds || []),
    }
    db.scenics.push(s)
    return s.id
  }
  if (m && method === 'put') {
    adminUser(db, uid)
    const s = db.scenics.find((x) => x.id === Number(m[1]))
    if (!s) throw new HttpError(404, '景区不存在')
    Object.assign(s, {
      name: String(body.name || '').trim(),
      categoryId: body.categoryId ? Number(body.categoryId) : null,
      region: body.region || null,
      summary: body.summary || null,
      openTime: body.openTime || null,
      ticketInfo: body.ticketInfo || null,
      traffic: body.traffic || null,
      tips: body.tips || null,
      coverImage: body.coverImage || null,
      tags: tagObjects(db, body.tagIds || []),
    })
    return null
  }
  if (m && method === 'delete') {
    adminUser(db, uid)
    const id = Number(m[1])
    db.scenics = db.scenics.filter((x) => x.id !== id)
    for (const g of db.guides) {
      if (g.scenicSpotId === id) {
        g.scenicSpotId = null
        g.scenicSpotName = null
      }
    }
    return null
  }

  // --------------------------- recommend ---------------------------
  if (method === 'get' && p === '/recommend/guides') {
    return recommendResult(db, uid, params.limit)
  }
  if (method === 'get' && p === '/recommend/hot') {
    return hotResult(db, normalizeLimit(params.limit), '热门攻略推荐')
  }

  // --------------------------- admin ---------------------------
  if (method === 'get' && p === '/admin/guides') {
    adminUser(db, uid)
    let list = db.guides.slice()
    if (str(params.status).trim()) list = list.filter((g) => g.status === params.status)
    list.sort((a, b) => (a.createdAt < b.createdAt ? 1 : a.createdAt > b.createdAt ? -1 : 0) || b.id - a.id)
    return paginate(list.map((g) => guideVo(db, g)), params)
  }

  m = p.match(/^\/admin\/guide\/(\d+)\/audit$/)
  if (m && method === 'put') {
    adminUser(db, uid)
    const g = db.guides.find((x) => x.id === Number(m[1]))
    if (!g) throw new HttpError(404, '攻略不存在')
    if (body.status !== 'PUBLISHED' && body.status !== 'REJECTED') {
      throw new HttpError(400, '审核状态只能为 PUBLISHED 或 REJECTED')
    }
    g.status = body.status
    return null
  }

  if (method === 'get' && p === '/admin/stats') {
    adminUser(db, uid)
    return {
      userCount: db.users.length,
      guideCount: db.guides.length,
      pendingCount: db.guides.filter((g) => g.status === 'PENDING').length,
      publishedCount: db.guides.filter((g) => g.status === 'PUBLISHED').length,
      commentCount: db.comments.length,
      scenicCount: db.scenics.length,
    }
  }

  if (method === 'get' && p === '/admin/comments') {
    adminUser(db, uid)
    const list = db.comments
      .slice()
      .sort((a, b) => (a.createdAt < b.createdAt ? 1 : a.createdAt > b.createdAt ? -1 : 0) || b.id - a.id)
      .map((c) => commentVo(db, c))
    return paginate(list, params)
  }

  m = p.match(/^\/admin\/comment\/(\d+)\/status$/)
  if (m && method === 'put') {
    adminUser(db, uid)
    const c = db.comments.find((x) => x.id === Number(m[1]))
    if (!c) throw new HttpError(404, '评论不存在')
    const newStatus = Number(body.status) === 0 ? 0 : 1
    c.status = newStatus
    if (newStatus === 0) {
      for (const r of db.comments) if (r.parentId === c.id) r.status = 0
    }
    const g = db.guides.find((x) => x.id === c.guideId)
    refreshGuideCommentCount(db, g)
    return null
  }

  // --------------------------- guide ---------------------------
  if (method === 'get' && p === '/guide/list') {
    let list = db.guides.filter((g) => g.status === 'PUBLISHED')
    const keyword = str(params.keyword).trim()
    if (keyword) {
      list = list.filter(
        (g) => (g.title || '').includes(keyword) || (g.summary || '').includes(keyword) || (g.destination || '').includes(keyword)
      )
    }
    if (str(params.destination).trim()) list = list.filter((g) => (g.destination || '').includes(String(params.destination).trim()))
    if (params.scenicSpotId != null && params.scenicSpotId !== '') list = list.filter((g) => g.scenicSpotId === Number(params.scenicSpotId))
    if (params.categoryId != null && params.categoryId !== '') {
      const spotIds = new Set(db.scenics.filter((s) => s.categoryId === Number(params.categoryId)).map((s) => s.id))
      list = list.filter((g) => g.scenicSpotId != null && spotIds.has(g.scenicSpotId))
    }
    if (params.tagId != null && params.tagId !== '') list = list.filter((g) => (g.tags || []).some((t) => t.id === Number(params.tagId)))
    if (str(params.budgetLevel).trim()) list = list.filter((g) => g.budgetLevel === params.budgetLevel)
    if (str(params.timeType).trim()) list = list.filter((g) => g.timeType === params.timeType)
    if (str(params.season).trim()) list = list.filter((g) => g.season === params.season)
    if (str(params.travelType).trim()) list = list.filter((g) => g.travelType === params.travelType)
    if (params.days != null && params.days !== '') list = list.filter((g) => g.days === Number(params.days))

    const sort = str(params.sort)
    if (sort === 'hot') list.sort((a, b) => (b.views || 0) - (a.views || 0) || b.id - a.id)
    else if (sort === 'favorites') list.sort((a, b) => (b.favoriteCount || 0) - (a.favoriteCount || 0) || b.id - a.id)
    else list.sort((a, b) => (a.createdAt < b.createdAt ? 1 : a.createdAt > b.createdAt ? -1 : 0) || b.id - a.id)

    return paginate(list.map((g) => guideVo(db, g)), params)
  }

  if (method === 'get' && p === '/guide/favorites') {
    const user = authUser(db, uid)
    const favs = db.favorites.filter((f) => f.userId === user.id)
    const list = favs
      .map((f) => db.guides.find((g) => g.id === f.guideId))
      .filter(Boolean)
      .map((g) => guideVo(db, g))
    return paginate(list, params)
  }

  if (method === 'get' && p === '/guide/my') {
    const user = authUser(db, uid)
    const list = db.guides
      .filter((g) => g.userId === user.id)
      .slice()
      .sort((a, b) => (a.createdAt < b.createdAt ? 1 : a.createdAt > b.createdAt ? -1 : 0) || b.id - a.id)
      .map((g) => guideVo(db, g))
    return paginate(list, params)
  }

  if (method === 'post' && p === '/guide') {
    const user = authUser(db, uid)
    validateGuideBody(body)
    const id = db.nextIds.guide++
    const now = nowStr()
    const g = {
      id,
      userId: user.id,
      views: 0,
      favoriteCount: 0,
      commentCount: 0,
      status: 'PENDING',
      createdAt: now,
      updatedAt: now,
    }
    applyGuideFields(g, body, db)
    db.guides.unshift(g)
    return id
  }

  // 注意：/guide/list 等已先处理；下面处理 /{id} 系列
  m = p.match(/^\/guide\/(\d+)$/)
  if (m && method === 'get') {
    const g = db.guides.find((x) => x.id === Number(m[1]))
    if (!g) throw new HttpError(404, '攻略不存在')
    const isOwnerOrAdmin = uid != null && (uid === g.userId || isAdminUid(db, uid))
    if (g.status !== 'PUBLISHED' && !isOwnerOrAdmin) throw new HttpError(404, '攻略不存在或尚未发布')
    g.views = (g.views || 0) + 1
    if (uid != null) {
      db.reads.push({ userId: uid, guideId: g.id, duration: 0, isFullRead: 0, createdAt: nowStr() })
    }
    return guideDetailVo(db, g, uid)
  }

  if (m && method === 'put') {
    const user = authUser(db, uid)
    const g = db.guides.find((x) => x.id === Number(m[1]))
    if (!g) throw new HttpError(404, '攻略不存在')
    if (user.id !== g.userId && user.role !== 'ADMIN') throw new HttpError(403, '无权编辑该攻略')
    validateGuideBody(body)
    applyGuideFields(g, body, db)
    if (user.role !== 'ADMIN' && (g.status === 'PUBLISHED' || g.status === 'REJECTED')) {
      g.status = 'PENDING'
    }
    g.updatedAt = nowStr()
    return null
  }

  if (m && method === 'delete') {
    const user = authUser(db, uid)
    const g = db.guides.find((x) => x.id === Number(m[1]))
    if (!g) throw new HttpError(404, '攻略不存在')
    if (user.id !== g.userId && user.role !== 'ADMIN') throw new HttpError(403, '无权删除该攻略')
    const gid = g.id
    db.guides = db.guides.filter((x) => x.id !== gid)
    db.comments = db.comments.filter((c) => c.guideId !== gid)
    db.favorites = db.favorites.filter((f) => f.guideId !== gid)
    db.reads = db.reads.filter((r) => r.guideId !== gid)
    return null
  }

  m = p.match(/^\/guide\/(\d+)\/favorite$/)
  if (m && (method === 'post' || method === 'delete')) {
    const user = authUser(db, uid)
    const g = db.guides.find((x) => x.id === Number(m[1]))
    if (!g) throw new HttpError(404, '攻略不存在')
    if (method === 'post') {
      if (!db.favorites.some((f) => f.userId === user.id && f.guideId === g.id)) {
        db.favorites.push({ userId: user.id, guideId: g.id })
      }
    } else {
      db.favorites = db.favorites.filter((f) => !(f.userId === user.id && f.guideId === g.id))
    }
    g.favoriteCount = db.favorites.filter((f) => f.guideId === g.id).length
    return { favorited: method === 'post', favoriteCount: g.favoriteCount }
  }

  m = p.match(/^\/guide\/(\d+)\/comment$/)
  if (m && method === 'post') {
    const user = authUser(db, uid)
    const g = db.guides.find((x) => x.id === Number(m[1]))
    if (!g) throw new HttpError(404, '攻略不存在')
    const content = String(body.content || '').trim()
    if (!content) throw new HttpError(400, '评论内容不能为空')
    if (content.length > 1000) throw new HttpError(400, '评论不能超过 1000 个字符')
    if (body.parentId != null) {
      const parent = db.comments.find((c) => c.id === Number(body.parentId))
      if (!parent || parent.guideId !== g.id || parent.parentId != null || parent.status !== 1) {
        throw new HttpError(400, '回复的评论不存在或不可回复')
      }
    }
    const c = {
      id: db.nextIds.comment++,
      guideId: g.id,
      userId: user.id,
      parentId: body.parentId == null ? null : Number(body.parentId),
      content,
      status: 1,
      createdAt: nowStr(),
    }
    db.comments.unshift(c)
    refreshGuideCommentCount(db, g)
    return commentVo(db, c)
  }

  m = p.match(/^\/guide\/(\d+)\/comments$/)
  if (m && method === 'get') {
    const gid = Number(m[1])
    const list = db.comments
      .filter((c) => c.guideId === gid && c.status === 1)
      .slice()
      .sort((a, b) => (a.createdAt < b.createdAt ? 1 : a.createdAt > b.createdAt ? -1 : 0) || b.id - a.id)
      .map((c) => commentVo(db, c))
    return paginate(list, params)
  }

  m = p.match(/^\/guide\/(\d+)\/read$/)
  if (m && method === 'post') {
    if (uid == null) return null
    const gid = Number(m[1])
    const g = db.guides.find((x) => x.id === gid)
    if (!g) return null
    const duration = Math.max(0, num(body.duration, 0))
    const fullRead = Number(body.isFullRead) === 1 ? 1 : 0
    const existing = [...db.reads].reverse().find((r) => r.userId === uid && r.guideId === gid)
    if (existing) {
      existing.duration = Math.max(existing.duration || 0, duration)
      existing.isFullRead = Math.max(existing.isFullRead || 0, fullRead)
    } else {
      db.reads.push({ userId: uid, guideId: gid, duration, isFullRead: fullRead, createdAt: nowStr() })
    }
    return null
  }

  m = p.match(/^\/comment\/(\d+)$/)
  if (m && method === 'delete') {
    const user = authUser(db, uid)
    const c = db.comments.find((x) => x.id === Number(m[1]))
    if (!c) throw new HttpError(404, '评论不存在')
    if (user.id !== c.userId && user.role !== 'ADMIN') throw new HttpError(403, '无权删除该评论')
    db.comments = db.comments.filter((x) => x.id !== c.id)
    const g = db.guides.find((x) => x.id === c.guideId)
    refreshGuideCommentCount(db, g)
    return null
  }

  throw new HttpError(404, '演示版未实现该接口: ' + method.toUpperCase() + ' ' + p)
}

/**
 * axios adapter 入口
 */
export default async function mockAdapter(config) {
  await new Promise((resolve) => setTimeout(resolve, 60))

  let method = (config.method || 'get').toLowerCase()
  let p = String(config.url || '').split('?')[0]
  if (!p.startsWith('/')) p = '/' + p
  if (p.startsWith('/api/')) p = p.slice(4)
  if (p.length > 1 && p.endsWith('/')) p = p.slice(0, -1)
  const params = config.params || {}
  let body = config.data
  if (typeof body === 'string') {
    try {
      body = JSON.parse(body)
    } catch (e) {
      body = {}
    }
  }
  if (!body || typeof body !== 'object') body = {}

  const db = loadDb()
  const uid = getUid(db, config)

  try {
    const data = await dispatch(db, uid, method, p, params, body, config)
    saveDb(db)
    return {
      data: { code: 200, message: 'ok', data: data === undefined ? null : data },
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
      request: {},
    }
  } catch (e) {
    let status = 500
    let message = '服务器内部错误（演示版）'
    if (e instanceof HttpError) {
      status = e.status
      message = e.message
    } else {
      console.error('[demo mock]', e)
    }
    const err = new Error(message)
    err.config = config
    err.isAxiosError = true
    err.response = {
      data: { code: status, message, data: null },
      status,
      statusText: 'Error',
      headers: {},
      config,
      request: {},
    }
    throw err
  }
}
