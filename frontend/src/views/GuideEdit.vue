<template>
  <div class="guide-edit-page">
    <div class="tg-container edit-container">
      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">✍️ 攻略创作</p>
          <h1>{{ isEdit ? '编辑攻略' : '发布新攻略' }}</h1>
          <p class="banner-desc">
            {{ isEdit ? '完善你的旅行故事，修改后提交审核。' : '把你的行程、花费与心得分享给更多旅行者。' }}
          </p>
        </div>
        <el-button v-if="isEdit" round @click="goBack">返回攻略详情</el-button>
      </section>

      <div v-if="loading" class="tg-loading-card tg-card">
        <el-skeleton :rows="12" animated />
      </div>

      <div v-else-if="loadError" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">📝</div>
        <h3>{{ loadError === '你没有权限编辑这篇攻略' ? '无法编辑这篇攻略' : '攻略加载失败' }}</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button v-if="loadError !== '你没有权限编辑这篇攻略'" type="primary" @click="retryLoad">重新加载</el-button>
          <el-button @click="router.push('/my-guides')">返回我的攻略</el-button>
          <el-button v-if="loadError === '你没有权限编辑这篇攻略'" @click="router.push(`/guide/${route.params.id}`)">查看攻略详情</el-button>
        </div>
      </div>

      <template v-else>
        <el-alert
          v-if="isEdit && loadedStatus === 'REJECTED'"
          class="edit-alert"
          type="warning"
          show-icon
          :closable="false"
          title="这篇攻略已被驳回，您可以修改后重新提交审核。"
        />

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          scroll-to-error
          class="edit-form"
          @submit.prevent
        >
          <!-- 基本信息 -->
          <el-card shadow="never" class="edit-card">
            <template #header>
              <h2 class="card-heading">📝 基本信息</h2>
            </template>

            <el-form-item label="攻略标题" prop="title">
              <el-input
                v-model="form.title"
                size="large"
                maxlength="150"
                show-word-limit
                placeholder="用一句话概括你的旅行，例如：杭州两日慢游｜西湖边的春天"
              />
            </el-form-item>

            <el-row :gutter="18">
              <el-col :xs="24" :sm="12">
                <el-form-item label="目的地" prop="destination">
                  <el-input v-model="form.destination" maxlength="100" placeholder="例如：杭州" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="关联景区" prop="scenicSpotId">
                  <el-select
                    v-model="form.scenicSpotId"
                    filterable
                    clearable
                    :loading="scenicLoading"
                    placeholder="搜索并选择景区"
                    style="width: 100%"
                  >
                    <el-option v-for="opt in scenicOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                  </el-select>
                  <div v-if="!scenicLoading && !scenicOptions.length" class="field-hint">
                    暂无可选景区，请确认后台已录入景区数据。
                    <button type="button" class="link-btn" @click="loadScenicOptions">重新加载</button>
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="封面图 URL（选填）" prop="coverImage">
              <el-input
                v-model="form.coverImage"
                maxlength="255"
                clearable
                placeholder="https://… 留空将使用渐变色占位封面"
              />
              <div class="cover-preview">
                <CoverImage
                  :image="form.coverImage"
                  :alt="form.title || '封面预览'"
                  :seed="form.title || form.destination || '任意门'"
                />
                <span class="cover-preview-tag">封面预览</span>
              </div>
            </el-form-item>

            <el-row :gutter="18">
              <el-col :xs="24" :sm="12">
                <el-form-item label="行程天数" prop="days">
                  <el-input-number
                    v-model="form.days"
                    :min="1"
                    :max="60"
                    :step="1"
                    :precision="0"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="最佳季节" prop="season">
                  <el-select v-model="form.season" placeholder="请选择最佳季节" style="width: 100%">
                    <el-option v-for="opt in seasonOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>

          <!-- 行程与预算 -->
          <el-card shadow="never" class="edit-card">
            <template #header>
              <h2 class="card-heading">🧳 行程与预算</h2>
            </template>

            <el-row :gutter="18">
              <el-col :xs="24" :sm="8">
                <el-form-item label="价位" prop="budgetLevel">
                  <el-select v-model="form.budgetLevel" placeholder="请选择价位" style="width: 100%">
                    <el-option v-for="opt in budgetLevelOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="8">
                <el-form-item label="出行时间段" prop="timeType">
                  <el-select v-model="form.timeType" placeholder="请选择出行时间段" style="width: 100%">
                    <el-option v-for="opt in timeTypeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="8">
                <el-form-item label="出行类型" prop="travelType">
                  <el-select v-model="form.travelType" placeholder="请选择出行类型" style="width: 100%">
                    <el-option v-for="opt in travelTypeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="18">
              <el-col :xs="24" :sm="12">
                <el-form-item label="人均预算下限（元）" prop="budgetMin">
                  <el-input-number
                    v-model="form.budgetMin"
                    :min="0"
                    :max="999999"
                    :step="100"
                    :precision="0"
                    controls-position="right"
                    placeholder="如 800"
                    style="width: 100%"
                    @change="revalidateBudget"
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="人均预算上限（元）" prop="budgetMax">
                  <el-input-number
                    v-model="form.budgetMax"
                    :min="0"
                    :max="999999"
                    :step="100"
                    :precision="0"
                    controls-position="right"
                    placeholder="如 1500"
                    style="width: 100%"
                    @change="revalidateBudget"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <p class="field-hint budget-hint">预算为选填项，可填写大致的人均花费区间，方便其他旅行者参考。</p>

            <el-form-item label="攻略摘要" prop="summary">
              <el-input
                v-model="form.summary"
                type="textarea"
                :rows="3"
                maxlength="500"
                show-word-limit
                resize="none"
                placeholder="用几句话介绍这次旅行的亮点、适合人群与行程节奏…"
              />
            </el-form-item>
          </el-card>

          <!-- 标签 -->
          <el-card shadow="never" class="edit-card">
            <template #header>
              <h2 class="card-heading">🏷️ 特点标签</h2>
            </template>

            <el-form-item label="选择标签（可多选）" prop="tagIds">
              <el-select
                v-model="form.tagIds"
                multiple
                filterable
                collapse-tags
                collapse-tags-tooltip
                :loading="tagLoading"
                placeholder="选择能形容这次旅行的标签"
                style="width: 100%"
              >
                <el-option v-for="opt in tagOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
              </el-select>
            </el-form-item>
            <p class="field-hint">标签会帮助其他旅行者更快找到你的攻略，也会用于个性化推荐。</p>
          </el-card>

          <!-- 正文 -->
          <el-card shadow="never" class="edit-card">
            <template #header>
              <div class="card-head">
                <h2 class="card-heading">📖 攻略正文</h2>
                <span class="card-note">支持 HTML，后续可替换为富文本编辑器</span>
              </div>
            </template>

            <el-form-item label="正文内容" prop="content">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="14"
                resize="vertical"
                placeholder="写下你的旅行故事、实用经验与行程安排…"
              />
            </el-form-item>
            <p class="field-hint">
              支持 HTML 标签（如 &lt;p&gt;、&lt;h2&gt;、&lt;ul&gt;、&lt;img&gt; 等），保存后将按富文本展示。
            </p>

            <div class="preview-head">
              <span class="preview-label">👀 正文预览</span>
              <el-button link type="primary" @click="showPreview = !showPreview">
                {{ showPreview ? '收起预览' : '展开预览' }}
              </el-button>
            </div>
            <div v-if="showPreview" class="rich-preview">
              <div v-if="previewHtml" class="rich-text" v-html="previewHtml"></div>
              <p v-else class="preview-empty">还没有可预览的正文内容。</p>
            </div>
          </el-card>

          <!-- 路线节点 -->
          <el-card shadow="never" class="edit-card">
            <template #header>
              <div class="card-head">
                <h2 class="card-heading">🧭 路线节点</h2>
                <span class="card-note">可选 · 按游览顺序添加，节点序号将自动生成</span>
              </div>
            </template>

            <div v-if="!form.routeNodes.length" class="node-empty">
              <span class="node-empty-emoji" aria-hidden="true">🗺️</span>
              <p>还没有路线节点，添加途经的地点，让行程更清晰。</p>
            </div>

            <div v-for="(node, index) in form.routeNodes" :key="node.key" class="node-card">
              <div class="node-head">
                <span class="node-index">第 {{ index + 1 }} 站</span>
                <el-button link type="danger" :disabled="submitting" @click="removeNode(index)">删除节点</el-button>
              </div>

              <el-row :gutter="16">
                <el-col :xs="24" :sm="12">
                  <el-form-item
                    label="节点名称"
                    :prop="'routeNodes.' + index + '.name'"
                    :rules="nodeNameRules"
                    required
                  >
                    <el-input v-model="node.name" maxlength="100" placeholder="例如：断桥残雪" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="7">
                  <el-form-item label="建议耗时" :prop="'routeNodes.' + index + '.duration'">
                    <el-input v-model="node.duration" maxlength="50" placeholder="例如：1 小时" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="5">
                  <el-form-item label="花费（元）" :prop="'routeNodes.' + index + '.cost'">
                    <el-input-number
                      v-model="node.cost"
                      :min="0"
                      :max="999999"
                      :step="10"
                      :precision="0"
                      controls-position="right"
                      placeholder="0"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="节点描述" :prop="'routeNodes.' + index + '.description'">
                    <el-input
                      v-model="node.description"
                      type="textarea"
                      :rows="2"
                      maxlength="500"
                      show-word-limit
                      placeholder="这一站有什么好看的、好玩的？"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="小贴士" :prop="'routeNodes.' + index + '.tips'">
                    <el-input
                      v-model="node.tips"
                      maxlength="255"
                      placeholder="例如：建议早上 8 点前到达，避开人流高峰"
                    />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>

            <el-button class="add-node-btn" :disabled="submitting" @click="addNode">＋ 添加路线节点</el-button>
          </el-card>

          <div class="edit-actions">
            <el-button size="large" :disabled="submitting" @click="goBack">取消</el-button>
            <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">保存并提交审核</el-button>
          </div>
          <p class="submit-note">请确认内容真实、友善，符合社区规范；提交后将进入审核流程。</p>
        </el-form>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import CoverImage from '@/components/CoverImage.vue'
