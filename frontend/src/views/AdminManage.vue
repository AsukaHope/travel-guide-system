<template>
  <div class="admin-page">
    <div class="tg-container">
      <AdminNav />

      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">🧰 内容管理</p>
          <h1>内容管理</h1>
          <p class="banner-desc">管理社区评论，维护分类与标签，让内容体系保持清晰有序。</p>
        </div>
      </section>

      <div class="manage-card tg-card">
        <el-tabs v-model="activeTab" class="manage-tabs">
          <!-- ============================ 评论管理 ============================ -->
          <el-tab-pane label="💬 评论管理" name="comments">
            <div class="pane-toolbar">
              <div>
                <h2 class="pane-title">💬 评论管理</h2>
                <p class="pane-desc">隐藏不当评论后普通用户将无法看到，可随时恢复显示。</p>
              </div>
              <el-button round :loading="commentsLoading" @click="loadComments(commentsPage)">🔄 刷新</el-button>
            </div>

            <div v-if="commentsError" class="tg-error">
              <div class="tg-error-emoji" aria-hidden="true">💬</div>
              <h3>评论加载失败</h3>
              <p>{{ commentsError }}</p>
              <div class="tg-error-actions">
                <el-button type="primary" @click="loadComments(commentsPage)">重新加载</el-button>
              </div>
            </div>

            <template v-else>
              <div class="table-wrap admin-table">
                <el-table
                  v-loading="commentsLoading"
                  :data="commentRecords"
                  row-key="id"
                  style="width: 100%"
                  empty-text="暂无评论"
                >
                  <el-table-column label="评论内容" min-width="300">
                    <template #default="{ row }">
                      <div class="comment-cell">
                        <span v-if="row.parentId" class="reply-mark">回复</span>
                        <span class="comment-text">{{ row.content || '（无内容）' }}</span>
                      </div>
                    </template>
                  </el-table-column>

                  <el-table-column label="所属攻略" min-width="180">
                    <template #default="{ row }">
                      <router-link
                        v-if="guideOf(row).id"
                        :to="`/guide/${guideOf(row).id}`"
                        target="_blank"
                        rel="noopener noreferrer"
                        class="guide-link-cell"
                      >
                        {{ guideOf(row).title }}
                      </router-link>
                      <span v-else class="cell-muted">—</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="评论用户" width="160">
                    <template #default="{ row }">
                      <div class="user-cell">
                        <el-avatar :size="26" :src="userOf(row).avatar || undefined">{{ userOf(row).initial }}</el-avatar>
                        <span class="user-name-text">{{ userOf(row).nickname }}</span>
                      </div>
                    </template>
                  </el-table-column>

                  <el-table-column label="状态" width="96">
                    <template #default="{ row }">
                      <el-tag :type="isHidden(row) ? 'info' : 'success'" effect="light" round>
                        {{ isHidden(row) ? '已隐藏' : '正常' }}
                      </el-tag>
                    </template>
                  </el-table-column>

                  <el-table-column label="评论时间" width="150">
                    <template #default="{ row }">
                      <span class="cell-time">{{ formatDate(row.createdAt || row.createTime) || '—' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="操作" width="124">
                    <template #default="{ row }">
                      <el-button
                        v-if="isHidden(row)"
                        type="success"
                        size="small"
                        plain
                        :loading="commentUpdatingId === row.id"
                        :disabled="commentUpdatingId !== null && commentUpdatingId !== row.id"
                        @click="handleCommentStatus(row, 1)"
                      >
                        恢复显示
                      </el-button>
                      <el-button
                        v-else
                        type="danger"
                        size="small"
                        plain
                        :loading="commentUpdatingId === row.id"
                        :disabled="commentUpdatingId !== null && commentUpdatingId !== row.id"
                        @click="handleCommentStatus(row, 0)"
                      >
                        隐藏评论
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <div v-if="commentsTotal > 0" class="admin-pagination">
                <el-pagination
                  background
                  layout="total, prev, pager, next, jumper"
                  :pager-count="5"
                  :total="commentsTotal"
                  :page-size="COMMENTS_PAGE_SIZE"
                  :current-page="commentsPage"
                  @current-change="handleCommentsPageChange"
                />
              </div>
            </template>
          </el-tab-pane>

          <!-- ============================ 分类管理 ============================ -->
          <el-tab-pane label="🗂️ 分类管理" name="category">
            <div class="pane-toolbar">
              <div>
                <h2 class="pane-title">🗂️ 分类管理</h2>
                <p class="pane-desc">分类包括地域、景区类型、适合人群与游玩季节四个维度。</p>
              </div>
              <div class="pane-actions">
                <el-select v-model="categoryFilterType" placeholder="全部维度" clearable style="width: 150px">
                  <el-option
                    v-for="opt in categoryTypeOptions"
                    :key="opt.value"
                    :label="opt.label"
                    :value="opt.value"
                  />
                </el-select>
                <el-button type="primary" @click="openCategoryDialog()">＋ 新增分类</el-button>
              </div>
            </div>

            <div v-if="categoryError" class="tg-error">
              <div class="tg-error-emoji" aria-hidden="true">🗂️</div>
              <h3>分类加载失败</h3>
              <p>{{ categoryError }}</p>
              <div class="tg-error-actions">
                <el-button type="primary" @click="loadCategories">重新加载</el-button>
              </div>
            </div>

            <div v-else class="table-wrap admin-table">
              <el-table
                v-loading="categoryLoading"
                :data="filteredCategories"
                row-key="id"
                style="width: 100%"
                empty-text="暂无分类"
              >
                <el-table-column prop="name" label="分类名称" min-width="160" />
                <el-table-column label="分类维度" width="140">
                  <template #default="{ row }">
                    <span class="tg-chip">{{ categoryTypeLabel(row.type) }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="sort" label="排序" width="90" />
                <el-table-column label="状态" width="110">
                  <template #default="{ row }">
                    <el-tag :type="Number(row.status) === 0 ? 'info' : 'success'" effect="light" round>
                      {{ Number(row.status) === 0 ? '停用' : '启用' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="160">
                  <template #default="{ row }">
                    <div class="row-actions">
                      <el-button link type="primary" @click="openCategoryDialog(row)">编辑</el-button>
                      <el-button link type="danger" @click="handleDeleteCategory(row)">删除</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>

          <!-- ============================ 标签管理 ============================ -->
          <el-tab-pane label="🏷️ 标签管理" name="tag">
            <div class="pane-toolbar">
              <div>
                <h2 class="pane-title">🏷️ 标签管理</h2>
                <p class="pane-desc">特点标签用于描述攻略与景区，也会参与个性化推荐。</p>
              </div>
              <div class="pane-actions">
                <el-button round :loading="tagLoading" @click="loadTags">🔄 刷新</el-button>
                <el-button type="primary" @click="openTagDialog()">＋ 新增标签</el-button>
              </div>
            </div>

            <div v-if="tagError" class="tg-error">
              <div class="tg-error-emoji" aria-hidden="true">🏷️</div>
              <h3>标签加载失败</h3>
              <p>{{ tagError }}</p>
              <div class="tg-error-actions">
                <el-button type="primary" @click="loadTags">重新加载</el-button>
              </div>
            </div>

            <div v-else class="table-wrap admin-table">
              <el-table
                v-loading="tagLoading"
                :data="tags"
                row-key="id"
                style="width: 100%"
                empty-text="暂无标签"
              >
                <el-table-column prop="name" label="标签名称" min-width="180" />
                <el-table-column prop="sort" label="排序" width="100" />
                <el-table-column label="操作" width="160">
                  <template #default="{ row }">
                    <div class="row-actions">
                      <el-button link type="primary" @click="openTagDialog(row)">编辑</el-button>
                      <el-button link type="danger" @click="handleDeleteTag(row)">删除</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 分类 新增/编辑 弹窗 -->
      <el-dialog
        v-model="categoryDialogVisible"
        :title="categoryForm.id !== null ? '编辑分类' : '新增分类'"
        width="480px"
        append-to-body
        :close-on-click-modal="false"
        @closed="handleCategoryDialogClosed"
      >
        <el-form
          ref="categoryFormRef"
          :model="categoryForm"
          :rules="categoryRules"
          label-position="top"
          @submit.prevent="submitCategory"
        >
          <el-form-item label="分类名称" prop="name">
            <el-input v-model="categoryForm.name" maxlength="50" show-word-limit placeholder="例如：自然风光" />
          </el-form-item>
          <el-form-item label="分类维度" prop="type">
            <el-select v-model="categoryForm.type" placeholder="请选择分类维度" style="width: 100%">
              <el-option v-for="opt in categoryTypeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="排序值" prop="sort">
                <el-input-number
                  v-model="categoryForm.sort"
                  :min="0"
                  :max="9999"
                  :step="1"
                  :precision="0"
                  controls-position="right"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态" prop="status">
                <el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <template #footer>
          <el-button :disabled="dialogSubmitting" @click="categoryDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="dialogSubmitting" @click="submitCategory">保存</el-button>
        </template>
      </el-dialog>

      <!-- 标签 新增/编辑 弹窗 -->
      <el-dialog
        v-model="tagDialogVisible"
        :title="tagForm.id !== null ? '编辑标签' : '新增标签'"
        width="440px"
        append-to-body
        :close-on-click-modal="false"
        @closed="handleTagDialogClosed"
      >
        <el-form ref="tagFormRef" :model="tagForm" :rules="tagRules" label-position="top" @submit.prevent="submitTag">
          <el-form-item label="标签名称" prop="name">
            <el-input v-model="tagForm.name" maxlength="50" show-word-limit placeholder="例如：自然风光" />
          </el-form-item>
          <el-form-item label="排序值" prop="sort">
            <el-input-number
              v-model="tagForm.sort"
              :min="0"
              :max="9999"
              :step="1"
              :precision="0"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button :disabled="dialogSubmitting" @click="tagDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="dialogSubmitting" @click="submitTag">保存</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminNav from '@/components/AdminNav.vue'
import { createCategory, deleteCategory, getCategoryList, updateCategory } from '@/api/category'
import { createTag, deleteTag, getTagList, updateTag } from '@/api/tag'
import { getAdminComments, updateCommentStatus } from '@/api/admin'
import { categoryTypeLabel, categoryTypeOptions } from '@/utils/enums'
import { formatDate, normalizePage, toArray } from '@/utils/format'

const activeTab = ref('comments')
const dialogSubmitting = ref(false)

/* ================================ 评论管理 ================================ */
const COMMENTS_PAGE_SIZE = 10
const commentRecords = ref([])
const commentsTotal = ref(0)
const commentsPage = ref(1)
const commentsLoading = ref(false)
const commentsError = ref('')
const commentUpdatingId = ref(null)
let commentsRequestSeq = 0

function isHidden(row) {
  return Boolean(row) && Number(row.status) === 0
}

function userOf(row) {
  const source = row || {}
  const u = source.user || {}
  const nickname =
    source.nickname ||
    source.userNickname ||
    source.authorNickname ||
    u.nickname ||
    (source.userId ? `用户 #${source.userId}` : '匿名用户')
  return {
    nickname,
    avatar: source.avatar || source.userAvatar || source.authorAvatar || u.avatar || '',
    initial: nickname.slice(0, 1).toUpperCase()
  }
}

function guideOf(row) {
  const source = row || {}
  const guide = source.guide || {}
  const id = source.guideId !== undefined && source.guideId !== null ? source.guideId : guide.id
  const title = source.guideTitle || source.guideName || guide.title || (id ? `攻略 #${id}` : '—')
  return { id, title }
}

async function loadComments(targetPage = commentsPage.value) {
  const seq = ++commentsRequestSeq
  commentsLoading.value = true
  commentsError.value = ''
  try {
    const data = await getAdminComments({ page: targetPage, size: COMMENTS_PAGE_SIZE })
    if (seq !== commentsRequestSeq) return
    const paged = normalizePage(data, { page: targetPage, size: COMMENTS_PAGE_SIZE })
    commentRecords.value = paged.records
    commentsTotal.value = paged.total
    commentsPage.value = paged.page || targetPage
  } catch (e) {
    if (seq !== commentsRequestSeq) return
    commentRecords.value = []
    commentsTotal.value = 0
    commentsError.value = (e && e.message) || '评论加载失败，请稍后重试'
  } finally {
    if (seq === commentsRequestSeq) commentsLoading.value = false
  }
}

function handleCommentsPageChange(targetPage) {
  commentsPage.value = targetPage
  loadComments(targetPage)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function handleCommentStatus(row, status) {
  if (commentUpdatingId.value !== null) return
  if (status === 0) {
    try {
      await ElMessageBox.confirm('确定隐藏这条评论吗？隐藏后普通用户将无法看到。', '隐藏评论', {
        confirmButtonText: '确定隐藏',
        cancelButtonText: '取消',
        type: 'warning'
      })
    } catch (e) {
      return
    }
  }
  commentUpdatingId.value = row.id
  try {
    await updateCommentStatus(row.id, status)
    row.status = status
    ElMessage.success(status === 0 ? '评论已隐藏' : '评论已恢复显示')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    commentUpdatingId.value = null
  }
}

/* ================================ 分类管理 ================================ */
const categories = ref([])
const categoryLoading = ref(false)
const categoryError = ref('')
const categoryFilterType = ref('')

const filteredCategories = computed(() => {
  if (!categoryFilterType.value) return categories.value
  return categories.value.filter((c) => c.type === categoryFilterType.value)
})

async function loadCategories() {
  categoryLoading.value = true
  categoryError.value = ''
  try {
    categories.value = toArray(await getCategoryList())
  } catch (e) {
    categories.value = []
    categoryError.value = (e && e.message) || '分类加载失败，请稍后重试'
  } finally {
    categoryLoading.value = false
  }
}

const categoryDialogVisible = ref(false)
const categoryFormRef = ref(null)
const categoryForm = reactive({ id: null, name: '', type: '', sort: 0, status: 1 })
const categoryRules = {
  name: [
    { required: true, whitespace: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称不能超过 50 个字符', trigger: 'blur' }
  ],
  type: [{ required: true, message: '请选择分类维度', trigger: 'change' }]
}

function openCategoryDialog(row) {
  if (row) {
    categoryForm.id = row.id
    categoryForm.name = row.name || ''
    categoryForm.type = row.type || ''
    categoryForm.sort = Number(row.sort) || 0
    categoryForm.status = Number(row.status ?? 1) === 0 ? 0 : 1
  } else {
    categoryForm.id = null
    categoryForm.name = ''
    categoryForm.type = categoryFilterType.value || ''
    categoryForm.sort = 0
    categoryForm.status = 1
  }
  categoryDialogVisible.value = true
  nextTick(() => {
    if (categoryFormRef.value) categoryFormRef.value.clearValidate()
  })
}

function handleCategoryDialogClosed() {
  if (categoryFormRef.value) categoryFormRef.value.clearValidate()
}

async function submitCategory() {
  if (!categoryFormRef.value || dialogSubmitting.value) return
  try {
    await categoryFormRef.value.validate()
  } catch (e) {
    return
  }
  const editing = categoryForm.id !== null && categoryForm.id !== undefined
  dialogSubmitting.value = true
  try {
    const payload = {
      name: categoryForm.name.trim(),
      type: categoryForm.type,
      sort: Number(categoryForm.sort) || 0,
      status: Number(categoryForm.status) === 0 ? 0 : 1
    }
    if (editing) await updateCategory(categoryForm.id, payload)
    else await createCategory(payload)
    ElMessage.success(editing ? '分类已更新' : '分类已新增')
    categoryDialogVisible.value = false
    await loadCategories()
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    dialogSubmitting.value = false
  }
}

async function handleDeleteCategory(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除分类「${row.name}」吗？若该分类已被景区引用，将无法删除。`,
      '删除分类',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch (e) {
    return
  }
  try {
    await deleteCategory(row.id)
    ElMessage.success('分类已删除')
    await loadCategories()
  } catch (e) {
    // 请求拦截器已提示错误
  }
}

/* ================================ 标签管理 ================================ */
const tags = ref([])
const tagLoading = ref(false)
const tagError = ref('')

async function loadTags() {
  tagLoading.value = true
  tagError.value = ''
  try {
    tags.value = toArray(await getTagList())
  } catch (e) {
    tags.value = []
    tagError.value = (e && e.message) || '标签加载失败，请稍后重试'
  } finally {
    tagLoading.value = false
  }
}

const tagDialogVisible = ref(false)
const tagFormRef = ref(null)
const tagForm = reactive({ id: null, name: '', sort: 0 })
const tagRules = {
  name: [
    { required: true, whitespace: true, message: '请输入标签名称', trigger: 'blur' },
    { max: 50, message: '标签名称不能超过 50 个字符', trigger: 'blur' }
  ]
}

function openTagDialog(row) {
  if (row) {
    tagForm.id = row.id
    tagForm.name = row.name || ''
    tagForm.sort = Number(row.sort) || 0
  } else {
    tagForm.id = null
    tagForm.name = ''
    tagForm.sort = 0
  }
  tagDialogVisible.value = true
  nextTick(() => {
    if (tagFormRef.value) tagFormRef.value.clearValidate()
  })
}

function handleTagDialogClosed() {
  if (tagFormRef.value) tagFormRef.value.clearValidate()
}

async function submitTag() {
  if (!tagFormRef.value || dialogSubmitting.value) return
  try {
    await tagFormRef.value.validate()
  } catch (e) {
    return
  }
  const editing = tagForm.id !== null && tagForm.id !== undefined
  dialogSubmitting.value = true
  try {
    const payload = { name: tagForm.name.trim(), sort: Number(tagForm.sort) || 0 }
    if (editing) await updateTag(tagForm.id, payload)
    else await createTag(payload)
    ElMessage.success(editing ? '标签已更新' : '标签已新增')
    tagDialogVisible.value = false
    await loadTags()
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    dialogSubmitting.value = false
  }
}

async function handleDeleteTag(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除标签「${row.name}」吗？删除后，已关联该标签的攻略与景区将不再显示此标签。`,
      '删除标签',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch (e) {
    return
  }
  try {
    await deleteTag(row.id)
    ElMessage.success('标签已删除')
    await loadTags()
  } catch (e) {
    // 请求拦截器已提示错误
  }
}

onMounted(() => {
  loadComments(1)
  loadCategories()
  loadTags()
})
</script>

<style scoped>
.manage-card {
  padding: 8px 22px 24px;
  border-radius: 16px;
}

.manage-tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.manage-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
}

.manage-tabs :deep(.el-tabs__item.is-active) {
  font-weight: 700;
}

.pane-toolbar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px 16px;
  margin-bottom: 16px;
}

.pane-title {
  margin: 0 0 4px;
  font-size: 18px;
  font-weight: 800;
  color: var(--tg-text);
}

.pane-desc {
  margin: 0;
  max-width: 620px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--tg-text-muted);
}

.pane-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.table-wrap {
  width: 100%;
  overflow-x: auto;
}

.admin-table {
  overflow: hidden;
  border: 1px solid rgba(22, 160, 133, 0.08);
  border-radius: 14px;
}

.admin-table :deep(.el-table) {
  --el-table-border-color: rgba(22, 160, 133, 0.08);
  --el-table-header-bg-color: #f7fbfa;
  --el-table-header-text-color: var(--tg-text-secondary);
  font-size: 13px;
}

.admin-table :deep(.el-table th.el-table__cell) {
  padding: 10px 0;
  font-weight: 600;
}

.admin-table :deep(.el-table td.el-table__cell) {
  padding: 12px 0;
}

.comment-cell {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  line-height: 1.75;
  color: var(--tg-text);
}

.comment-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.reply-mark {
  flex-shrink: 0;
  margin-top: 3px;
  padding: 1px 7px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
  line-height: 1.6;
  color: #c25a1f;
  background: var(--tg-accent-soft);
}

.guide-link-cell {
  font-size: 13px;
  line-height: 1.6;
  color: var(--tg-primary);
}

.guide-link-cell:hover {
  text-decoration: underline;
}

.cell-muted {
  color: var(--tg-text-muted);
}

.cell-time {
  font-size: 12px;
  color: var(--tg-text-secondary);
  white-space: nowrap;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  font-size: 13px;
  color: var(--tg-text-secondary);
}

.user-cell :deep(.el-avatar) {
  flex-shrink: 0;
  font-size: 12px;
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #16a085, #6bd3c1);
}

.user-name-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}

.row-actions .el-button {
  margin-left: 0;
  padding: 0 4px;
}

.admin-pagination {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  padding: 16px 4px 4px;
  overflow-x: auto;
}

@media (max-width: 720px) {
  .manage-card {
    padding: 4px 12px 18px;
  }

  .manage-tabs :deep(.el-tabs__item) {
    font-size: 14px;
    padding: 0 10px;
  }

  .pane-actions {
    width: 100%;
  }

  .admin-pagination {
    justify-content: center;
  }
}
</style>
