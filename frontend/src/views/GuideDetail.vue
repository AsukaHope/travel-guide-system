<template>
  <div class="guide-detail-page">
    <div class="tg-container">
      <el-breadcrumb separator="/" class="tg-breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/guides' }">攻略</el-breadcrumb-item>
        <el-breadcrumb-item>{{ shortTitle }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div v-if="loading" class="tg-loading-card tg-card">
        <!-- 加载中 -->
        <el-skeleton :rows="9" animated />
      </div>

      <div v-else-if="loadError" class="tg-error">
        <!-- 加载失败 -->
        <div class="tg-error-emoji" aria-hidden="true">🧭</div>
        <h3>攻略走丢了</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadDetail">重新加载</el-button>
          <el-button @click="router.push('/guides')">返回攻略列表</el-button>
        </div>
      </div>

      <template v-else-if="guide">
        <!-- 标题区 -->
        <header class="detail-header tg-card">
          <div class="detail-tags-top">
            <span
              v-if="guide.status && guide.status !== 'PUBLISHED'"
              class="status-pill"
              :class="`is-${String(guide.status).toLowerCase()}`"
            >
              {{ guideStatusLabel(guide.status, '未知状态') }}
            </span>
            <span class="tg-chip">📍 {{ guide.destination || '目的地待定' }}</span>
            <span v-if="guide.scenicSpotName" class="tg-chip is-plain">🏞️ {{ guide.scenicSpotName }}</span>
            <span v-if="guide.budgetLevel" class="tg-chip is-warm">{{ budgetLevelLabel(guide.budgetLevel) }}</span>
            <span v-if="guide.timeType" class="tg-chip is-plain">{{ timeTypeLabel(guide.timeType) }}</span>
            <span v-if="guide.season" class="tg-chip is-plain">{{ seasonIcon(guide.season) }} {{ seasonLabel(guide.season) }}</span>
          </div>

          <h1 class="detail-title">{{ guide.title || '未命名攻略' }}</h1>
          <p v-if="guide.summary" class="detail-summary">{{ guide.summary }}</p>

          <div class="detail-author-row">
            <el-avatar :size="40" :src="author.avatar || undefined" class="author-avatar">{{ authorInitial }}</el-avatar>
            <div class="author-info">
              <span class="author-name">{{ authorName }}</span>
              <span class="author-time">发布于 {{ formatDate(guide.createdAt) || '未知时间' }}</span>
            </div>
            <div class="detail-stats">
              <span title="浏览量">👁 {{ guide.views ?? 0 }} 次浏览</span>
              <span title="收藏量">⭐ {{ guide.favoriteCount ?? 0 }} 人收藏</span>
              <span title="评论数">💬 {{ guide.commentCount ?? 0 }} 条评论</span>
            </div>
          </div>
        </header>

        <div class="detail-layout">
          <!-- 左侧主内容 -->
          <div class="detail-main">
            <div class="detail-cover tg-card">
              <div class="cover-frame">
                <CoverImage
                  :image="guide.coverImage || ''"
                  :alt="guide.title || '攻略封面'"
                  :seed="guide.title || guide.destination || '任意门'"
                />
              </div>
            </div>

            <!-- 正文（v-html 渲染，渲染前做轻量清洗） -->
            <article class="detail-content tg-card">
              <h2 class="block-title">📖 游记正文</h2>
              <div v-if="sanitizedContent" class="guide-content rich-text" v-html="sanitizedContent"></div>
              <el-empty v-else :image-size="80" description="作者还没有填写正文内容" />
            </article>

            <!-- 攻略相册 -->
            <section v-if="guideImages.length" class="detail-gallery tg-card">
              <h2 class="block-title">📷 旅行相册</h2>
              <p class="block-sub">共 {{ guideImages.length }} 张 · 点击图片可查看大图</p>
              <div class="gallery-grid">
                <el-image
                  v-for="(img, index) in guideImages"
                  :key="img + index"
                  :src="img"
                  :preview-src-list="guideImages"
                  :initial-index="index"
                  fit="cover"
                  class="gallery-item"
                  preview-teleported
                  lazy
                />
              </div>
            </section>

            <!-- 路线节点 -->
            <section v-if="routeNodes.length" class="detail-route tg-card">
              <h2 class="block-title">🧭 行程路线</h2>
              <p class="block-sub">共 {{ routeNodes.length }} 站 · 每天几点出发、停留多久一目了然</p>
              <el-timeline class="route-timeline">
                <el-timeline-item
                  v-for="(node, index) in routeNodes"
                  :key="node.id ?? `${node.seq ?? index}-${node.name ?? 'node'}`"
                  :timestamp="timeLabel(node, index)"
                  placement="top"
                  :color="index === 0 ? '#0f8fe6' : '#8ed0f8'"
                >
                  <div class="route-node">
                    <el-image
                      v-if="node.imageUrl"
                      class="route-node-photo"
                      :src="node.imageUrl"
                      :preview-src-list="[node.imageUrl]"
                      fit="cover"
                      preview-teleported
                      lazy
                    />
                    <div class="route-node-body">
                      <div class="route-node-head">
                        <h3>{{ node.name || '未命名节点' }}</h3>
                        <div class="route-node-meta">
                          <span v-if="node.duration" class="tg-chip">⏱️ 停留 {{ node.duration }}</span>
                          <span
                            v-if="node.cost !== null && node.cost !== undefined && node.cost !== ''"
                            class="tg-chip is-warm"
                          >
                            💰 ¥{{ node.cost }}
                          </span>
                        </div>
                      </div>
                      <p v-if="node.description" class="route-desc">{{ node.description }}</p>
                      <div v-if="node.tips" class="route-tips">
                        <span>💡 小贴士</span>{{ node.tips }}
                      </div>
                    </div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </section>

            <!-- 标签 -->
            <section v-if="tags.length" class="detail-tags-card tg-card">
              <h2 class="block-title">🏷️ 相关标签</h2>
              <div class="detail-tags">
                <router-link
                  v-for="tag in tags"
                  :key="tag.id ?? tag.name"
                  :to="{ path: '/guides', query: { tagId: tag.id } }"
                  class="tg-chip detail-tag-chip"
                >
                  # {{ tag.name }}
                </router-link>
              </div>
            </section>

            <!-- 评论区 -->
            <section class="comments-card tg-card">
              <h2 class="block-title">
                💬 旅行者评论
                <span class="comment-total">{{ guide.commentCount ?? 0 }}</span>
              </h2>

              <div v-if="userStore.isLogin" class="comment-form">
                <div v-if="replyTarget" class="reply-banner">
                  <span>正在回复 <strong>@{{ replyTarget.nickname }}</strong></span>
                  <button type="button" class="link-btn" @click="cancelReply">取消回复</button>
                </div>
                <el-input
                  ref="commentInputRef"
                  v-model="commentText"
                  type="textarea"
                  :rows="3"
                  maxlength="500"
                  show-word-limit
                  resize="none"
                  :placeholder="replyTarget ? `回复 @${replyTarget.nickname}：` : '分享你的旅行想法，友善发言哦～'"
                />
                <div class="comment-form-foot">
                  <span class="comment-form-hint">友善交流，让旅途更有温度</span>
                  <el-button
                    type="primary"
                    :loading="commentSubmitting"
                    :disabled="!commentText.trim()"
                    @click="submitComment"
                  >
                    {{ replyTarget ? '发表回复' : '发表评论' }}
                  </el-button>
                </div>
              </div>

              <div v-else class="comment-login-tip">
                <span>登录后即可参与评论，和旅行者一起交流～</span>
                <el-button type="primary" plain size="small" @click="goLogin">去登录</el-button>
              </div>

              <div v-loading="commentsLoading" class="comment-list-wrap">
                <template v-if="commentViews.length">
                  <div v-for="comment in commentViews" :key="comment.id ?? comment.nickname + '-' + comment.createdAt" class="comment-item">
                    <el-avatar :size="38" :src="comment.avatar || undefined" class="comment-avatar">
                      {{ comment.initial }}
                    </el-avatar>
                    <div class="comment-main">
                      <div class="comment-meta">
                        <span class="comment-nickname">{{ comment.nickname }}</span>
                        <span v-if="comment.replyToNickname" class="comment-reply-to">回复 @{{ comment.replyToNickname }}</span>
                        <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
                      </div>
                      <p class="comment-content">{{ comment.content }}</p>
                      <div class="comment-ops">
                        <button type="button" class="link-btn" @click="startReply(comment)">回复</button>
                        <button
                          v-if="canDeleteComment(comment)"
                          type="button"
                          class="link-btn is-danger"
                          @click="handleDeleteComment(comment)"
                        >
                          删除
                        </button>
                      </div>

                      <div v-if="comment.replies && comment.replies.length" class="comment-replies">
                        <div
                          v-for="reply in comment.replies"
                          :key="reply.id ?? reply.nickname + '-' + reply.createdAt"
                          class="comment-item is-reply"
                        >
                          <el-avatar :size="30" :src="reply.avatar || undefined" class="comment-avatar">
                            {{ reply.initial }}
                          </el-avatar>
                          <div class="comment-main">
                            <div class="comment-meta">
                              <span class="comment-nickname">{{ reply.nickname }}</span>
                              <span v-if="reply.replyToNickname" class="comment-reply-to">回复 @{{ reply.replyToNickname }}</span>
                              <span class="comment-time">{{ formatDate(reply.createdAt) }}</span>
                            </div>
                            <p class="comment-content">{{ reply.content }}</p>
                            <div class="comment-ops">
                              <button type="button" class="link-btn" @click="startReply(reply, comment)">回复</button>
                              <button
                                v-if="canDeleteComment(reply)"
                                type="button"
                                class="link-btn is-danger"
                                @click="handleDeleteComment(reply)"
                              >
                                删除
                              </button>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>

                  <div v-if="commentsTotal > commentsSize" class="comments-pagination">
                    <el-pagination
                      background
                      layout="prev, pager, next"
                      :pager-count="5"
                      :total="commentsTotal"
                      :page-size="commentsSize"
                      :current-page="commentsPage"
                      @current-change="handleCommentsPageChange"
                    />
                  </div>
                </template>

                <el-empty
                  v-else-if="!commentsLoading"
                  :image-size="78"
                  :description="commentsError ? '评论加载失败，请稍后再试' : '还没有评论，来抢占沙发吧～'"
                >
                  <el-button v-if="commentsError" size="small" @click="loadComments(commentsPage)">重新加载</el-button>
                </el-empty>
              </div>
            </section>
          </div>

          <!-- 右侧行程速览 -->
          <aside class="detail-side">
            <div class="side-card tg-card">
              <h3 class="side-title">🧳 行程速览</h3>
              <dl class="info-list">
                <div class="info-row">
                  <dt>目的地</dt>
                  <dd>{{ guide.destination || '未填写' }}</dd>
                </div>
                <div class="info-row">
                  <dt>关联景区</dt>
                  <dd>{{ guide.scenicSpotName || '未关联' }}</dd>
                </div>
                <div class="info-row">
                  <dt>行程天数</dt>
                  <dd>{{ guide.days ? `${guide.days} 天` : '未填写' }}</dd>
                </div>
                <div class="info-row">
                  <dt>最佳季节</dt>
                  <dd>{{ guide.season ? `${seasonIcon(guide.season)} ${seasonLabel(guide.season)}` : '未填写' }}</dd>
                </div>
                <div class="info-row">
                  <dt>价位</dt>
                  <dd>{{ guide.budgetLevel ? budgetLevelLabel(guide.budgetLevel) : '未填写' }}</dd>
                </div>
                <div class="info-row">
                  <dt>人均预算</dt>
                  <dd>{{ formatBudget(guide.budgetMin, guide.budgetMax) }}</dd>
                </div>
                <div class="info-row">
                  <dt>出行类型</dt>
                  <dd>{{ guide.travelType ? travelTypeLabel(guide.travelType) : '未填写' }}</dd>
                </div>
                <div class="info-row">
                  <dt>时间段</dt>
                  <dd>{{ guide.timeType ? timeTypeLabel(guide.timeType) : '未填写' }}</dd>
                </div>
              </dl>

              <el-button
                class="favorite-btn"
                :type="guide.favorited ? 'success' : 'primary'"
                size="large"
                :loading="favLoading"
                @click="toggleFavorite"
              >
                {{ guide.favorited ? '⭐ 已收藏' : '☆ 收藏这篇攻略' }}
              </el-button>

              <div v-if="canEdit || (userStore.isAdmin && guide.status === 'PENDING')" class="side-actions">
                <el-button v-if="canEdit" plain @click="router.push(`/guide/edit/${guide.id}`)">✏️ 编辑攻略</el-button>
                <el-button
                  v-if="userStore.isAdmin && guide.status === 'PENDING'"
                  plain
                  type="warning"
                  @click="router.push('/admin/audit')"
                >
                  去审核
                </el-button>
              </div>
            </div>

            <div class="side-card side-note tg-card">
              <p>💚 喜欢这篇攻略？收藏它，方便下次出发时再看。</p>
            </div>
          </aside>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CoverImage from '@/components/CoverImage.vue'
import {
  addComment,
  deleteComment,
  favoriteGuide,
  getComments,
  getGuideDetail,
  reportRead,
  unfavoriteGuide
} from '@/api/guide'
import { useUserStore } from '@/stores/user'
import {
  budgetLevelLabel,
  guideStatusLabel,
  seasonIcon,
  seasonLabel,
  timeTypeLabel,
  travelTypeLabel
} from '@/utils/enums'
import { formatBudget, formatDate, normalizePage } from '@/utils/format'
import { sanitizeHtml } from '@/utils/sanitize'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

/* ------------------------------- 详情数据 ------------------------------- */
const guide = ref(null)
const loading = ref(true)
const loadError = ref('')
// 请求序号：快速切换攻略或离开页面时，丢弃已过期的响应
let detailRequestSeq = 0
let commentsRequestSeq = 0

const tags = computed(() => (guide.value && Array.isArray(guide.value.tags) ? guide.value.tags : []))

const routeNodes = computed(() => {
  const list = guide.value && Array.isArray(guide.value.routeNodes) ? guide.value.routeNodes : []
  return [...list].sort((a, b) => Number(a.seq ?? 0) - Number(b.seq ?? 0))
})

const guideImages = computed(() => {
  const imgs = guide.value && Array.isArray(guide.value.images) ? guide.value.images : []
  return imgs.filter(Boolean)
})

/** 行程节点的时间标签：第 1 天 07:30 · 第 1 站 */
function timeLabel(node, index) {
  const seq = node.seq ?? index + 1
  const dayPart = node.day ? `第 ${node.day} 天 ` : ''
  const timePart = node.startTime || ''
  const prefix = `${dayPart}${timePart}`
  return prefix ? `${prefix} · 第 ${seq} 站` : `第 ${seq} 站`
}

const sanitizedContent = computed(() => sanitizeHtml(guide.value && guide.value.content ? guide.value.content : ''))

const author = computed(() => {
  const g = guide.value || {}
  const a = g.author || {}
  return {
    id: a.id !== undefined && a.id !== null ? a.id : g.authorId,
    nickname: a.nickname || g.authorNickname || '旅行者',
    avatar: a.avatar || g.authorAvatar || ''
  }
})
const authorName = computed(() => author.value.nickname)
const authorInitial = computed(() => authorName.value.slice(0, 1).toUpperCase())

const canEdit = computed(() => {
  if (!userStore.isLogin || !guide.value) return false
  if (userStore.isAdmin) return true
  const myId = userStore.user && userStore.user.id
  return (
    author.value.id !== undefined &&
    author.value.id !== null &&
    myId !== undefined &&
    myId !== null &&
    String(author.value.id) === String(myId)
  )
})

const shortTitle = computed(() => {
  const title = (guide.value && guide.value.title) || ''
  if (!title) return '攻略详情'
  return title.length > 16 ? `${title.slice(0, 16)}…` : title
})

/* --------------------------- 浏览行为上报（阅读追踪） --------------------------- */
const READ_FULL_MS = 15000
let readGuideId = null
let readStart = 0
let readReported = true
let readTimer = null

function clearReadTimer() {
  if (readTimer) {
    clearTimeout(readTimer)
    readTimer = null
  }
}

function buildReadPayload(isFullRead) {
  return {
    duration: Math.max(1, Math.round((Date.now() - readStart) / 1000)),
    isFullRead: Boolean(isFullRead)
  }
}

function submitRead(isFullRead) {
  if (readReported || !readGuideId || !readStart) return
  readReported = true
  clearReadTimer()
  const targetId = readGuideId
  const payload = buildReadPayload(isFullRead)
  if (!userStore.isLogin) return
  // 上报失败不打断阅读，也不再重复弹出错误提示
  reportRead(targetId, payload).catch(() => {})
}

function startReadTracking(guideId) {
  clearReadTimer()
  readGuideId = guideId
  readStart = Date.now()
  readReported = false
  if (!userStore.isLogin) return
  // 停留满 15 秒视为完整阅读；离开时未满 15 秒则按非完整阅读上报
  readTimer = setTimeout(() => {
    submitRead(true)
  }, READ_FULL_MS)
}

function stopReadTracking() {
  if (readStart && !readReported) submitRead(false)
  clearReadTimer()
  readStart = 0
  readGuideId = null
}

function handleBeforeUnload() {
  if (readReported || !readGuideId || !readStart || !userStore.isLogin) return
  const token = localStorage.getItem('tg_token')
  if (!token) return
  try {
    readReported = true
    clearReadTimer()
    // 关闭/刷新页面时用 fetch keepalive 尽量送达本次浏览
    fetch(`/api/guide/${readGuideId}/read`, {
      method: 'POST',
      keepalive: true,
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`
      },
      body: JSON.stringify(buildReadPayload(false))
    }).catch(() => {})
  } catch (e) {
    // 忽略页面关闭阶段的上报异常
  }
}

/* ------------------------------- 详情加载 ------------------------------- */
async function loadDetail() {
  const id = route.params.id
  if (!id) return
  const seq = ++detailRequestSeq
  stopReadTracking()
  resetCommentsState()
  loading.value = true
  loadError.value = ''
  guide.value = null
  try {
    const data = await getGuideDetail(id)
    if (seq !== detailRequestSeq) return
    if (!data) throw new Error('未找到这篇攻略')
    guide.value = data
    document.title = `${data.title || '攻略详情'} · 任意门`
    loading.value = false
    startReadTracking(data.id !== undefined && data.id !== null ? data.id : id)
    loadComments(1)
  } catch (e) {
    if (seq !== detailRequestSeq) return
    guide.value = null
    loadError.value = (e && e.message) || '攻略加载失败，请稍后重试'
  } finally {
    if (seq === detailRequestSeq) loading.value = false
  }
}

/* ------------------------------- 收藏切换 ------------------------------- */
const favLoading = ref(false)

async function toggleFavorite() {
  if (!guide.value) return
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再收藏攻略')
    goLogin()
    return
  }
  if (favLoading.value) return
  favLoading.value = true
  const wasFavorited = Boolean(guide.value.favorited)
  try {
    const result = wasFavorited
      ? await unfavoriteGuide(guide.value.id)
      : await favoriteGuide(guide.value.id)
    guide.value.favorited = !wasFavorited
    if (result && typeof result === 'object' && typeof result.favoriteCount === 'number') {
      guide.value.favoriteCount = result.favoriteCount
    } else if (typeof result === 'number') {
      guide.value.favoriteCount = result
    } else {
      guide.value.favoriteCount = Math.max(0, Number(guide.value.favoriteCount || 0) + (wasFavorited ? -1 : 1))
    }
    ElMessage.success(wasFavorited ? '已取消收藏' : '收藏成功，可在「我的收藏」中查看')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    favLoading.value = false
  }
}

/* ------------------------------- 评论区 ------------------------------- */
const comments = ref([])
const commentsTotal = ref(0)
const commentsPage = ref(1)
const commentsSize = 10
const commentsLoading = ref(false)
const commentsError = ref(false)
const commentText = ref('')
const commentSubmitting = ref(false)
const replyTarget = ref(null)
const commentInputRef = ref(null)

/** 评论字段容错归一化（不同实现可能返回 nickname / userNickname / user.nickname 等） */
function normalizeComment(raw) {
  const source = raw || {}
  const u = source.user || {}
  const nickname = source.nickname || source.userNickname || source.authorNickname || u.nickname || '旅行者'
  let parentId = null
  if (source.parentId !== undefined && source.parentId !== null) parentId = source.parentId
  else if (source.parent_id !== undefined && source.parent_id !== null) parentId = source.parent_id
  let userId = null
  if (source.userId !== undefined && source.userId !== null) userId = source.userId
  else if (source.user_id !== undefined && source.user_id !== null) userId = source.user_id
  else if (u.id !== undefined && u.id !== null) userId = u.id
  return {
    id: source.id !== undefined && source.id !== null ? source.id : source.commentId,
    parentId,
    userId,
    content: source.content || '',
    status: source.status,
    createdAt: source.createdAt || source.createTime || source.created_time || '',
    nickname,
    avatar: source.avatar || source.userAvatar || source.authorAvatar || u.avatar || '',
    initial: nickname.slice(0, 1).toUpperCase(),
    replyToNickname: ''
  }
}

const commentViews = computed(() => {
  const records = Array.isArray(comments.value) ? comments.value : []
  const pairs = records.map((raw) => ({ raw, view: normalizeComment(raw) }))

  const nameById = {}
  pairs.forEach(({ view }) => {
    if (view.id !== undefined && view.id !== null) nameById[String(view.id)] = view.nickname
  })

  // 如果后端返回的是带 replies/children 的树形结构，把嵌套回复从顶层列表中去重
  const nestedIds = new Set()
  records.forEach((raw) => {
    const nested = Array.isArray(raw.replies) ? raw.replies : Array.isArray(raw.children) ? raw.children : []
    nested.forEach((r) => {
      if (r && r.id !== undefined && r.id !== null) nestedIds.add(String(r.id))
    })
  })

  return pairs
    .filter(({ view }) => !(view.id !== undefined && view.id !== null && nestedIds.has(String(view.id))))
    .map(({ raw, view }) => {
      const rawReplies = Array.isArray(raw.replies) ? raw.replies : Array.isArray(raw.children) ? raw.children : []
      const replies = rawReplies.map((r) => normalizeComment(r))
      if (view.parentId !== undefined && view.parentId !== null) {
        view.replyToNickname =
          nameById[String(view.parentId)] || raw.parentNickname || raw.replyToNickname || ''
      }
      return {
        ...view,
        replies: replies.filter((r) => !(r.status !== undefined && r.status !== null && Number(r.status) === 0)),
        hidden: view.status !== undefined && view.status !== null && Number(view.status) === 0
      }
    })
    .filter((view) => !view.hidden)
})

function canDeleteComment(comment) {
  if (!userStore.isLogin || !comment) return false
  if (userStore.isAdmin) return true
  const myId = userStore.user && userStore.user.id
  return (
    comment.userId !== undefined &&
    comment.userId !== null &&
    myId !== undefined &&
    myId !== null &&
    String(comment.userId) === String(myId)
  )
}

function resetCommentsState() {
  commentsRequestSeq += 1
  comments.value = []
  commentsTotal.value = 0
  commentsPage.value = 1
  commentsError.value = false
  commentsLoading.value = false
  commentText.value = ''
  replyTarget.value = null
}

async function loadComments(page = 1) {
  if (!guide.value) return
  const seq = ++commentsRequestSeq
  commentsLoading.value = true
  commentsError.value = false
  try {
    const data = await getComments(guide.value.id, { page, size: commentsSize })
    if (seq !== commentsRequestSeq) return
    const paged = normalizePage(data, { page, size: commentsSize })
    comments.value = paged.records
    commentsTotal.value = paged.total
    commentsPage.value = paged.page || page
  } catch (e) {
    if (seq !== commentsRequestSeq) return
    comments.value = []
    commentsTotal.value = 0
    commentsError.value = true
  } finally {
    if (seq === commentsRequestSeq) commentsLoading.value = false
  }
}

function handleCommentsPageChange(page) {
  loadComments(page)
}

function focusCommentInput() {
  nextTick(() => {
    if (commentInputRef.value && typeof commentInputRef.value.focus === 'function') {
      commentInputRef.value.focus()
    }
  })
}

function startReply(comment, rootComment) {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再回复')
    goLogin()
    return
  }
  if (rootComment) {
    replyTarget.value = { id: rootComment.id, nickname: rootComment.nickname }
  } else if (comment.parentId !== undefined && comment.parentId !== null) {
    replyTarget.value = { id: comment.parentId, nickname: comment.replyToNickname || comment.nickname }
  } else {
    replyTarget.value = { id: comment.id, nickname: comment.nickname }
  }
  focusCommentInput()
}

function cancelReply() {
  replyTarget.value = null
}

async function submitComment() {
  if (!guide.value || commentSubmitting.value) return
  if (!userStore.isLogin) {
    goLogin()
    return
  }
  const content = commentText.value.trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentSubmitting.value = true
  try {
    const payload = { content }
    if (replyTarget.value && replyTarget.value.id !== undefined && replyTarget.value.id !== null) {
      payload.parentId = replyTarget.value.id
    }
    await addComment(guide.value.id, payload)
    ElMessage.success(replyTarget.value ? '回复发表成功' : '评论发表成功')
    commentText.value = ''
    replyTarget.value = null
    guide.value.commentCount = Number(guide.value.commentCount || 0) + 1
    await loadComments(1)
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    commentSubmitting.value = false
  }
}

async function handleDeleteComment(comment) {
  if (!comment) return
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？删除后不可恢复。', '删除评论', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  try {
    await deleteComment(comment.id)
    ElMessage.success('评论已删除')
    if (guide.value) {
      guide.value.commentCount = Math.max(0, Number(guide.value.commentCount || 0) - 1)
    }
    if (replyTarget.value && String(replyTarget.value.id) === String(comment.id)) replyTarget.value = null
    const nextPage =
      comments.value.length === 1 && commentsPage.value > 1 ? commentsPage.value - 1 : commentsPage.value
    await loadComments(nextPage)
  } catch (e) {
    // 请求拦截器已提示错误
  }
}

function goLogin() {
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

/* ------------------------------- 生命周期 ------------------------------- */
onMounted(() => {
  window.addEventListener('beforeunload', handleBeforeUnload)
  loadDetail()
})

onBeforeUnmount(() => {
  detailRequestSeq += 1
  commentsRequestSeq += 1
  window.removeEventListener('beforeunload', handleBeforeUnload)
  stopReadTracking()
})

watch(
  () => route.params.id,
  (val, oldVal) => {
    if (val && val !== oldVal) loadDetail()
  }
)
</script>

<style scoped>
.detail-header {
  padding: 26px 30px;
  background: linear-gradient(135deg, #ffffff 0%, #f4fbf9 100%);
}

.detail-tags-top {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.status-pill {
  display: inline-flex;
  align-items: center;
  padding: 2px 11px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  line-height: 1.8;
  color: #ffffff;
  background: #ffb020;
}

.status-pill.is-published {
  background: #0f8fe6;
}

.status-pill.is-rejected {
  background: #e63946;
}

.detail-title {
  margin: 0 0 12px;
  font-size: clamp(26px, 3.4vw, 38px);
  font-weight: 800;
  line-height: 1.32;
  letter-spacing: 0.3px;
  color: var(--tg-text);
}

.detail-summary {
  margin: 0 0 18px;
  font-size: 15px;
  line-height: 1.85;
  color: var(--tg-text-secondary);
  white-space: pre-wrap;
}

.detail-author-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 12px;
  padding-top: 16px;
  border-top: 1px dashed rgba(15, 143, 230, 0.16);
}

.author-avatar {
  flex-shrink: 0;
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #0f8fe6, #5fb9f3);
}

.author-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.author-name {
  font-size: 14px;
  font-weight: 700;
  color: var(--tg-text);
}

.author-time {
  font-size: 12px;
  color: var(--tg-text-muted);
}

.detail-stats {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 16px;
  margin-left: auto;
  font-size: 13px;
  color: var(--tg-text-muted);
}

/* ------------------------------- 两栏布局 ------------------------------- */
.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 24px;
  align-items: start;
  margin-top: 22px;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 22px;
  min-width: 0;
}

.detail-cover {
  --cover-emoji-size: clamp(70px, 9vw, 112px);
  overflow: hidden;
  padding: 0;
}

.cover-frame {
  position: relative;
  aspect-ratio: 16 / 8;
}

.cover-frame :deep(.cover-media) {
  position: absolute;
  inset: 0;
}

.detail-content {
  padding: 26px 30px 30px;
}

.block-title {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  margin: 0 0 14px;
  font-size: 20px;
  font-weight: 800;
  color: var(--tg-text);
}

.block-sub {
  margin: -6px 0 16px;
  font-size: 13px;
  color: var(--tg-text-muted);
}

.guide-content {
  font-size: 16px;
}

/* ------------------------------- 路线节点 ------------------------------- */
/* ------------------------------- 攻略相册 ------------------------------- */
.detail-gallery {
  padding: 24px 30px;
}

.gallery-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-top: 14px;
}

.gallery-item {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid rgba(15, 143, 230, 0.14);
  cursor: zoom-in;
}

.gallery-item :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.gallery-item:hover :deep(img) {
  transform: scale(1.05);
}

.detail-route {
  padding: 26px 30px 14px;
}

.route-timeline {
  margin-top: 8px;
  padding-left: 2px;
}

.route-timeline :deep(.el-timeline-item__timestamp) {
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 700;
  color: var(--tg-primary);
}

.route-timeline :deep(.el-timeline-item__tail) {
  border-left-color: #cfe8fb;
}

.route-node {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  padding: 2px 0 8px;
}

.route-node-photo {
  flex: 0 0 168px;
  width: 168px;
  height: 126px;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid rgba(15, 143, 230, 0.14);
  cursor: zoom-in;
}

.route-node-body {
  flex: 1;
  min-width: 0;
}

.route-node-head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 8px 12px;
}

.route-node-head h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  color: var(--tg-text);
}

.route-node-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.route-desc {
  margin: 8px 0 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--tg-text-secondary);
  white-space: pre-wrap;
}

.route-tips {
  margin-top: 10px;
  padding: 9px 12px;
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.7;
  color: #8a5a2b;
  background: #fff9ee;
}

.route-tips span {
  margin-right: 6px;
  font-weight: 700;
  color: #d99a1f;
}

/* ------------------------------- 标签 ------------------------------- */
.detail-tags-card {
  padding: 24px 30px;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.detail-tag-chip {
  padding: 5px 14px;
  font-size: 13px;
  transition: all 0.2s ease;
}

.detail-tag-chip:hover {
  color: #ffffff;
  background: var(--tg-primary);
}

/* ------------------------------- 侧边栏 ------------------------------- */
.detail-side {
  position: sticky;
  top: 88px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-self: start;
  min-width: 0;
}

.side-card {
  padding: 22px;
}

.side-title {
  margin: 0 0 14px;
  font-size: 17px;
  font-weight: 800;
  color: var(--tg-text);
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 11px;
  margin: 0;
}

.info-row {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  font-size: 14px;
}

.info-row dt {
  flex-shrink: 0;
  color: var(--tg-text-muted);
}

.info-row dd {
  margin: 0;
  font-weight: 500;
  text-align: right;
  color: var(--tg-text);
  word-break: break-word;
}

.favorite-btn {
  width: 100%;
  height: 46px;
  margin-top: 18px;
  border-radius: 12px;
  font-weight: 700;
}

.side-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.side-actions .el-button {
  flex: 1;
  margin-left: 0;
}

.side-note {
  padding: 16px 18px;
  background: linear-gradient(135deg, #e8f6ff, #fff9ee);
  border: 1px dashed rgba(15, 143, 230, 0.25);
}

.side-note p {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: var(--tg-text-secondary);
}

/* ------------------------------- 评论区 ------------------------------- */
.comments-card {
  padding: 26px 30px;
}

.comment-total {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 28px;
  margin-left: 8px;
  padding: 2px 9px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 700;
  color: var(--tg-primary);
  background: var(--tg-primary-soft);
}

.comment-form {
  margin-bottom: 18px;
  padding: 14px;
  border: 1px solid rgba(15, 143, 230, 0.08);
  border-radius: 14px;
  background: #f7fcff;
}

.reply-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
  font-size: 13px;
  color: var(--tg-text-secondary);
}

.reply-banner strong {
  color: var(--tg-primary);
}

.comment-form-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.comment-form-hint {
  font-size: 12px;
  color: var(--tg-text-muted);
}

.comment-login-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px 14px;
  margin-bottom: 18px;
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  color: var(--tg-text-secondary);
  background: #f7fcff;
}

.comment-list-wrap {
  min-height: 100px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
}

.comment-item + .comment-item {
  border-top: 1px solid rgba(15, 143, 230, 0.08);
}

.comment-item.is-reply {
  padding: 10px 0 0;
}

.comment-item.is-reply + .comment-item.is-reply {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed rgba(15, 143, 230, 0.12);
}

.comment-avatar {
  flex-shrink: 0;
  font-size: 14px;
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #0f8fe6, #5fb9f3);
}

.comment-item.is-reply .comment-avatar {
  font-size: 12px;
}

.comment-main {
  flex: 1;
  min-width: 0;
}

.comment-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px 8px;
}

.comment-nickname {
  font-size: 14px;
  font-weight: 700;
  color: var(--tg-text);
}

.comment-reply-to {
  font-size: 12px;
  color: var(--tg-text-muted);
}

.comment-time {
  margin-left: auto;
  font-size: 12px;
  color: var(--tg-text-muted);
}

.comment-content {
  margin: 6px 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--tg-text-secondary);
  white-space: pre-wrap;
  word-break: break-word;
}

.comment-ops {
  display: flex;
  align-items: center;
  gap: 14px;
}

.comment-replies {
  margin-top: 10px;
  padding: 4px 14px;
  border-radius: 12px;
  background: #f7fcff;
}

.comments-pagination {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}

/* ------------------------------- 响应式 ------------------------------- */
@media (max-width: 960px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .detail-side {
    position: static;
    order: -1;
  }
}

@media (max-width: 640px) {
  .detail-header,
  .detail-content,
  .detail-gallery,
  .detail-route,
  .detail-tags-card,
  .comments-card {
    padding: 18px 16px;
  }

  .gallery-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .route-node {
    flex-direction: column;
    gap: 10px;
  }

  .route-node-photo {
    flex: none;
    width: 100%;
    height: 180px;
  }

  .detail-side .side-card {
    padding: 18px 16px;
  }

  .detail-stats {
    width: 100%;
    margin-left: 0;
  }

  .detail-title {
    font-size: 25px;
  }

  .comment-time {
    margin-left: 0;
  }

  .comment-item {
    gap: 10px;
  }
}
</style>