import { createGuide, getGuideDetail, updateGuide } from '@/api/guide'
import { getScenicList } from '@/api/scenic'
import { getTagList } from '@/api/tag'
import { useUserStore } from '@/stores/user'
import { budgetLevelOptions, seasonOptions, timeTypeOptions, travelTypeOptions } from '@/utils/enums'
import { normalizePage, numberOrNull, toArray } from '@/utils/format'
import { sanitizeHtml } from '@/utils/sanitize'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isEdit = computed(() => Boolean(route.params.id))
const formRef = ref(null)
const loading = ref(isEdit.value)
const loadError = ref('')
const submitting = ref(false)
const loadedStatus = ref('')
const showPreview = ref(false)

/* ------------------------------- 表单模型 ------------------------------- */
let nodeSeed = 0

function makeNode(data = {}) {
  nodeSeed += 1
  return {
    key: `node-${Date.now()}-${nodeSeed}`,
    name: data.name || '',
    description: data.description || '',
    duration: data.duration || '',
    cost: numberOrNull(data.cost),
    tips: data.tips || ''
  }
}

const form = reactive({
  title: '',
  coverImage: '',
  destination: '',
  scenicSpotId: null,
  days: 2,
  season: '',
  budgetLevel: '',
  budgetMin: null,
  budgetMax: null,
  travelType: '',
  timeType: '',
  summary: '',
  content: '',
  tagIds: [],
  routeNodes: []
})

