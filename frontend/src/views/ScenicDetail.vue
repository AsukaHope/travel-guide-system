<template>
  <div class="scenic-detail-page">
    <div class="tg-container">
      <el-breadcrumb separator="/" class="tg-breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/scenic' }">景区</el-breadcrumb-item>
        <el-breadcrumb-item>{{ shortName }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div v-if="loading" class="tg-loading-card tg-card">
        <el-skeleton :rows="8" animated />
      </div>

      <div v-else-if="loadError" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">🏞️</div>
        <h3>景区信息走丢了</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadScenic">重新加载</el-button>
          <el-button @click="router.push('/scenic')">返回景区列表</el-button>
        </div>
      </div>

      <template v-else-if="scenic">
        <section class="scenic-hero tg-card">
          <div class="scenic-cover">
            <CoverImage
              :image="scenic.coverImage || ''"
              :alt="scenic.name || '景区封面'"
              :seed="scenic.name || scenic.region || '景区'"
            />
          </div>

          <div class="scenic-hero-info">
            <div class="scenic-chips">
              <span v-if="scenic.categoryName" class="tg-chip">🗂️ {{ scenic.categoryName }}</span>
              <span v-if="scenic.region" class="tg-chip is-warm">📍 {{ scenic.region }}</span>
              <span v-if="Number(scenic.status) === 0" class="tg-chip is-plain">暂未上架展示</span>
            </div>

            <h1 class="scenic-title">{{ scenic.name || '未命名景区' }}</h1>
            <p class="scenic-intro">{{ scenic.summary || '这个景区还没有详细介绍，期待你亲自去发现它的美。' }}</p>

            <div v-if="tags.length" class="scenic-tag-list">
              <span v-for="tag in tags" :key="tag.id ?? tag.name" class="tg-chip is-plain"># {{ tag.name }}</span>
            </div>

            <div class="scenic-hero-foot">
              <span class="scenic-views">👁 {{ scenic.views ?? 0 }} 次浏览</span>
              <el-button type="primary" round @click="goWriteGuide">✍️ 写一篇这里的攻略</el-button>
            </div>
          </div>
        </section>

        <div class="info-grid">
          <section v-for="item in infoCards" :key="item.key" class="info-card tg-card">
            <div class="info-icon" :style="{ background: item.bg }" aria-hidden="true">{{ item.icon }}</div>
            <div class="info-body">
              <h2>{{ item.label }}</h2>
              <p :class="{ 'is-empty': !item.value }">{{ item.value || '暂未提供，请以景区现场公告为准。' }}</p>
            </div>
          </section>
        </div>

        <section v-if="galleryImages.length" class="scenic-gallery tg-card">
          <h2 class="scenic-gallery-title">📷 景区相册</h2>
          <p class="scenic-gallery-sub">共 {{ galleryImages.length }} 张 · 点击图片可查看大图</p>
          <div class="scenic-gallery-grid">
            <el-image
              v-for="(img, index) in galleryImages"
              :key="img + index"
              :src="img"
              :preview-src-list="galleryImages"
              :initial-index="index"
              fit="cover"
              class="scenic-gallery-item"
              preview-teleported
              lazy
            />
          </div>
        </section>

        <section v-if="relatedGuides.length" class="related-section">
          <div class="section-head">
            <h2 class="section-title">📖 关于这里的攻略</h2>
            <router-link
              :to="{ path: '/guides', query: { scenicSpotId: scenic.id, scenicSpotName: scenic.name } }"
              class="more-link"
            >
              查看全部攻略 →
            </router-link>
          </div>
          <div class="tg-card-grid">
            <GuideCard v-for="item in relatedGuides" :key="item.id" :guide="item" />
          </div>
        </section>

        <div class="back-row">
          <el-button round @click="router.push('/scenic')">← 返回景区列表</el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CoverImage from '@/components/CoverImage.vue'
import GuideCard from '@/components/GuideCard.vue'
import { getScenicDetail } from '@/api/scenic'
import { getGuideList } from '@/api/guide'
import { normalizePage } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const scenic = ref(null)
const loading = ref(true)
const loadError = ref('')
const relatedGuides = ref([])
let detailRequestSeq = 0

const tags = computed(() => (scenic.value && Array.isArray(scenic.value.tags) ? scenic.value.tags : []))

const galleryImages = computed(() => {
  const imgs = scenic.value && Array.isArray(scenic.value.images) ? scenic.value.images : []
  return imgs.filter(Boolean)
})

const shortName = computed(() => {
  const name = (scenic.value && scenic.value.name) || ''
  if (!name) return '景区详情'
  return name.length > 16 ? `${name.slice(0, 16)}…` : name
})

const infoCards = computed(() => {
  const s = scenic.value || {}
  return [
    {
      key: 'openTime',
      label: '开放时间',
      icon: '🕒',
      value: String(s.openTime || '').trim(),
      bg: 'linear-gradient(135deg, #dff2ff, #c7e9ff)'
    },
    {
      key: 'ticketInfo',
      label: '门票信息',
      icon: '🎫',
      value: String(s.ticketInfo || '').trim(),
      bg: 'linear-gradient(135deg, #fff4e6, #ffe5c7)'
    },
    {
      key: 'traffic',
      label: '交通方式',
      icon: '🚌',
      value: String(s.traffic || '').trim(),
      bg: 'linear-gradient(135deg, #e6f4ff, #d0e6ff)'
    },
    {
      key: 'tips',
      label: '游玩注意事项',
      icon: '💡',
      value: String(s.tips || '').trim(),
      bg: 'linear-gradient(135deg, #ffe9ec, #ffdbe0)'
    }
  ]
})

async function loadRelated(id, seq) {
  if (!id) return
  try {
    const data = await getGuideList({ scenicSpotId: id, page: 1, size: 3 })
    if (seq !== detailRequestSeq) return
    relatedGuides.value = normalizePage(data, { page: 1, size: 3 }).records
  } catch (e) {
    if (seq !== detailRequestSeq) return
    relatedGuides.value = []
  }
}

async function loadScenic() {
  const id = route.params.id
  if (!id) return
  const seq = ++detailRequestSeq
  loading.value = true
  loadError.value = ''
  scenic.value = null
  relatedGuides.value = []
  try {
    const data = await getScenicDetail(id)
    if (seq !== detailRequestSeq) return
    if (!data) throw new Error('未找到该景区')
    scenic.value = data
    document.title = `${data.name || '景区详情'} · 任意门`
    loadRelated(id, seq)
  } catch (e) {
    if (seq !== detailRequestSeq) return
    scenic.value = null
    loadError.value = (e && e.message) || '景区信息加载失败，请稍后重试'
  } finally {
    if (seq === detailRequestSeq) loading.value = false
  }
}

function goWriteGuide() {
  if (!scenic.value) return
  const query = { scenicSpotId: scenic.value.id }
  const dest = scenic.value.region || scenic.value.name
  if (dest) query.destination = dest
  if (scenic.value.name) query.scenicSpotName = scenic.value.name
  router.push({ path: '/guide/new', query })
}

onMounted(loadScenic)

onBeforeUnmount(() => {
  detailRequestSeq += 1
})

watch(
  () => route.params.id,
  (val, oldVal) => {
    if (val && val !== oldVal) loadScenic()
  }
)
</script>

<style scoped>
.scenic-hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.05fr);
  gap: 0;
  margin-bottom: 22px;
  padding: 0;
  overflow: hidden;
  border-radius: 22px;
}

