<template>
  <div class="admin-page">
    <div class="tg-container">
      <AdminNav />

      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">🛠️ 管理后台</p>
          <h1>数据概览</h1>
          <p class="banner-desc">你好，{{ userStore.nickname }}。这里是任意门社区的运营概况。</p>
        </div>
        <el-button round :loading="loading" @click="loadStats">🔄 刷新数据</el-button>
      </section>

      <div v-if="loadError && !hasLoaded" class="tg-error">
        <div class="tg-error-emoji" aria-hidden="true">📊</div>
        <h3>数据加载失败</h3>
        <p>{{ loadError }}</p>
        <div class="tg-error-actions">
          <el-button type="primary" @click="loadStats">重新加载</el-button>
        </div>
      </div>

      <template v-else>
        <section v-loading="loading" class="stats-grid">
          <div
            v-for="card in statCards"
            :key="card.key"
            class="stat-card tg-card"
            :class="{ 'is-highlight': card.highlight }"
          >
            <div class="stat-icon" :style="{ background: card.bg }" aria-hidden="true">{{ card.icon }}</div>
            <div class="stat-info">
              <span class="stat-label">{{ card.label }}</span>
              <span class="stat-value">{{ card.value }}</span>
              <span class="stat-desc">{{ card.desc }}</span>
            </div>
            <router-link v-if="card.to" :to="card.to" class="stat-link">{{ card.linkText }} →</router-link>
          </div>
        </section>

        <el-alert
          v-if="hasLoaded && stats.pendingCount > 0"
          class="pending-alert"
          type="warning"
          show-icon
          :closable="false"
          title="待审核提醒"
        >
          当前有 <strong>{{ stats.pendingCount }}</strong> 篇攻略等待审核，
          <router-link to="/admin/audit" class="alert-link">去处理 →</router-link>
        </el-alert>

        <section class="quick-section">
          <h2 class="section-title">⚡ 快捷入口</h2>
          <div class="quick-grid">
            <router-link v-for="item in quickEntries" :key="item.title" :to="item.to" class="quick-card tg-card">
              <div class="quick-top">
                <span class="quick-icon" aria-hidden="true">{{ item.icon }}</span>
                <span v-if="item.badgeKey && hasLoaded" class="quick-badge">待审核 {{ stats[item.badgeKey] }} 篇</span>
              </div>
              <h3>{{ item.title }}</h3>
              <p>{{ item.desc }}</p>
              <span class="quick-action">{{ item.action }} →</span>
            </router-link>
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AdminNav from '@/components/AdminNav.vue'
import { getAdminStats } from '@/api/admin'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const stats = reactive({
  userCount: 0,
  guideCount: 0,
  pendingCount: 0,
  publishedCount: 0,
  commentCount: 0,
  scenicCount: 0
})
const loading = ref(true)
const hasLoaded = ref(false)
const loadError = ref('')

const STAT_META = [
  {
    key: 'userCount',
    label: '注册用户',
    icon: '👥',
    desc: '社区的旅行者总数',
    bg: 'linear-gradient(135deg, #d9efff, #cdeaff)'
  },
  {
    key: 'guideCount',
    label: '攻略总数',
    icon: '📚',
    desc: '包含全部审核状态',
    bg: 'linear-gradient(135deg, #e6f4ff, #cfe7ff)'
  },
  {
    key: 'pendingCount',
    label: '待审核攻略',
    icon: '⏳',
    desc: '等待管理员处理',
    bg: 'linear-gradient(135deg, #fff3d6, #ffe69a)',
    highlight: true,
    to: '/admin/audit',
    linkText: '去审核'
  },
  {
    key: 'publishedCount',
    label: '已发布攻略',
    icon: '✅',
    desc: '审核通过并公开展示',
    bg: 'linear-gradient(135deg, #e2f5ff, #c7e9ff)'
  },
  {
    key: 'commentCount',
    label: '评论总数',
    icon: '💬',
    desc: '旅行者的交流互动',
    bg: 'linear-gradient(135deg, #ffe9ec, #ffd9de)'
  },
  {
    key: 'scenicCount',
    label: '景区总数',
    icon: '🏞️',
    desc: '已录入的景区信息',
    bg: 'linear-gradient(135deg, #e8f0ff, #d6e4ff)'
  }
]

