<template>
  <div class="home-page">
    <div class="tg-container">
      <!-- 欢迎横幅 + 搜索 -->
      <section class="hero">
        <div class="hero-content">
          <span class="hero-badge">🔔 欢迎来到任意门</span>
          <h1>推开任意门，<br /><em>去任何想去的地方</em></h1>
          <p class="hero-desc">从口袋里掏出下一次出发的灵感：真实攻略、路线规划，还有懂你的旅行推荐。</p>

          <div class="hero-search">
            <el-input
              v-model="keyword"
              class="hero-input"
              size="large"
              clearable
              placeholder="想去哪里？搜索目的地、攻略关键词…"
              @keyup.enter="goSearch()"
            >
              <template #prefix><span aria-hidden="true">🔍</span></template>
            </el-input>
            <el-button type="primary" size="large" class="hero-search-btn" @click="goSearch()">搜索攻略</el-button>
          </div>

          <div class="hero-shortcuts">
            <span>热门搜索：</span>
            <button
              v-for="word in hotKeywords"
              :key="word"
              type="button"
              class="hero-keyword"
              @click="goSearch(word)"
            >
              {{ word }}
            </button>
          </div>
        </div>

        <div class="hero-visual" aria-hidden="true">
          <div class="hero-halo"></div>
          <DoraMascot class="hero-dora" />
          <span class="hero-pin pin-a">🏔️</span>
          <span class="hero-pin pin-b">🏝️</span>
          <span class="hero-pin pin-c">🏯</span>
          <span class="hero-pin pin-d">🔔</span>
          <div class="hero-card hero-card-a">📍 杭州 · 西湖<br /><small>2 天 1 晚 · 舒适型</small></div>
          <div class="hero-card hero-card-b">🚪 任意门，带你出发！</div>
        </div>
      </section>

      <!-- 猜你喜欢 -->
      <section class="home-section">
        <div class="section-head">
          <div>
            <h2 class="section-title">✨ 猜你喜欢</h2>
            <p class="section-sub">{{ recommend.reason || '根据你的浏览与收藏，为你挑选值得一读的攻略' }}</p>
          </div>
          <router-link to="/guides" class="more-link">查看全部攻略 →</router-link>
        </div>

        <LoadingCards v-if="recLoading" :count="3" />
        <div v-else-if="recommend.items.length" class="tg-card-grid">
          <GuideCard v-for="item in recommend.items" :key="item.id" :guide="item" />
        </div>
        <el-empty
          v-else
          :image-size="90"
          :description="recError ? '推荐内容加载失败，请稍后再试' : '还没有推荐内容，去发现更多攻略吧'"
        >
          <el-button v-if="recError" @click="loadRecommend">重新加载</el-button>
          <el-button v-else type="primary" plain @click="router.push('/guides')">去逛逛攻略</el-button>
        </el-empty>
      </section>

      <!-- 热门攻略 -->
      <section class="home-section">
        <div class="section-head">
          <div>
            <h2 class="section-title">🔥 热门攻略</h2>
            <p class="section-sub">大家都在看的高人气旅行故事</p>
          </div>
          <router-link :to="{ path: '/guides', query: { sort: 'hot' } }" class="more-link">更多热门攻略 →</router-link>
        </div>

        <LoadingCards v-if="hotLoading" :count="3" />
        <div v-else-if="hotGuides.length" class="tg-card-grid">
          <GuideCard v-for="item in hotGuides" :key="item.id" :guide="item" />
        </div>
        <el-empty
          v-else
          :image-size="90"
          :description="hotError ? '热门攻略加载失败，请稍后再试' : '暂时还没有热门攻略'"
        >
          <el-button v-if="hotError" @click="loadHotGuides">重新加载</el-button>
          <el-button v-else type="primary" plain @click="router.push('/guide/new')">成为第一个分享的人</el-button>
        </el-empty>
      </section>

      <!-- 热门景区 -->
      <section class="home-section">
        <div class="section-head">
          <div>
            <h2 class="section-title">🏞️ 热门景区</h2>
            <p class="section-sub">山河湖海，总有一处让你心动</p>
          </div>
          <router-link to="/scenic" class="more-link">探索全部景区 →</router-link>
        </div>

        <LoadingCards v-if="scenicLoading" :count="3" />
        <div v-else-if="hotScenics.length" class="tg-card-grid">
          <ScenicCard
            v-for="item in hotScenics"
            :key="item.id"
            :scenic="item"
            :category-name="categoryNameOf(item)"
          />
        </div>
        <el-empty
          v-else
          :image-size="90"
          :description="scenicError ? '热门景区加载失败，请稍后再试' : '景区信息正在整理中，敬请期待'"
        >
          <el-button v-if="scenicError" @click="loadHotScenics">重新加载</el-button>
        </el-empty>
      </section>

      <!-- 分类 / 标签快捷入口 -->
      <section class="home-section">
        <div class="section-head">
          <div>
            <h2 class="section-title">🔔 按兴趣出发</h2>
            <p class="section-sub">从地域、类型、人群或季节，找到属于你的旅程</p>
          </div>
          <router-link to="/guides" class="more-link">全部攻略 →</router-link>
        </div>

        <div v-loading="taxLoading" class="taxonomy-card tg-card">
          <template v-if="categoryGroups.length || tags.length">
            <div v-for="group in categoryGroups" :key="group.type" class="tax-row">
              <div class="tax-label"><span aria-hidden="true">{{ group.emoji }}</span>{{ group.label }}</div>
              <div class="tax-items">
                <router-link
                  v-for="cat in group.items"
                  :key="cat.id"
                  :to="{ path: '/guides', query: { categoryId: cat.id } }"
                  class="tax-chip"
                >
                  {{ cat.name }}
                </router-link>
              </div>
            </div>

            <div v-if="tags.length" class="tax-row">
              <div class="tax-label"><span aria-hidden="true">🏷️</span>特点标签</div>
              <div class="tax-items">
                <router-link
                  v-for="tag in tags"
                  :key="tag.id"
                  :to="{ path: '/guides', query: { tagId: tag.id } }"
                  class="tax-chip is-tag"
                >
                  # {{ tag.name }}
                </router-link>
              </div>
            </div>
          </template>
          <el-empty v-else-if="!taxLoading" :image-size="76" description="分类与标签正在整理中，敬请期待" />
        </div>
      </section>

      <!-- 发布引导 -->
      <section class="home-cta">
        <div>
          <h2>你的下一段旅程，也值得被记录 ✈️</h2>
          <p>把路线、花费和心得写下来，帮助更多正在计划出发的人。</p>
        </div>
        <el-button type="primary" size="large" round @click="router.push('/guide/new')">✍️ 发布我的攻略</el-button>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import GuideCard from '@/components/GuideCard.vue'
