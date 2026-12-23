<template>
  <div class="scenic-list-page">
    <div class="tg-container">
      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">🏞️ 景区大全</p>
          <h1>遇见值得奔赴的风景</h1>
          <p class="banner-desc">山河湖海、古城小镇，找到下一站心动的目的地。</p>
        </div>
        <el-button round size="large" @click="router.push('/guides')">📖 看相关攻略</el-button>
      </section>

      <section class="filter-card tg-card">
        <div class="filter-main">
          <el-input
            v-model="filters.keyword"
            class="filter-keyword"
            size="large"
            clearable
            placeholder="搜索景区名称、概况"
            @keyup.enter="handleSearch"
          >
            <template #prefix><span aria-hidden="true">🔍</span></template>
          </el-input>
          <el-input
            v-model="filters.region"
            class="filter-region"
            size="large"
            clearable
            placeholder="所在地区，如：浙江"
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
              <el-option-group v-for="group in categoryGroups" :key="group.type" :label="group.label">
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
            <span class="filter-label">特点标签</span>
            <el-select v-model="filters.tagId" placeholder="全部标签" clearable filterable @change="handleSearch">
              <el-option v-for="opt in tagOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
          </div>
        </div>
      </section>

      <div class="tg-list-bar">
        <span class="tg-count">共找到 <strong>{{ total }}</strong> 个景区</span>
      </div>

      <LoadingCards v-if="loading && !records.length" :count="6" />

      <div v-else-if="loadError" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">🏞️</div>
        <h3>景区加载失败</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadList">重新加载</el-button>
          <el-button @click="handleReset">清空筛选条件</el-button>
        </div>
      </div>

      <div v-else-if="!records.length" class="tg-card empty-wrap">
        <el-empty description="没有找到符合条件的景区，换个关键词试试吧">
          <el-button type="primary" @click="handleReset">清空筛选条件</el-button>
        </el-empty>
      </div>

      <div v-else v-loading="loading" class="tg-card-grid">
        <ScenicCard
          v-for="item in records"
          :key="item.id"
          :scenic="item"
          :category-name="categoryNameOf(item)"
        />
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
import ScenicCard from '@/components/ScenicCard.vue'
import LoadingCards from '@/components/LoadingCards.vue'
import { getScenicList } from '@/api/scenic'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import { categoryTypeMap } from '@/utils/enums'
import { normalizePage, toArray, toId } from '@/utils/format'
import { cleanParams } from '@/utils/params'

const route = useRoute()
const router = useRouter()

const PAGE_SIZE = 9
const CATEGORY_ORDER = ['REGION', 'SCENIC_TYPE', 'AUDIENCE', 'SEASON']

function firstValue(value) {
  return Array.isArray(value) ? value[0] : value
}

function textValue(value) {
  const v = firstValue(value)
  return v === null || v === undefined ? '' : String(v)
}

function defaultFilters() {
  return { keyword: '', region: '', categoryId: null, tagId: null }
}

function readQuery() {
  const q = route.query
  return {
    keyword: textValue(q.keyword).trim(),
    region: textValue(q.region).trim(),
    categoryId: toId(firstValue(q.categoryId)),
    tagId: toId(firstValue(q.tagId))
  }
}

const filters = reactive(defaultFilters())
const records = ref([])
const total = ref(0)
const currentPage = ref(1)
const loading = ref(false)
const loadError = ref('')

function buildQuery(page = 1) {
  const query = {}
  if (filters.keyword) query.keyword = filters.keyword
  if (filters.region) query.region = filters.region
  if (filters.categoryId !== null && filters.categoryId !== undefined) {
    query.categoryId = String(filters.categoryId)
  }
  if (filters.tagId !== null && filters.tagId !== undefined) query.tagId = String(filters.tagId)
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
    const data = await getScenicList(cleanParams({ ...readQuery(), page, size: PAGE_SIZE }))
    if (seq !== listRequestSeq) return
    const paged = normalizePage(data, { page, size: PAGE_SIZE })
    records.value = paged.records
    total.value = paged.total
    currentPage.value = paged.page || page
  } catch (e) {
    if (seq !== listRequestSeq) return
    records.value = []
    total.value = 0
    currentPage.value = 1
    loadError.value = (e && e.message) || '景区列表加载失败，请稍后重试'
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
  filters.region = String(filters.region || '').trim()
  const failure = await router.push({ path: '/scenic', query: buildQuery(1) })
  if (failure) await loadList()
}

function handleReset() {
  Object.assign(filters, defaultFilters())
  handleSearch()
}

async function handlePageChange(page) {
  const failure = await router.push({ path: '/scenic', query: buildQuery(page) })
  if (failure) await loadList()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

/* --------------------------- 分类 / 标签数据 --------------------------- */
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

.filter-region {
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
  width: 190px;
}

.empty-wrap {
  padding: 8px 10px 26px;
}

@media (max-width: 640px) {
  .filter-card {
    padding: 16px 14px;
  }

  .filter-keyword,
  .filter-region {
    flex: 1 1 100%;
    max-width: none;
  }

  .filter-row {
    gap: 10px 12px;
  }

  .filter-item {
    flex: 1 1 100%;
  }

  .filter-label {
    flex: 0 0 68px;
  }

  .filter-row .el-select {
    flex: 1;
    width: auto;
    min-width: 0;
  }
}
</style>
