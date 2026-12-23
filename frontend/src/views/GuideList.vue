<template>
  <div class="guide-list-page">
    <div class="tg-container">
      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">📖 攻略社区</p>
          <h1>发现值得出发的旅行攻略</h1>
          <p class="banner-desc">从真实的游记与路线中，找到属于你的下一段旅程。</p>
        </div>
        <el-button type="primary" round size="large" @click="router.push('/guide/new')">✍️ 写攻略</el-button>
      </section>

      <section class="filter-card tg-card">
        <div class="filter-main">
          <el-input
            v-model="filters.keyword"
            class="filter-keyword"
            size="large"
            clearable
            placeholder="搜索标题、摘要、关键词"
            @keyup.enter="handleSearch"
          >
            <template #prefix><span aria-hidden="true">🔍</span></template>
          </el-input>
          <el-input
            v-model="filters.destination"
            class="filter-destination"
            size="large"
            clearable
            placeholder="目的地，如：杭州"
            @keyup.enter="handleSearch"
          >
            <template #prefix><span aria-hidden="true">📍</span></template>
          </el-input>
          <el-button type="primary" size="large" @click="handleSearch">搜索</el-button>
          <el-button size="large" @click="handleReset">重置</el-button>
        </div>

        <div class="filter-row">
          <div class="filter-item">
            <span class="filter-label">景区分类</span>
            <el-select
              v-model="filters.categoryId"
              placeholder="全部分类"
              clearable
              filterable
              @change="handleSearch"
            >
              <el-option-group
                v-for="group in categoryGroups"
                :key="group.type"
                :label="group.label"
              >
                <el-option
                  v-for="cat in group.items"
                  :key="cat.id"
                  :label="cat.name"
                  :value="Number(cat.id)"
                />
              </el-option-group>
            </el-select>
          </div>

          <div class="filter-item">
            <span class="filter-label">标签</span>
            <el-select
              v-model="filters.tagId"
              placeholder="全部标签"
              clearable
              filterable
              @change="handleSearch"
            >
              <el-option
                v-for="opt in tagOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </div>

          <div class="filter-item">
            <span class="filter-label">价位</span>
            <el-select v-model="filters.budgetLevel" placeholder="全部价位" clearable @change="handleSearch">
              <el-option
                v-for="opt in budgetLevelOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </div>

          <div class="filter-item">
            <span class="filter-label">时间段</span>
            <el-select v-model="filters.timeType" placeholder="全部时间段" clearable @change="handleSearch">
              <el-option
                v-for="opt in timeTypeOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </div>

          <div class="filter-item">
            <span class="filter-label">季节</span>
            <el-select v-model="filters.season" placeholder="全部季节" clearable @change="handleSearch">
              <el-option
                v-for="opt in seasonOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </div>

          <div class="filter-item">
            <span class="filter-label">出行类型</span>
            <el-select v-model="filters.travelType" placeholder="全部类型" clearable @change="handleSearch">
              <el-option
                v-for="opt in travelTypeOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </div>

          <div class="filter-item">
            <span class="filter-label">排序</span>
            <el-select v-model="filters.sort" placeholder="排序方式" @change="handleSearch">
              <el-option
                v-for="opt in sortOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </div>
        </div>
      </section>

      <div v-if="filters.scenicSpotId" class="active-scenic">
        <span>🏞️ 只看「{{ filters.scenicSpotName || `景区 #${filters.scenicSpotId}` }}」相关的攻略</span>
        <button type="button" class="link-btn" @click="removeScenicFilter">清除筛选</button>
      </div>

      <div class="tg-list-bar">
        <span class="tg-count">共找到 <strong>{{ total }}</strong> 篇攻略</span>
      </div>

      <LoadingCards v-if="loading && !guides.length" :count="6" />

      <div v-else-if="loadError" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">🧭</div>
        <h3>攻略加载失败</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadList">重新加载</el-button>
          <el-button @click="handleReset">清空筛选条件</el-button>
        </div>
      </div>

      <div v-else-if="!guides.length" class="tg-card empty-wrap">
        <el-empty description="没有找到符合条件的攻略，换个关键词试试吧">
          <el-button type="primary" @click="handleReset">清空筛选条件</el-button>
          <el-button @click="router.push('/guide/new')">发布一篇攻略</el-button>
        </el-empty>
      </div>

      <div v-else v-loading="loading" class="tg-card-grid">
        <GuideCard v-for="item in guides" :key="item.id" :guide="item" />
      </div>

      <div v-if="!loading && !loadError && total > 0" class="tg-pagination">
        <el-pagination
          background
          layout="prev, pager, next, jumper"
          :pager-count="5"
          :total="total"
          :page-size="PAGE_SIZE"
          :current-page="currentPage"
          hide-on-single-page
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import GuideCard from '@/components/GuideCard.vue'
import LoadingCards from '@/components/LoadingCards.vue'
import { getGuideList } from '@/api/guide'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import {
  budgetLevelOptions,
  categoryTypeMap,
  seasonOptions,
  timeTypeOptions,
  travelTypeOptions
} from '@/utils/enums'
import { normalizePage, toArray, toId } from '@/utils/format'
import { cleanParams } from '@/utils/params'

