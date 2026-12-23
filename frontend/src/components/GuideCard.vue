<template>
  <article class="guide-card tg-card">
    <router-link
      :to="`/guide/${guide.id}`"
      class="guide-link"
      :aria-label="`查看攻略：${guide.title || '未命名攻略'}`"
    >
      <div class="guide-cover">
        <CoverImage :image="guide.coverImage || ''" :alt="guide.title || '攻略封面'" :seed="guide.title || guide.destination || '任意门'" />
        <span v-if="showStatus" class="status-badge" :class="`is-${statusKey}`">{{ statusText }}</span>
        <span v-if="daysNumber > 0" class="days-badge">{{ daysNumber }} 天</span>
      </div>

      <div class="guide-body">
        <h3 class="guide-title">{{ guide.title || '未命名攻略' }}</h3>
        <p class="guide-summary" :class="{ 'is-empty': !guide.summary }">
          {{ guide.summary || '作者还没有填写摘要，点击查看完整攻略～' }}
        </p>

        <div class="guide-tags">
          <span v-if="guide.destination" class="tg-chip">📍 {{ guide.destination }}</span>
          <span v-if="guide.budgetLevel" class="tg-chip is-warm">{{ budgetLevelLabel(guide.budgetLevel) }}</span>
          <span v-for="tag in visibleTags" :key="tag.id ?? tag.name" class="tg-chip is-plain"># {{ tag.name }}</span>
          <span v-if="moreTagCount > 0" class="tg-chip is-plain">+{{ moreTagCount }}</span>
        </div>

        <div class="guide-meta">
          <div class="guide-author">
            <el-avatar :size="24" :src="authorAvatar || undefined">{{ authorInitial }}</el-avatar>
            <span class="author-name">{{ authorName }}</span>
          </div>
          <div class="guide-stats">
            <span title="浏览量">👁 {{ guide.views ?? 0 }}</span>
            <span title="收藏量">⭐ {{ guide.favoriteCount ?? 0 }}</span>
          </div>
        </div>
      </div>
    </router-link>

    <div v-if="$slots.actions" class="guide-actions">
      <slot name="actions" />
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import CoverImage from '@/components/CoverImage.vue'
import { budgetLevelLabel, guideStatusLabel } from '@/utils/enums'

const props = defineProps({
  guide: { type: Object, required: true },
  showStatus: { type: Boolean, default: false }
})

const tags = computed(() => (Array.isArray(props.guide.tags) ? props.guide.tags : []))
const visibleTags = computed(() => tags.value.slice(0, 2))
const moreTagCount = computed(() => Math.max(0, tags.value.length - 2))
const daysNumber = computed(() => Number(props.guide.days) || 0)

const authorName = computed(() => {
  const g = props.guide
  return (g.author && g.author.nickname) || g.authorNickname || '旅行者'
})
const authorAvatar = computed(() => {
  const g = props.guide
  return (g.author && g.author.avatar) || g.authorAvatar || ''
})
const authorInitial = computed(() => authorName.value.slice(0, 1).toUpperCase())

const statusKey = computed(() => String(props.guide.status || 'PENDING').toLowerCase())
const statusText = computed(() => guideStatusLabel(props.guide.status, '未知状态'))
</script>

<style scoped>
.guide-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.guide-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 36px rgba(10, 70, 125, 0.13);
}

.guide-link {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  color: inherit;
}

.guide-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: #e6f4ff;
}

.guide-cover :deep(.cover-media) {
  position: absolute;
  inset: 0;
}

.guide-cover :deep(.cover-media img) {
  transition: transform 0.45s ease;
}

.guide-card:hover .guide-cover :deep(.cover-media img) {
  transform: scale(1.04);
}

.guide-card:hover .guide-cover :deep(.cover-emoji) {
  transform: scale(1.08) rotate(-5deg);
}

.status-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  z-index: 2;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  line-height: 1.7;
  color: #ffffff;
  background: #ffb020;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
}

.status-badge.is-published {
  background: #0f8fe6;
}

.status-badge.is-rejected {
  background: #e63946;
}

.days-badge {
  position: absolute;
  right: 10px;
  bottom: 10px;
  z-index: 2;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  line-height: 1.7;
  color: #ffffff;
  background: rgba(16, 40, 66, 0.58);
  backdrop-filter: blur(4px);
}

.guide-body {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 16px 18px;
}

.guide-title {
  display: -webkit-box;
  min-height: 3em;
  margin: 0 0 8px;
  overflow: hidden;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.5;
  color: var(--tg-text);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.guide-summary {
  display: -webkit-box;
  min-height: 3.5em;
  margin: 0 0 12px;
  overflow: hidden;
  font-size: 13px;
  line-height: 1.75;
  color: var(--tg-text-secondary);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.guide-summary.is-empty {
  color: var(--tg-text-muted);
}

.guide-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  max-height: 54px;
  margin-bottom: 12px;
  overflow: hidden;
}

.guide-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px dashed rgba(15, 143, 230, 0.14);
}

.guide-author {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
}

.guide-author :deep(.el-avatar) {
  flex-shrink: 0;
  font-size: 12px;
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #0f8fe6, #5fb9f3);
}

.author-name {
  max-width: 110px;
  overflow: hidden;
  font-size: 13px;
  color: var(--tg-text-secondary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.guide-stats {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--tg-text-muted);
  white-space: nowrap;
}

.guide-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
  padding: 10px 16px;
  background: #fbfeff;
  border-top: 1px solid rgba(15, 143, 230, 0.08);
}

.guide-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}
</style>