const previewHtml = computed(() => sanitizeHtml(form.content || ''))

function validateBudgetMin(rule, value, callback) {
  if (value === null || value === undefined || value === '') return callback()
  const num = Number(value)
  if (!Number.isFinite(num) || num < 0) return callback(new Error('预算下限需为不小于 0 的数字'))
  callback()
}

function validateBudgetMax(rule, value, callback) {
  if (value === null || value === undefined || value === '') return callback()
  const num = Number(value)
  if (!Number.isFinite(num) || num < 0) return callback(new Error('预算上限需为不小于 0 的数字'))
  if (
    form.budgetMin !== null &&
    form.budgetMin !== undefined &&
    form.budgetMin !== '' &&
    num < Number(form.budgetMin)
  ) {
    return callback(new Error('预算上限不能低于预算下限'))
  }
  callback()
}

function validateContent(rule, value, callback) {
  if (!value || !String(value).trim()) return callback(new Error('请输入攻略正文'))
  callback()
}

const rules = {
  title: [
    { required: true, whitespace: true, message: '请输入攻略标题', trigger: 'blur' },
    { min: 2, max: 150, message: '标题长度为 2-150 个字符', trigger: 'blur' }
  ],
  destination: [
    { required: true, whitespace: true, message: '请输入目的地', trigger: 'blur' },
    { max: 100, message: '目的地不能超过 100 个字符', trigger: 'blur' }
  ],
  scenicSpotId: [{ required: true, message: '请选择关联景区', trigger: 'change' }],
  coverImage: [{ max: 255, message: '封面图 URL 不能超过 255 个字符', trigger: 'blur' }],
  days: [
    { required: true, message: '请输入行程天数', trigger: 'change' },
    { type: 'number', min: 1, max: 60, message: '行程天数需为 1-60 的整数', trigger: 'change' }
  ],
  season: [{ required: true, message: '请选择最佳季节', trigger: 'change' }],
  budgetLevel: [{ required: true, message: '请选择价位', trigger: 'change' }],
  timeType: [{ required: true, message: '请选择出行时间段', trigger: 'change' }],
  travelType: [{ required: true, message: '请选择出行类型', trigger: 'change' }],
  budgetMin: [{ validator: validateBudgetMin, trigger: ['blur', 'change'] }],
  budgetMax: [{ validator: validateBudgetMax, trigger: ['blur', 'change'] }],
  summary: [
    { required: true, whitespace: true, message: '请输入攻略摘要', trigger: 'blur' },
    { min: 5, max: 500, message: '摘要长度为 5-500 个字符', trigger: 'blur' }
  ],
  content: [{ validator: validateContent, trigger: ['blur', 'change'] }]
}

