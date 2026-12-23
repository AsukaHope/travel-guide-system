<template>
  <div v-if="isDemo" class="demo-banner">
    <span>🧪 GitHub Pages 静态演示版：数据保存在你的浏览器本地，由内置模拟接口驱动（非真实后端）。</span>
    <span class="demo-accounts">体验账号：demo / 123456（用户）　admin / admin123（管理员）</span>
  </div>
  <router-view />
</template>

<script setup>
const isDemo = import.meta.env.VITE_DEMO === 'true'
</script>

<style>
.demo-banner {
  position: sticky;
  top: 0;
  z-index: 3000;
  display: flex;
  flex-wrap: wrap;
  gap: 6px 18px;
  justify-content: center;
  align-items: center;
  padding: 8px 16px;
  font-size: 13px;
  color: #7a4a00;
  background: linear-gradient(90deg, #fff7e0, #ffeccc);
  border-bottom: 1px solid #ffd58a;
  text-align: center;
}
.demo-banner .demo-accounts {
  font-weight: 600;
  white-space: nowrap;
}
</style>