import ScenicCard from '@/components/ScenicCard.vue'
import LoadingCards from '@/components/LoadingCards.vue'
import DoraMascot from '@/components/DoraMascot.vue'
import { getHotGuides, getRecommendGuides } from '@/api/recommend'
import { getScenicList } from '@/api/scenic'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import { categoryTypeMap } from '@/utils/enums'
import { normalizePage, normalizeRecommend, toArray } from '@/utils/format'

const router = useRouter()
const keyword = ref('')
const hotKeywords = ['杭州', '成都', '海岛', '亲子', '周末游']

function goSearch(word) {
  const kw = (typeof word === 'string' ? word : keyword.value || '').trim()
  router.push({ path: '/guides', query: kw ? { keyword: kw } : {} })
}

/* ------------------------- 猜你喜欢（个性化推荐） ------------------------- */
const recommend = reactive({ strategy: '', reason: '', items: [] })
const recLoading = ref(true)
const recError = ref(false)

async function loadRecommend() {
  recLoading.value = true
  recError.value = false
  try {
    const data = normalizeRecommend(await getRecommendGuides(6))
    recommend.strategy = data.strategy
    recommend.reason = data.reason
    recommend.items = data.items.slice(0, 6)
  } catch (e) {
    recError.value = true
    recommend.strategy = ''
    recommend.reason = ''
    recommend.items = []
  } finally {
    recLoading.value = false
  }
}

/* ------------------------------- 热门攻略 ------------------------------- */
const hotGuides = ref([])
const hotLoading = ref(true)
const hotError = ref(false)

async function loadHotGuides() {
  hotLoading.value = true
  hotError.value = false
  try {
    const data = normalizeRecommend(await getHotGuides(6))
    hotGuides.value = data.items.slice(0, 6)
  } catch (e) {
    hotError.value = true
    hotGuides.value = []
  } finally {
    hotLoading.value = false
  }
}

/* ------------------------------- 热门景区 ------------------------------- */
const scenicList = ref([])
const scenicLoading = ref(true)
const scenicError = ref(false)

// 契约中景区列表没有热度排序参数：取一页数据后按浏览量在本地排序
const hotScenics = computed(() =>
  [...scenicList.value].sort((a, b) => Number(b.views || 0) - Number(a.views || 0)).slice(0, 6)
)

async function loadHotScenics() {
  scenicLoading.value = true
  scenicError.value = false
  try {
    const data = await getScenicList({ page: 1, size: 12 })
    scenicList.value = normalizePage(data, { page: 1, size: 12 }).records
  } catch (e) {
    scenicError.value = true
    scenicList.value = []
  } finally {
    scenicLoading.value = false
  }
}

