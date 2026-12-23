<template>
  <div class="my-guides-page">
    <div class="tg-container">
      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">📚 我的攻略</p>
          <h1>我发布的攻略</h1>
          <p class="banner-desc">查看审核进度，管理你分享过的每一段旅程。</p>
        </div>
        <el-button type="primary" round size="large" @click="router.push('/guide/new')">✍️ 发布新攻略</el-button>
      </section>

      <div class="audit-notice">
        <span aria-hidden="true">💡</span>
        攻略提交后将进入审核流程，管理员审核通过后才会公开展示。
      </div>

      <div class="tg-list-bar">
        <span class="tg-count">共发布 <strong>{{ total }}</strong> 篇攻略</span>
      </div>

      <LoadingCards v-if="loading && !records.length" :count="6" />

      <div v-else-if="loadError" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">📚</div>
        <h3>攻略列表加载失败</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadGuides(page)">重新加载</el-button>
          <el-button @click="router.push('/guide/new')">发布新攻略</el-button>
        </div>
      </div>

      <div v-else-if="!records.length" class="tg-card empty-wrap">
        <el-empty description="你还没有发布过攻略，写下第一篇旅行故事吧">
          <el-button type="primary" @click="router.push('/guide/new')">写第一篇攻略</el-button>
        </el-empty>
      </div>

      <div v-else v-loading="loading" class="tg-card-grid">
        <GuideCard v-for="item in records" :key="item.id" :guide="item" :show-status="true">
          <template #actions>
            <el-button
              size="small"
              type="primary"
              plain
              @click="router.push(`/guide/edit/${item.id}`)"
            >
              ✏️ 编辑
            </el-button>
            <el-button
              size="small"
              type="danger"
              plain
              :loading="deletingId === item.id"
              :disabled="deletingId !== null && deletingId !== item.id"
              @click="handleDelete(item)"
            >
              删除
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
import { deleteGuide, getMyGuides } from '@/api/guide'
import { normalizePage } from '@/utils/format'

const router = useRouter()
const PAGE_SIZE = 9

const records = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(true)
const loadError = ref('')
const deletingId = ref(null)

async function loadGuides(targetPage = page.value) {
  loading.value = true
  loadError.value = ''
  try {
    const data = await getMyGuides({ page: targetPage, size: PAGE_SIZE })
    const paged = normalizePage(data, { page: targetPage, size: PAGE_SIZE })
    records.value = paged.records
    total.value = paged.total
    page.value = paged.page || targetPage
  } catch (e) {
    records.value = []
    total.value = 0
    loadError.value = (e && e.message) || '攻略列表加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function handlePageChange(targetPage) {
  page.value = targetPage
  loadGuides(targetPage)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function handleDelete(guide) {
  if (deletingId.value !== null) return
  try {
    await ElMessageBox.confirm(`确定删除攻略《${guide.title || '未命名攻略'}》吗？删除后不可恢复。`, '删除攻略', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  deletingId.value = guide.id
  try {
    await deleteGuide(guide.id)
    ElMessage.success('攻略已删除')
    const nextPage = records.value.length === 1 && page.value > 1 ? page.value - 1 : page.value
    await loadGuides(nextPage)
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    deletingId.value = null
  }
}

onMounted(() => loadGuides(1))
</script>

<style scoped>
.audit-notice {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 11px 16px;
  border: 1px dashed rgba(22, 160, 133, 0.24);
  border-radius: 12px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--tg-text-secondary);
  background: #f7fbfa;
}

.empty-wrap {
  padding: 8px 10px 26px;
}
</style>