.scenic-cover {
  --cover-emoji-size: clamp(70px, 9vw, 112px);
  position: relative;
  min-height: 360px;
  overflow: hidden;
  background: #e6f4ff;
}

.scenic-cover :deep(.cover-media) {
  position: absolute;
  inset: 0;
}

.scenic-hero-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
  padding: clamp(24px, 3.2vw, 40px);
}

.scenic-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.scenic-title {
  margin: 0 0 12px;
  font-size: clamp(26px, 3.6vw, 40px);
  font-weight: 800;
  line-height: 1.25;
  letter-spacing: 0.5px;
  color: var(--tg-text);
}

.scenic-intro {
  margin: 0 0 16px;
  font-size: 15px;
  line-height: 1.9;
  color: var(--tg-text-secondary);
  white-space: pre-wrap;
}

.scenic-tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.scenic-hero-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: auto;
  padding-top: 14px;
}

.scenic-views {
  font-size: 13px;
  color: var(--tg-text-muted);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.info-card {
  display: flex;
  gap: 14px;
  align-items: flex-start;
  padding: 22px;
}

.info-icon {
  display: grid;
  flex-shrink: 0;
  place-items: center;
  width: 46px;
  height: 46px;
  border-radius: 14px;
  font-size: 22px;
}

.info-body {
  min-width: 0;
}

.info-body h2 {
  margin: 2px 0 6px;
  font-size: 16px;
  font-weight: 800;
  color: var(--tg-text);
}

.info-body p {
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--tg-text-secondary);
  white-space: pre-wrap;
  word-break: break-word;
}

.info-body p.is-empty {
  color: var(--tg-text-muted);
}

.related-section {
  margin-top: 36px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

.section-title {
  margin: 0;
  font-size: 21px;
  font-weight: 800;
  color: var(--tg-text);
}

.more-link {
  font-size: 14px;
  font-weight: 600;
  color: var(--tg-primary);
}

.more-link:hover {
  text-decoration: underline;
}

.back-row {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 860px) {
  .scenic-hero {
    grid-template-columns: 1fr;
  }

  .scenic-cover {
    min-height: 0;
    aspect-ratio: 16 / 9;
  }
}

@media (max-width: 760px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .info-card {
    padding: 16px;
  }

  .scenic-hero-info {
    padding: 20px 16px 22px;
  }
}

/* ------------------------------- 景区相册 ------------------------------- */
.scenic-gallery {
  margin-top: 22px;
  padding: 24px 28px;
}

.scenic-gallery-title {
  margin: 0 0 4px;
  font-size: 20px;
  font-weight: 800;
  color: var(--tg-text);
}

.scenic-gallery-sub {
  margin: 0;
  font-size: 13px;
  color: var(--tg-text-secondary);
}

.scenic-gallery-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-top: 14px;
}

.scenic-gallery-item {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid rgba(15, 143, 230, 0.14);
  cursor: zoom-in;
}

.scenic-gallery-item :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.scenic-gallery-item:hover :deep(img) {
  transform: scale(1.05);
}

@media (max-width: 640px) {
  .scenic-gallery {
    padding: 18px 16px;
  }

  .scenic-gallery-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