const nodeNameRules = [
  { required: true, whitespace: true, message: '请输入节点名称', trigger: 'blur' },
  { max: 100, message: '节点名称不能超过 100 个字符', trigger: 'blur' }
]

/* --------------------------- 景区 / 标签下拉选项 --------------------------- */
const scenicOptions = ref([])
const scenicLoading = ref(false)
const tagOptions = ref([])
const tagLoading = ref(false)
const pendingScenicName = ref('')

function ensureScenicOption(id, name) {
  const numeric = Number(id)
  if (!Number.isFinite(numeric) || numeric <= 0) return
  if (scenicOptions.value.some((o) => o.value === numeric)) return
  scenicOptions.value = [...scenicOptions.value, { value: numeric, label: name || `景区 #${numeric}` }]
}

function ensureTagOption(value, label) {
  const numeric = Number(value)
  if (!Number.isFinite(numeric)) return
  if (tagOptions.value.some((o) => o.value === numeric)) return
  tagOptions.value = [...tagOptions.value, { value: numeric, label: label || `标签 #${numeric}` }]
}

async function loadScenicOptions() {
  scenicLoading.value = true
  try {
    // 契约要求：景区下拉调用 scenic/list 取前 100 个
    const data = await getScenicList({ page: 1, size: 100 })
    const records = normalizePage(data, { page: 1, size: 100 }).records
    scenicOptions.value = records
      .filter((s) => s && s.id !== undefined && s.id !== null)
      .map((s) => ({ value: Number(s.id), label: s.name || `景区 #${s.id}` }))
      .filter((o) => Number.isFinite(o.value))
  } catch (e) {
    scenicOptions.value = []
  } finally {
    scenicLoading.value = false
    ensureScenicOption(form.scenicSpotId, pendingScenicName.value)
  }
}

async function loadTagOptions() {
  tagLoading.value = true
  try {
    const list = toArray(await getTagList())
    tagOptions.value = list
      .filter((t) => t && t.id !== undefined && t.id !== null)
      .map((t) => ({ value: Number(t.id), label: t.name || `标签 #${t.id}` }))
      .filter((o) => Number.isFinite(o.value))
  } catch (e) {
    tagOptions.value = []
  } finally {
    tagLoading.value = false
  }
}

/* ------------------------------- 加载攻略 ------------------------------- */
function fillForm(data) {
  loadedStatus.value = data.status || ''
  form.title = data.title || ''
  form.coverImage = data.coverImage || ''
  form.destination = data.destination || ''
  form.scenicSpotId = numberOrNull(data.scenicSpotId)
  form.days = numberOrNull(data.days) === null ? 2 : numberOrNull(data.days)
  form.season = data.season || ''
  form.budgetLevel = data.budgetLevel || ''
  form.budgetMin = numberOrNull(data.budgetMin)
  form.budgetMax = numberOrNull(data.budgetMax)
  form.travelType = data.travelType || ''
  form.timeType = data.timeType || ''
  form.summary = data.summary || ''
  form.content = data.content || ''

  const dataTags = Array.isArray(data.tags) ? data.tags : []
  form.tagIds = dataTags.map((t) => Number(t && t.id)).filter((n) => Number.isFinite(n))
  dataTags.forEach((t) => {
    if (t && t.id !== undefined && t.id !== null) ensureTagOption(Number(t.id), t.name)
  })

  const nodes = Array.isArray(data.routeNodes) ? data.routeNodes.slice() : []
  nodes.sort((a, b) => Number(a.seq || 0) - Number(b.seq || 0))
  form.routeNodes = nodes.map((n) => makeNode(n))

  ensureScenicOption(form.scenicSpotId, data.scenicSpotName || pendingScenicName.value)
}