/* --------------------------- 分类 / 标签快捷入口 --------------------------- */
const categories = ref([])
const tags = ref([])
const taxLoading = ref(true)

const CATEGORY_ORDER = ['REGION', 'SCENIC_TYPE', 'AUDIENCE', 'SEASON']
const CATEGORY_EMOJI = { REGION: '📍', SCENIC_TYPE: '🏞️', AUDIENCE: '👨‍👩‍👧‍👦', SEASON: '🍂' }

const categoryGroups = computed(() =>
  CATEGORY_ORDER.map((type) => ({
    type,
    label: categoryTypeMap[type] || type,
    emoji: CATEGORY_EMOJI[type] || '📌',
    items: categories.value.filter((c) => c.type === type && Number(c.status ?? 1) !== 0)
  })).filter((group) => group.items.length > 0)
)

const categoryMap = computed(() => {
  const map = {}
  categories.value.forEach((c) => {
    map[String(c.id)] = c.name
  })
  return map
})

function categoryNameOf(item) {
  if (!item) return ''
  return item.categoryName || categoryMap.value[String(item.categoryId)] || ''
}

async function loadTaxonomy() {
  taxLoading.value = true
  const results = await Promise.allSettled([getCategoryList(), getTagList()])
  categories.value = results[0].status === 'fulfilled' ? toArray(results[0].value) : []
  tags.value = results[1].status === 'fulfilled' ? toArray(results[1].value) : []
  taxLoading.value = false
}

onMounted(() => {
  loadRecommend()
  loadHotGuides()
  loadHotScenics()
  loadTaxonomy()
})
</script>

<style scoped>
.home-page {
  padding-bottom: 8px;
}

/* -------------------------------- Hero -------------------------------- */
.hero {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1.18fr) minmax(0, 0.82fr);
  gap: 20px;
  margin-top: 4px;
  padding: clamp(30px, 5vw, 58px) clamp(24px, 5vw, 60px);
  overflow: hidden;
  color: #ffffff;
  border-radius: 28px;
  background:
    radial-gradient(circle at 88% 12%, rgba(255, 218, 130, 0.35), transparent 34%),
    radial-gradient(circle at 8% 96%, rgba(120, 212, 255, 0.25), transparent 38%),
    linear-gradient(120deg, #0a6fc4 0%, #1b9df0 46%, #4ec3ff 100%);
  box-shadow: 0 24px 50px rgba(15, 80, 140, 0.2);
}

.hero::before {
  content: "";
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255, 255, 255, 0.14) 1px, transparent 1px);
  background-size: 22px 22px;
  opacity: 0.28;
  pointer-events: none;
}

.hero-content {
  position: relative;
  z-index: 2;
  min-width: 0;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 16px;
  padding: 5px 14px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.92);
  background: rgba(255, 255, 255, 0.14);
  backdrop-filter: blur(4px);
}

.hero h1 {
  margin: 0 0 14px;
  font-size: clamp(32px, 4.4vw, 52px);
  font-weight: 800;
  line-height: 1.22;
  letter-spacing: 1px;
  color: #ffffff;
}

.hero h1 em {
  font-style: normal;
  color: #ffe08a;
}

.hero-desc {
  max-width: 520px;
  margin: 0 0 24px;
  font-size: 15px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.84);
}

.hero-search {
  display: flex;
  align-items: center;
  gap: 10px;
  max-width: 580px;
  padding: 8px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.97);
  box-shadow: 0 16px 34px rgba(6, 40, 70, 0.25);
}

.hero-input {
  flex: 1;
  min-width: 0;
}

.hero-search :deep(.el-input__wrapper) {
  padding-left: 8px;
  background: transparent;
  box-shadow: none;
}

.hero-search :deep(.el-input__inner) {
  height: 40px;
  font-size: 15px;
  color: var(--tg-text);
}

.hero-search-btn {
  flex-shrink: 0;
  margin-left: 0;
  padding: 0 22px;
  font-weight: 700;
}

.hero-shortcuts {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 16px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.72);
}

.hero-keyword {
  padding: 4px 12px;
  border: 0;
  border-radius: 999px;
  font-size: 13px;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.14);
  cursor: pointer;
  transition: background 0.2s ease;
}

.hero-keyword:hover {
  background: rgba(255, 255, 255, 0.28);
}

.hero-visual {
  position: relative;
  z-index: 1;
  min-height: 300px;
}

.hero-halo {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 300px;
  max-width: 100%;
  aspect-ratio: 1;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  background: radial-gradient(circle, rgba(255, 255, 255, 0.16), transparent 66%);
}

.hero-dora {
  position: absolute;
  top: 12%;
  right: 14%;
  width: clamp(150px, 15vw, 190px);
  filter: drop-shadow(0 20px 26px rgba(0, 40, 70, 0.28));
  animation: tg-hero-float 6s ease-in-out infinite;
}

