<template>
  <article class="scenic-card tg-card">
    <router-link
      :to="`/scenic/${scenic.id}`"
      class="scenic-link"
      :aria-label="`查看景区：${scenic.name || '未命名景区'}`"
    >
      <div class="scenic-cover">
        <CoverImage :image="scenic.coverImage || ''" :alt="scenic.name || '景区封面'" :seed="scenic.name || scenic.region || '景区'" />
        <span v-if="scenic.region" class="scenic-region">📍 {{ scenic.region }}</span>
      </div>

      <div class="scenic-body">
        <div class="scenic-head">
          <h3 class="scenic-name">{{ scenic.name || '未命名景区' }}</h3>
          <span v-if="categoryName" class="tg-chip">{{ categoryName }}</span>
        </div>

        <p class="scenic-summary">{{ scenic.summary || '暂无景区介绍，点击查看详情。' }}</p>

        <div class="scenic-tags">
          <span v-for="tag in tags" :key="tag.id ?? tag.name" class="tg-chip is-plain"># {{ tag.name }}</span>
        </div>

        <div class="scenic-meta">
          <span class="meta-left" :title="scenic.openTime || ''">🕒 {{ openTime || '开放时间以景区公告为准' }}</span>
          <span class="meta-views">👁 {{ scenic.views ?? 0 }}</span>
        </div>
      </div>
    </router-link>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import CoverImage from '@/components/CoverImage.vue'

const props = defineProps({
  scenic: { type: Object, required: true },
  categoryName: { type: String, default: '' }
})

const tags = computed(() => (Array.isArray(props.scenic.tags) ? props.scenic.tags : []).slice(0, 3))
const openTime = computed(() => (props.scenic.openTime || '').trim())
</script>

<style scoped>
.scenic-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.scenic-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 36px rgba(10, 70, 125, 0.13);
}

.scenic-link {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  color: inherit;
}

.scenic-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: #e6f4ff;
}

.scenic-cover :deep(.cover-media) {
  position: absolute;
  inset: 0;
}

.scenic-cover :deep(.cover-media img) {
  transition: transform 0.45s ease;
}

.scenic-card:hover .scenic-cover :deep(.cover-media img) {
  transform: scale(1.04);
}

.scenic-card:hover .scenic-cover :deep(.cover-emoji) {
  transform: scale(1.08) rotate(4deg);
}

.scenic-region {
  position: absolute;
  left: 10px;
  bottom: 10px;
  z-index: 2;
  max-width: calc(100% - 20px);
  padding: 2px 10px;
  overflow: hidden;
  border-radius: 999px;
  font-size: 12px;
  line-height: 1.7;
  color: #ffffff;
  text-overflow: ellipsis;
  white-space: nowrap;
  background: rgba(16, 40, 66, 0.58);
  backdrop-filter: blur(6px);
}

.scenic-body {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 16px 18px 18px;
}

.scenic-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
}

.scenic-name {
  display: -webkit-box;
  margin: 0;
  overflow: hidden;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.5;
  color: var(--tg-text);
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.scenic-head .tg-chip {
  flex-shrink: 0;
  margin-top: 3px;
}

.scenic-summary {
  display: -webkit-box;
  min-height: 3.5em;
  margin: 0 0 10px;
  overflow: hidden;
  font-size: 13px;
  line-height: 1.75;
  color: var(--tg-text-secondary);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.scenic-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 24px;
  max-height: 54px;
  margin-bottom: 12px;
  overflow: hidden;
}

.scenic-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px dashed rgba(15, 143, 230, 0.14);
  font-size: 12px;
  color: var(--tg-text-muted);
}

.meta-left {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta-views {
  flex-shrink: 0;
  white-space: nowrap;
}
</style>