async function loadGuide() {
  const id = route.params.id
  if (!id) return
  loading.value = true
  loadError.value = ''
  try {
    const data = await getGuideDetail(id)
    if (!data) throw new Error('未找到这篇攻略')

    // 仅作者本人或管理员可编辑（后端同样会校验，这里提前给出友好提示）
    const ownerId =
      data.authorId !== undefined && data.authorId !== null
        ? data.authorId
        : data.author
          ? data.author.id
          : null
    const myId = userStore.user ? userStore.user.id : null
    if (!userStore.isAdmin && ownerId !== null && ownerId !== undefined && String(ownerId) !== String(myId)) {
      loadError.value = '你没有权限编辑这篇攻略'
      return
    }

    fillForm(data)
  } catch (e) {
    loadError.value = (e && e.message) || '攻略加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function retryLoad() {
  if (isEdit.value) {
    loadGuide()
  } else {
    loadError.value = ''
  }
}

/* ------------------------------ 路由预填（从景区详情进入） ------------------------------ */
function applyQueryPrefill() {
  if (isEdit.value) return
  const q = route.query
  const dest = typeof q.destination === 'string' ? q.destination : ''
  if (dest) form.destination = dest

  const rawSid = Array.isArray(q.scenicSpotId) ? q.scenicSpotId[0] : q.scenicSpotId
  const sid = Number(rawSid)
  if (Number.isFinite(sid) && sid > 0) form.scenicSpotId = sid

  const sname = typeof q.scenicSpotName === 'string' ? q.scenicSpotName : ''
  pendingScenicName.value = sname
  if (sname) ensureScenicOption(form.scenicSpotId, sname)
}

/* ------------------------------- 表单操作 ------------------------------- */
function addNode() {
  form.routeNodes.push(makeNode())
}

function removeNode(index) {
  form.routeNodes.splice(index, 1)
  nextTick(() => {
    if (formRef.value) formRef.value.clearValidate()
  })
}

function revalidateBudget() {
  if (!formRef.value) return
  if (
    form.budgetMax !== null &&
    form.budgetMax !== undefined &&
    form.budgetMin !== null &&
    form.budgetMin !== undefined
  ) {
    const result = formRef.value.validateField('budgetMax')
    if (result && typeof result.catch === 'function') result.catch(() => {})
  }
}

function toNullableInt(value) {
  if (value === null || value === undefined || value === '') return null
  const num = Number(value)
  return Number.isFinite(num) ? Math.trunc(num) : null
}

function buildPayload() {
  const nodes = form.routeNodes
    .filter((node) => String(node.name || '').trim())
    .map((node, index) => ({
      seq: index + 1,
      name: String(node.name || '').trim(),
      description: String(node.description || '').trim(),
      duration: String(node.duration || '').trim(),
      cost: toNullableInt(node.cost),
      tips: String(node.tips || '').trim()
    }))

  return {
    title: form.title.trim(),
    coverImage: String(form.coverImage || '').trim(),
    destination: form.destination.trim(),
    scenicSpotId: form.scenicSpotId,
    days: Number(form.days),
    season: form.season,
    budgetLevel: form.budgetLevel,
    budgetMin: toNullableInt(form.budgetMin),
    budgetMax: toNullableInt(form.budgetMax),
    travelType: form.travelType,
    timeType: form.timeType,
    summary: form.summary.trim(),
    content: form.content,
    tagIds: form.tagIds.map((id) => Number(id)).filter((id) => Number.isFinite(id)),
    routeNodes: nodes
  }
}

async function handleSubmit() {
  if (submitting.value || !formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    ElMessage.warning('请检查并完善表单中标红的内容')
    return
  }

  const min = toNullableInt(form.budgetMin)
  const max = toNullableInt(form.budgetMax)
  if (min !== null && max !== null && max < min) {
    ElMessage.warning('预算上限不能低于预算下限')
    return
  }

  submitting.value = true
  try {
    const payload = buildPayload()
    if (isEdit.value) {
      await updateGuide(route.params.id, payload)
    } else {
      await createGuide(payload)
    }
    ElMessage.success('提交成功，等待管理员审核')
    await router.push('/my-guides')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    submitting.value = false
  }
}

function goBack() {
  if (isEdit.value) router.push(`/guide/${route.params.id}`)
  else router.push('/guides')
}

onMounted(async () => {
  applyQueryPrefill()
  if (isEdit.value) loading.value = true
  const optionsTask = Promise.all([loadScenicOptions(), loadTagOptions()])
  if (isEdit.value) {
    await optionsTask
    await loadGuide()
  }
})
</script>

<style scoped>
.edit-container {
  max-width: 1020px;
}

.edit-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--tg-text-secondary);
}

