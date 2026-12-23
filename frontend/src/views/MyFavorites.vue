<template>
  <div class="favorites-page">
    <div class="tg-container">
      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">⭐ 我的收藏</p>
          <h1>收藏的旅行灵感</h1>
          <p class="banner-desc">把心动的攻略收进这里，下一次出发就不用再找了。</p>
        </div>
        <el-button type="primary" round size="large" @click="router.push('/guides')">去发现更多攻略</el-button>
      </section>

      <div class="tg-list-bar">
        <span class="tg-count">共收藏 <strong>{{ total }}</strong> 篇攻略</span>
      </div>

      <LoadingCards v-if="loading && !records.length" :count="6" />

      <div v-else-if="loadError" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">⭐</div>
        <h3>收藏列表加载失败</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadFavorites(page)">重新加载</el-button>
          <el-button @click="router.push('/guides')">去逛逛攻略</el-button>
        </div>
      </div>

      <div v-else-if="!records.length" class="tg-card empty-wrap">
        <el-empty description="还没有收藏任何攻略，去发现让你心动的旅程吧">
          <el-button type="primary" @click="router.push('/guides')">去发现攻略</el-button>
        </el-empty>
      </div>

      <div v-else v-loading="loading" class="tg-card-grid">
        <GuideCard v-for="item in records" :key="item.id" :guide="item">
          <template #actions>
            <el-button
              size="small"
              plain
              :loading="removingId === item.id"
              :disabled="removingId !== null && removingId !== item.id"
              @click="handleRemove(item)"
            >
              取消收藏
            </el-button>
          </template>
        </GuideCard>
      </div>

      <div v-if="total > 0 && !loadError" class="tg-pagination">
        <el-pagination
          background
          layout="prev, pager, next, jumper"
          :pager-count="5"
          :total="total"
          :page-size="PAGE_SIZE"
          :current-page="page"
          hide-on-single-page
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import GuideCard from '@/components/GuideCard.vue'
import LoadingCards from '@/components/LoadingCards.vue'
import { getMyFavorites, unfavoriteGuide } from '@/api/guide'
import { normalizePage } from '@/utils/format'

const router = useRouter()
const PAGE_SIZE = 9

const records = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(true)
const loadError = ref('')
const removingId = ref(null)

async function loadFavorites(targetPage = page.value) {
  loading.value = true
  loadError.value = ''
  try {
    const data = await getMyFavorites({ page: targetPage, size: PAGE_SIZE })
    const paged = normalizePage(data, { page: targetPage, size: PAGE_SIZE })
    records.value = paged.records
    total.value = paged.total
    page.value = paged.page || targetPage
  } catch (e) {
    records.value = []
    total.value = 0
    loadError.value = (e && e.message) || '收藏列表加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function handlePageChange(targetPage) {
  page.value = targetPage
  loadFavorites(targetPage)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function handleRemove(guide) {
  if (removingId.value !== null) return
  try {
    await ElMessageBox.confirm(`确定取消收藏《${guide.title || '这篇攻略'}》吗？`, '取消收藏', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  removingId.value = guide.id
  try {
    await unfavoriteGuide(guide.id)
    ElMessage.success('已取消收藏')
    const nextPage = records.value.length === 1 && page.value > 1 ? page.value - 1 : page.value
    await loadFavorites(nextPage)
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    removingId.value = null
  }
}

onMounted(() => loadFavorites(1))
</script>

<style scoped>
.empty-wrap {
  padding: 8px 10px 26px;
}
</style>