const route = useRoute()
const router = useRouter()

const PAGE_SIZE = 12
const SORT_VALUES = ['latest', 'hot', 'favorites']
const CATEGORY_ORDER = ['REGION', 'SCENIC_TYPE', 'AUDIENCE', 'SEASON']

const sortOptions = [
  { label: '最新发布', value: 'latest' },
  { label: '最热浏览', value: 'hot' },
  { label: '收藏最多', value: 'favorites' }
]

function firstValue(value) {
  return Array.isArray(value) ? value[0] : value
}

function textValue(value) {
  const v = firstValue(value)
  return v === null || v === undefined ? '' : String(v)
}

function defaultFilters() {
  return {
    keyword: '',
    destination: '',
    categoryId: null,
    tagId: null,
    budgetLevel: '',
    timeType: '',
    season: '',
    travelType: '',
    sort: 'latest',
    scenicSpotId: null,
    scenicSpotName: ''
  }
}

/** URL 查询参数 → 表单筛选状态（筛选条件以 URL 为准，便于分享与返回） */
function readQuery() {
  const q = route.query
  const sort = textValue(q.sort)
  return {
    keyword: textValue(q.keyword).trim(),
    destination: textValue(q.destination).trim(),
    categoryId: toId(firstValue(q.categoryId)),
    tagId: toId(firstValue(q.tagId)),
    budgetLevel: textValue(q.budgetLevel),
    timeType: textValue(q.timeType),
    season: textValue(q.season),
    travelType: textValue(q.travelType),
    sort: SORT_VALUES.includes(sort) ? sort : 'latest',
    scenicSpotId: toId(firstValue(q.scenicSpotId)),
    scenicSpotName: textValue(q.scenicSpotName).trim()
  }
}

const filters = reactive(defaultFilters())
const guides = ref([])
const total = ref(0)
const currentPage = ref(1)
const loading = ref(false)
const loadError = ref('')

/** 表单筛选状态 → URL 查询参数 */
function buildQuery(page = 1) {
  const query = {}
  if (filters.keyword) query.keyword = filters.keyword
  if (filters.destination) query.destination = filters.destination
  if (filters.categoryId !== null && filters.categoryId !== undefined) query.categoryId = String(filters.categoryId)
  if (filters.tagId !== null && filters.tagId !== undefined) query.tagId = String(filters.tagId)
  if (filters.budgetLevel) query.budgetLevel = filters.budgetLevel
  if (filters.timeType) query.timeType = filters.timeType
  if (filters.season) query.season = filters.season
  if (filters.travelType) query.travelType = filters.travelType
  if (filters.sort && filters.sort !== 'latest') query.sort = filters.sort
  if (filters.scenicSpotId !== null && filters.scenicSpotId !== undefined) {
    query.scenicSpotId = String(filters.scenicSpotId)
    if (filters.scenicSpotName) query.scenicSpotName = filters.scenicSpotName
  }
  if (page > 1) query.page = String(page)
  return query
}

let listRequestSeq = 0

