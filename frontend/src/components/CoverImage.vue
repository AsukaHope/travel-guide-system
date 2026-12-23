<template>
  <div class="cover-media" :style="{ background: gradient }">
    <img
      v-if="imageSrc && !failed"
      :src="imageSrc"
      :alt="alt || '封面图'"
      loading="lazy"
      @error="failed = true"
    />
    <div v-else class="cover-placeholder" aria-hidden="true">
      <span class="cover-emoji">{{ emoji }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { placeholderEmoji, placeholderGradient } from '@/utils/cover'

const props = defineProps({
  image: { type: String, default: '' },
  alt: { type: String, default: '' },
  seed: { type: String, default: '' }
})

const failed = ref(false)
const imageSrc = computed(() => (props.image || '').trim())
const seedText = computed(() => props.seed || props.alt || '任意门')
const gradient = computed(() => placeholderGradient(seedText.value))
const emoji = computed(() => placeholderEmoji(seedText.value))

// 封面地址变化时重新尝试加载
watch(
  () => props.image,
  () => {
    failed.value = false
  }
)
</script>

<style scoped>
.cover-media {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background-size: cover;
}

.cover-media img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.cover-placeholder::before {
  content: "";
  position: absolute;
  top: -24%;
  right: -12%;
  width: 62%;
  aspect-ratio: 1;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
}

.cover-placeholder::after {
  content: "";
  position: absolute;
  bottom: -26%;
  left: -10%;
  width: 48%;
  aspect-ratio: 1;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.18);
}

.cover-emoji {
  position: relative;
  z-index: 1;
  font-size: var(--cover-emoji-size, clamp(36px, 5vw, 56px));
  line-height: 1;
  filter: drop-shadow(0 6px 10px rgba(0, 0, 0, 0.18));
  transition: transform 0.3s ease;
}
</style>
