<template>
  <div class="admin-page">
    <div class="tg-container">
      <AdminNav />

      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">🛡️ 内容审核</p>
          <h1>攻略审核</h1>
          <p class="banner-desc">审核旅行者提交的攻略，通过后将在前台公开展示。</p>
        </div>
        <el-button round :loading="loading" @click="loadGuides(page)">🔄 刷新列表</el-button>
      </section>

      <div class="audit-toolbar tg-card">
        <div class="audit-tabs" role="tablist" aria-label="审核状态筛选">
          <button
            v-for="tab in statusTabs"
            :key="tab.value"
            type="button"
            role="tab"
            :aria-selected="status === tab.value"
            class="audit-tab"
            :class="{ 'is-active': status === tab.value }"
            @click="changeStatus(tab.value)"
          >
            {{ tab.label }}
          </button>
        </div>
        <span class="audit-count">共 <strong>{{ total }}</strong> 篇</span>
      </div>

      <div v-if="loadError" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">🛡️</div>
        <h3>审核列表加载失败</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadGuides(page)">重新加载</el-button>
        </div>
      </div>

      <div v-else class="audit-table-card tg-card">
        <div class="table-wrap">
          <el-table
            v-loading="loading"
            :data="records"
            row-key="id"
            style="width: 100%"
            :empty-text="loading ? '加载中…' : '暂无相关攻略'"
          >
            <el-table-column label="攻略" min-width="330">
              <template #default="{ row }">
                <div class="audit-guide">
                  <div class="audit-cover">
                    <CoverImage
                      :image="row.coverImage || ''"
                      :alt="row.title || '攻略封面'"
                      :seed="row.title || row.destination || '任意门'"
                    />
                  </div>
                  <div class="audit-guide-info">
                    <router-link
                      :to="`/guide/${row.id}`"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="audit-title"
                    >
                      {{ row.title || '未命名攻略' }}
                    </router-link>
                    <p class="audit-summary">{{ row.summary || '暂无摘要' }}</p>
                    <div class="audit-meta">
                      <span v-if="row.destination">📍 {{ row.destination }}</span>
                      <span v-if="row.days">🗓️ {{ row.days }} 天</span>
                      <span v-if="row.budgetLevel">{{ budgetLevelLabel(row.budgetLevel) }}</span>
                    </div>
                  </div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="作者" width="130">
              <template #default="{ row }">
                <span class="audit-author">{{ authorNameOf(row) }}</span>
              </template>
            </el-table-column>

            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="guideStatusType(row.status)" effect="light" round>
                  {{ guideStatusLabel(row.status, '未知状态') }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column label="数据" width="120">
              <template #default="{ row }">
                <div class="audit-stats">
                  <span>👁 {{ row.views ?? 0 }}</span>
                  <span>⭐ {{ row.favoriteCount ?? 0 }}</span>
                  <span>💬 {{ row.commentCount ?? 0 }}</span>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="提交时间" width="160">
              <template #default="{ row }">
                <span class="audit-time">{{ formatDate(row.createdAt) || '—' }}</span>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="236">
              <template #default="{ row }">
                <div class="audit-actions">
                  <router-link
                    :to="`/guide/${row.id}`"
                    target="_blank"
                    rel="noopener noreferrer"
                    class="action-link"
                  >
                    查看详情
                  </router-link>
                  <el-button
                    v-if="row.status !== 'PUBLISHED'"
                    type="success"
                    size="small"
                    plain
                    :loading="auditingId === row.id && auditingAction === 'PUBLISHED'"
                    :disabled="auditingId !== null"
                    @click="handleAudit(row, 'PUBLISHED')"
                  >
                    通过
                  </el-button>
                  <el-button
                    v-if="row.status !== 'REJECTED'"
                    type="danger"
                    size="small"
                    plain
                    :loading="auditingId === row.id && auditingAction === 'REJECTED'"
                    :disabled="auditingId !== null"
                    @click="handleAudit(row, 'REJECTED')"
                  >
                    驳回
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="total > 0" class="admin-pagination">
          <el-pagination
            background
            layout="total, prev, pager, next, jumper"
            :pager-count="5"
            :total="total"
            :page-size="PAGE_SIZE"
            :current-page="page"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminNav from '@/components/AdminNav.vue'
import CoverImage from '@/components/CoverImage.vue'
import { auditGuide, getAdminGuides } from '@/api/admin'
import { budgetLevelLabel, guideStatusLabel, guideStatusType } from '@/utils/enums'
import { formatDate, normalizePage } from '@/utils/format'
import { cleanParams } from '@/utils/params'

const PAGE_SIZE = 10

const statusTabs = [
  { label: '待审核', value: 'PENDING' },
  { label: '已发布', value: 'PUBLISHED' },
  { label: '已驳回', value: 'REJECTED' },
  { label: '全部', value: '' }
]

const records = ref([])
const total = ref(0)
const page = ref(1)
const status = ref('PENDING')
const loading = ref(false)
const loadError = ref('')
const auditingId = ref(null)
const auditingAction = ref('')
let listRequestSeq = 0

function authorNameOf(row) {
  if (!row) return '旅行者'
  return row.authorNickname || (row.author && row.author.nickname) || '旅行者'
}

async function loadGuides(targetPage = page.value) {
  const seq = ++listRequestSeq
  loading.value = true
  loadError.value = ''
  try {
    const data = await getAdminGuides(
      cleanParams({ status: status.value, page: targetPage, size: PAGE_SIZE })
    )
    if (seq !== listRequestSeq) return
    const paged = normalizePage(data, { page: targetPage, size: PAGE_SIZE })
    records.value = paged.records
    total.value = paged.total
    page.value = paged.page || targetPage
  } catch (e) {
    if (seq !== listRequestSeq) return
    records.value = []
    total.value = 0
    loadError.value = (e && e.message) || '审核列表加载失败，请稍后重试'
  } finally {
    if (seq === listRequestSeq) loading.value = false
  }
}

function changeStatus(value) {
  if (status.value === value) return
  status.value = value
  page.value = 1
  loadGuides(1)
}

function handlePageChange(targetPage) {
  page.value = targetPage
  loadGuides(targetPage)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function handleAudit(row, targetStatus) {
  if (auditingId.value !== null) return
  if (targetStatus === 'REJECTED') {
    try {
      await ElMessageBox.confirm(`确定驳回攻略《${row.title || '未命名攻略'}》吗？`, '驳回确认', {
        confirmButtonText: '确定驳回',
        cancelButtonText: '再想想',
        type: 'warning'
      })
    } catch (e) {
      return
    }
  }
  auditingId.value = row.id
  auditingAction.value = targetStatus
  try {
    await auditGuide(row.id, targetStatus)
    ElMessage.success(targetStatus === 'PUBLISHED' ? '审核通过，攻略已发布' : '已驳回该攻略')
    const nextPage = records.value.length === 1 && page.value > 1 ? page.value - 1 : page.value
    await loadGuides(nextPage)
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    auditingId.value = null
    auditingAction.value = ''
  }
}

onMounted(() => loadGuides(1))
</script>

<style scoped>
.audit-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px 14px;
  margin-bottom: 18px;
  padding: 11px 16px;
  border-radius: 14px;
}

.audit-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.audit-tab {
  padding: 7px 16px;
  border: 0;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 500;
  color: var(--tg-text-secondary);
  background: transparent;
  cursor: pointer;
  transition: all 0.2s ease;
}

.audit-tab:hover {
  color: var(--tg-primary);
  background: var(--tg-primary-soft);
}

.audit-tab.is-active {
  font-weight: 700;
  color: #ffffff;
  background: var(--tg-primary);
  box-shadow: 0 6px 14px rgba(15, 143, 230, 0.22);
}

.audit-count {
  font-size: 13px;
  color: var(--tg-text-secondary);
}

.audit-count strong {
  margin: 0 2px;
  font-size: 16px;
  color: var(--tg-primary);
}

.audit-table-card {
  overflow: hidden;
  padding: 8px 0 4px;
}

.table-wrap {
  width: 100%;
  overflow-x: auto;
}

.audit-table-card :deep(.el-table) {
  --el-table-border-color: rgba(15, 143, 230, 0.08);
  --el-table-header-bg-color: #f7fcff;
  --el-table-header-text-color: var(--tg-text-secondary);
  font-size: 13px;
}

.audit-table-card :deep(.el-table th.el-table__cell) {
  padding: 10px 0;
  font-weight: 600;
}

.audit-table-card :deep(.el-table td.el-table__cell) {
  padding: 12px 0;
}

.audit-guide {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  min-width: 0;
}

.audit-cover {
  --cover-emoji-size: 26px;
  position: relative;
  flex-shrink: 0;
  width: 92px;
  height: 64px;
  overflow: hidden;
  border-radius: 10px;
  background: #e6f4ff;
}

.audit-cover :deep(.cover-media) {
  position: absolute;
  inset: 0;
}

.audit-guide-info {
  flex: 1;
  min-width: 0;
}

.audit-title {
  display: -webkit-box;
  overflow: hidden;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.45;
  color: var(--tg-text);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.audit-title:hover {
  color: var(--tg-primary);
}

.audit-summary {
  display: -webkit-box;
  margin: 4px 0;
  overflow: hidden;
  font-size: 12px;
  line-height: 1.5;
  color: var(--tg-text-muted);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.audit-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 8px;
  font-size: 12px;
  color: var(--tg-text-secondary);
}

.audit-author {
  font-size: 13px;
  color: var(--tg-text-secondary);
  word-break: break-word;
}

.audit-stats {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 12px;
  color: var(--tg-text-secondary);
}

.audit-time {
  font-size: 12px;
  color: var(--tg-text-secondary);
  white-space: nowrap;
}

.audit-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.audit-actions .el-button {
  margin-left: 0;
}

.action-link {
  font-size: 13px;
  color: var(--tg-primary);
  white-space: nowrap;
}

.action-link:hover {
  text-decoration: underline;
}

.admin-pagination {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  padding: 16px 18px 12px;
  overflow-x: auto;
}

@media (max-width: 640px) {
  .audit-toolbar {
    padding: 10px 12px;
  }

  .admin-pagination {
    justify-content: center;
    padding: 14px 8px 10px;
  }
}
</style>