async function loadList() {
  const seq = ++listRequestSeq
  loading.value = true
  loadError.value = ''
  try {
    const page = Math.max(1, parseInt(textValue(route.query.page), 10) || 1)
    const { scenicSpotName, ...apiFilters } = readQuery()
    const data = await getGuideList(cleanParams({ ...apiFilters, page, size: PAGE_SIZE }))
    if (seq !== listRequestSeq) return
    const paged = normalizePage(data, { page, size: PAGE_SIZE })
    guides.value = paged.records
    total.value = paged.total
    currentPage.value = paged.page || page
  } catch (e) {
    if (seq !== listRequestSeq) return
    guides.value = []
    total.value = 0
    currentPage.value = 1
    loadError.value = (e && e.message) || '攻略列表加载失败，请稍后重试'
  } finally {
    if (seq === listRequestSeq) loading.value = false
  }
}

watch(
  () => route.query,
  async () => {
    Object.assign(filters, readQuery())
    await loadList()
  },
  { immediate: true }
)

async function handleSearch() {
  filters.keyword = String(filters.keyword || '').trim()
  filters.destination = String(filters.destination || '').trim()
  const failure = await router.push({ path: '/guides', query: buildQuery(1) })
  // 查询条件没有变化时 router.push 会返回 NavigationFailure，此时手动刷新
  if (failure) await loadList()
}

function handleReset() {
  Object.assign(filters, defaultFilters())
  handleSearch()
}

async function handlePageChange(page) {
  const failure = await router.push({ path: '/guides', query: buildQuery(page) })
  if (failure) await loadList()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function removeScenicFilter() {
  filters.scenicSpotId = null
  filters.scenicSpotName = ''
  handleSearch()
}

/* --------------------------- 分类 / 标签筛选项 --------------------------- */
const categories = ref([])
const tags = ref([])

const categoryGroups = computed(() =>
  CATEGORY_ORDER.map((type) => ({
    type,
    label: categoryTypeMap[type] || type,
    items: categories.value.filter((c) => c.type === type && Number(c.status ?? 1) !== 0)
  })).filter((group) => group.items.length > 0)
)

const tagOptions = computed(() =>
  tags.value
    .filter((t) => Number(t.status ?? 1) !== 0)
    .map((t) => ({ value: Number(t.id), label: t.name }))
    .filter((opt) => Number.isFinite(opt.value))
)

async function loadTaxonomy() {
  const results = await Promise.allSettled([getCategoryList(), getTagList()])
  categories.value = results[0].status === 'fulfilled' ? toArray(results[0].value) : []
  tags.value = results[1].status === 'fulfilled' ? toArray(results[1].value) : []
}

onMounted(loadTaxonomy)
</script>

<style scoped>
.filter-card {
  padding: 20px 22px;
  margin-bottom: 4px;
}

.filter-main {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.filter-keyword {
  flex: 1 1 280px;
  max-width: 400px;
}

.filter-destination {
  flex: 0 1 220px;
}

.filter-main .el-button {
  margin-left: 0;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px 20px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed rgba(22, 160, 133, 0.16);
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.filter-label {
  flex-shrink: 0;
  font-size: 13px;
  color: var(--tg-text-secondary);
  white-space: nowrap;
}

.filter-row .el-select {
  width: 168px;
}

.active-scenic {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 14px;
  padding: 8px 14px;
  border-radius: 10px;
  font-size: 13px;
  color: #8a5a2b;
  background: #fff7ee;
  border: 1px dashed rgba(255, 138, 76, 0.28);
}

.empty-wrap {
  padding: 8px 10px 26px;
}

@media (max-width: 640px) {
  .filter-card {
    padding: 16px 14px;
  }

  .filter-keyword {
    flex: 1 1 100%;
    max-width: none;
  }

  .filter-destination {
    flex: 1 1 100%;
  }

  .filter-row {
    gap: 10px 12px;
  }

  .filter-item {
    flex: 1 1 calc(50% - 6px);
  }

  .filter-label {
    display: none;
  }

  .filter-row .el-select {
    width: 100%;
  }
}
</style>