const quickEntries = [
  {
    title: '攻略审核',
    desc: '查看待审核攻略，通过或驳回，保证社区内容质量。',
    icon: '🛡️',
    to: '/admin/audit',
    action: '进入审核',
    badgeKey: 'pendingCount'
  },
  {
    title: '内容管理',
    desc: '管理评论、分类与标签，维护清晰有序的内容体系。',
    icon: '🧰',
    to: '/admin/manage',
    action: '进入管理'
  },
  {
    title: '发布攻略',
    desc: '以管理员身份创作并分享攻略，同样需要等待审核。',
    icon: '✍️',
    to: '/guide/new',
    action: '写攻略'
  },
  {
    title: '浏览前台',
    desc: '回到任意门首页，看看社区的最新内容与推荐。',
    icon: '🏠',
    to: '/',
    action: '回到首页'
  }
]

const statCards = computed(() =>
  STAT_META.map((meta) => ({
    ...meta,
    value: hasLoaded.value ? stats[meta.key] : '—'
  }))
)

async function loadStats() {
  loading.value = true
  loadError.value = ''
  try {
    const data = await getAdminStats()
    Object.keys(stats).forEach((key) => {
      const num = Number(data && data[key])
      stats[key] = Number.isFinite(num) ? num : 0
    })
    hasLoaded.value = true
  } catch (e) {
    loadError.value = (e && e.message) || '数据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.stat-card {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 22px 20px 26px;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 30px rgba(10, 70, 125, 0.12);
}

.stat-card.is-highlight {
  border-color: rgba(230, 57, 70, 0.35);
  background: linear-gradient(135deg, #f7fcff, #ffffff 72%);
}

.stat-icon {
  display: grid;
  flex-shrink: 0;
  place-items: center;
  width: 48px;
  height: 48px;
  border-radius: 14px;
  font-size: 24px;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--tg-text-secondary);
}

.stat-value {
  font-size: 30px;
  font-weight: 800;
  line-height: 1.25;
  color: var(--tg-text);
  font-variant-numeric: tabular-nums;
}

.stat-desc {
  margin-top: 2px;
  font-size: 12px;
  color: var(--tg-text-muted);
}

.stat-link {
  position: absolute;
  right: 16px;
  bottom: 12px;
  font-size: 12px;
  font-weight: 600;
  color: #d99a1f;
}

.stat-link:hover {
  text-decoration: underline;
}

.pending-alert {
  margin-top: 18px;
  border-radius: 12px;
}

.alert-link {
  margin-left: 4px;
  font-weight: 600;
  color: var(--tg-primary);
}

.alert-link:hover {
  text-decoration: underline;
}

.quick-section {
  margin-top: 34px;
}

.section-title {
  margin: 0 0 16px;
  font-size: 20px;
  font-weight: 800;
  color: var(--tg-text);
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.quick-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 22px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.quick-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 30px rgba(10, 70, 125, 0.12);
}

.quick-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.quick-icon {
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  border-radius: 14px;
  font-size: 23px;
  background: var(--tg-primary-soft);
}

.quick-badge {
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  color: #c02a3a;
  background: var(--tg-accent-soft);
}

.quick-card h3 {
  margin: 4px 0 0;
  font-size: 17px;
  font-weight: 800;
  color: var(--tg-text);
}

.quick-card p {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--tg-text-secondary);
}

.quick-action {
  margin-top: 6px;
  font-size: 13px;
  font-weight: 600;
  color: var(--tg-primary);
}

@media (max-width: 960px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .quick-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
