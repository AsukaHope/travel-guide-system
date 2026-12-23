<template>
  <div class="skeleton-grid" aria-hidden="true">
    <div v-for="n in count" :key="n" class="skeleton-card tg-card">
      <div class="sk-cover shimmer"></div>
      <div class="sk-body">
        <div class="sk-line shimmer" style="width: 82%; height: 20px"></div>
        <div class="sk-line shimmer" style="width: 100%"></div>
        <div class="sk-line shimmer" style="width: 64%"></div>
        <div class="sk-foot">
          <div class="sk-avatar shimmer"></div>
          <div class="sk-line shimmer" style="width: 30%; margin: 0"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  count: { type: Number, default: 3 }
})
</script>

<style scoped>
.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}

.skeleton-card {
  overflow: hidden;
}

.sk-cover {
  width: 100%;
  aspect-ratio: 16 / 10;
}

.sk-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px 16px 18px;
}

.sk-line {
  height: 12px;
  border-radius: 6px;
}

.sk-foot {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
}

.sk-avatar {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  border-radius: 50%;
}

.shimmer {
  background: linear-gradient(90deg, #eef5f3 25%, #f8fcfb 37%, #eef5f3 63%);
  background-size: 400% 100%;
  animation: tg-shimmer 1.4s ease infinite;
}

@keyframes tg-shimmer {
  0% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0 50%;
  }
}

@media (max-width: 960px) {
  .skeleton-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
  }
}

@media (max-width: 640px) {
  .skeleton-grid {
    grid-template-columns: 1fr;
  }
}
</style>