.edit-alert {
  margin-bottom: 16px;
  border-radius: 12px;
}

.edit-card {
  margin-bottom: 18px;
  border: 1px solid rgba(15, 143, 230, 0.1);
  border-radius: 16px;
}

.edit-card :deep(.el-card__header) {
  padding: 15px 22px;
  border-bottom: 1px dashed rgba(15, 143, 230, 0.15);
}

.edit-card :deep(.el-card__body) {
  padding: 20px 22px 8px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
}

.card-heading {
  margin: 0;
  font-size: 17px;
  font-weight: 800;
  color: var(--tg-text);
}

.card-note {
  font-size: 12px;
  color: var(--tg-text-muted);
}

.field-hint {
  width: 100%;
  margin: 4px 0 0;
  font-size: 12px;
  line-height: 1.7;
  color: var(--tg-text-muted);
}

.budget-hint {
  margin: -8px 0 16px;
}

.cover-preview {
  position: relative;
  width: 100%;
  max-width: 360px;
  aspect-ratio: 16 / 9;
  margin-top: 10px;
  overflow: hidden;
  border: 1px solid rgba(15, 143, 230, 0.08);
  border-radius: 12px;
  background: #e6f4ff;
}

.cover-preview :deep(.cover-media) {
  position: absolute;
  inset: 0;
}

.cover-preview-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 1;
  padding: 2px 9px;
  border-radius: 999px;
  font-size: 11px;
  color: #ffffff;
  background: rgba(16, 40, 66, 0.55);
  backdrop-filter: blur(4px);
}

.preview-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 10px 0 0;
}

.preview-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--tg-text-secondary);
}

.rich-preview {
  margin-top: 10px;
  margin-bottom: 16px;
  padding: 18px 20px;
  border: 1px solid var(--tg-border);
  border-radius: 12px;
  background: #ffffff;
}

.rich-preview .rich-text {
  font-size: 15px;
}

.preview-empty {
  margin: 0;
  font-size: 13px;
  color: var(--tg-text-muted);
}

.node-empty {
  padding: 18px 10px 22px;
  text-align: center;
  font-size: 13px;
  color: var(--tg-text-muted);
}

.node-empty-emoji {
  display: block;
  margin-bottom: 6px;
  font-size: 34px;
}

.node-empty p {
  margin: 0;
}

.node-card {
  margin-bottom: 14px;
  padding: 14px 16px 0;
  border: 1px solid rgba(15, 143, 230, 0.14);
  border-radius: 14px;
  background: #fbfeff;
}

.node-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.node-index {
  display: inline-flex;
  align-items: center;
  padding: 3px 12px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 700;
  color: var(--tg-primary);
  background: var(--tg-primary-soft);
}

.node-head .el-button {
  margin-left: 0;
  padding: 0;
}

.add-node-btn {
  width: 100%;
  height: 42px;
  margin: 2px 0 18px;
  border-style: dashed;
  border-radius: 12px;
  color: var(--tg-primary);
}

.add-node-btn:hover {
  color: var(--tg-primary);
  background: var(--tg-primary-soft);
  border-color: var(--tg-primary);
}

.edit-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 22px;
}

.edit-actions .el-button {
  min-width: 120px;
  margin-left: 0;
}

.submit-note {
  margin: 10px 0 0;
  text-align: right;
  font-size: 12px;
  color: var(--tg-text-muted);
}

@media (max-width: 640px) {
  .edit-card :deep(.el-card__header) {
    padding: 13px 14px;
  }

  .edit-card :deep(.el-card__body) {
    padding: 16px 14px 6px;
  }

  .node-card {
    padding: 12px 12px 0;
  }

  .edit-actions .el-button {
    flex: 1;
  }

  .submit-note {
    text-align: center;
  }
}
</style>