.hero-pin {
  position: absolute;
  display: grid;
  place-items: center;
  width: 50px;
  height: 50px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 16px;
  font-size: 24px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(6px);
  animation: tg-hero-float 6s ease-in-out infinite;
}

.pin-a {
  top: 0;
  left: 4%;
}

.pin-b {
  top: 16%;
  right: 0;
  animation-delay: 0.8s;
}

.pin-c {
  right: 2%;
  bottom: 8%;
  animation-delay: 1.4s;
}

.pin-d {
  bottom: 32%;
  left: 0;
  animation-delay: 0.4s;
}

.hero-card {
  position: absolute;
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 13px;
  line-height: 1.65;
  color: #123c5a;
  background: rgba(255, 255, 255, 0.93);
  box-shadow: 0 14px 28px rgba(2, 40, 70, 0.22);
}

.hero-card small {
  font-size: 11px;
  color: var(--tg-text-muted);
}

.hero-card-a {
  bottom: 12%;
  left: 4%;
}

.hero-card-b {
  top: 4%;
  right: 18%;
}

@keyframes tg-hero-float {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-9px);
  }
}

/* ------------------------------ 通用分区 ------------------------------ */
.home-section {
  margin-top: clamp(34px, 5vw, 52px);
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 14px;
  margin-bottom: 18px;
}

.section-title {
  margin: 0 0 6px;
  font-size: clamp(21px, 2.4vw, 26px);
  font-weight: 800;
  letter-spacing: 0.5px;
  color: var(--tg-text);
}

.section-sub {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: var(--tg-text-secondary);
}

.more-link {
  font-size: 14px;
  font-weight: 600;
  color: var(--tg-primary);
  white-space: nowrap;
}

.more-link:hover {
  text-decoration: underline;
}

/* ---------------------------- 分类 / 标签入口 ---------------------------- */
.taxonomy-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 120px;
  padding: 22px 26px;
}

.tax-row {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.tax-row + .tax-row {
  padding-top: 16px;
  border-top: 1px dashed rgba(15, 143, 230, 0.15);
}

.tax-label {
  display: flex;
  flex: 0 0 130px;
  align-items: center;
  gap: 6px;
  padding-top: 5px;
  font-size: 14px;
  font-weight: 700;
  color: var(--tg-text);
}

.tax-items {
  display: flex;
  flex: 1;
  flex-wrap: wrap;
  gap: 8px;
  min-width: 0;
}

.tax-chip {
  display: inline-flex;
  align-items: center;
  padding: 5px 13px;
  border-radius: 999px;
  font-size: 13px;
  color: #0b74c4;
  background: var(--tg-primary-soft);
  transition: all 0.2s ease;
}

.tax-chip:hover {
  color: #ffffff;
  background: var(--tg-primary);
  transform: translateY(-1px);
}

.tax-chip.is-tag {
  color: #c02a3a;
  background: #fff7e0;
}

.tax-chip.is-tag:hover {
  color: #ffffff;
  background: var(--tg-accent);
}

/* ------------------------------- 底部 CTA ------------------------------- */
.home-cta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: clamp(36px, 5vw, 56px);
  padding: clamp(24px, 3.4vw, 36px) clamp(22px, 3.6vw, 42px);
  border: 1px solid rgba(230, 57, 70, 0.16);
  border-radius: 24px;
  background: linear-gradient(115deg, #ffe9ec 0%, #fffbf5 45%, #e8f6ff 100%);
}

.home-cta h2 {
  margin: 0 0 8px;
  font-size: clamp(20px, 2.4vw, 26px);
  font-weight: 800;
  color: var(--tg-text);
}

.home-cta p {
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--tg-text-secondary);
}

/* -------------------------------- 响应式 -------------------------------- */
@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
  }

  .hero-visual {
    display: none;
  }
}

@media (max-width: 640px) {
  .hero {
    padding: 28px 20px;
    border-radius: 22px;
  }

  .hero-desc {
    font-size: 14px;
    margin-bottom: 18px;
  }

  .hero-search {
    gap: 6px;
    padding: 6px;
    border-radius: 14px;
  }

  .hero-search-btn {
    padding: 0 14px;
    font-size: 14px;
  }

  .hero-search :deep(.el-input__inner) {
    font-size: 14px;
  }

  .taxonomy-card {
    padding: 18px 16px;
  }

  .tax-row {
    flex-direction: column;
    gap: 8px;
  }

  .tax-label {
    flex-basis: auto;
    padding-top: 0;
  }
}

@media (max-width: 420px) {
  .hero h1 {
    font-size: 28px;
  }

  .hero-search-btn {
    padding: 0 11px;
  }
}
</style>
