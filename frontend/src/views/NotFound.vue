<template>
  <div class="not-found-page">
    <div class="nf-card">
      <div class="nf-art" aria-hidden="true">
        <span class="nf-compass">🚪</span>
        <span class="nf-404">404</span>
      </div>
      <h1>哎呀，这扇任意门打不开啦</h1>
      <p>你访问的页面不存在，或者已经被移到别的地方。不如换条路，继续探索吧。</p>
      <div class="nf-actions">
        <el-button type="primary" round size="large" @click="router.push('/')">返回首页</el-button>
        <el-button round size="large" @click="router.push('/guides')">看看攻略</el-button>
      </div>
      <router-link to="/" class="nf-brand">🚪 任意门 · 旅游攻略系统</router-link>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style scoped>
.not-found-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 30px 16px;
  background:
    radial-gradient(circle at 15% 12%, rgba(56, 182, 255, 0.2), transparent 40%),
    radial-gradient(circle at 86% 88%, rgba(230, 57, 70, 0.16), transparent 42%),
    #eef8ff;
}

.nf-card {
  width: 100%;
  max-width: 560px;
  padding: 44px 34px 34px;
  text-align: center;
  background: #ffffff;
  border: 2px solid rgba(15, 143, 230, 0.18);
  border-radius: 26px;
  box-shadow: 0 28px 70px rgba(13, 82, 130, 0.14);
}

.nf-art {
  position: relative;
  width: 220px;
  height: 150px;
  margin: 0 auto 14px;
}

.nf-compass {
  position: absolute;
  top: 4px;
  left: 14px;
  font-size: 78px;
  line-height: 1;
  filter: drop-shadow(0 12px 16px rgba(0, 0, 0, 0.14));
  animation: nf-float 4.5s ease-in-out infinite;
}

.nf-404 {
  position: absolute;
  right: 4px;
  bottom: 0;
  font-size: 108px;
  font-weight: 900;
  line-height: 1;
  letter-spacing: 2px;
  color: transparent;
  background: linear-gradient(135deg, #0a6fc4, #4ec3ff);
  -webkit-background-clip: text;
  background-clip: text;
}

@keyframes nf-float {
  0%,
  100% {
    transform: translateY(0) rotate(-6deg);
  }
  50% {
    transform: translateY(-10px) rotate(4deg);
  }
}

.nf-card h1 {
  margin: 0 0 10px;
  font-size: 26px;
  font-weight: 800;
  color: var(--tg-text);
}

.nf-card p {
  max-width: 380px;
  margin: 0 auto 24px;
  font-size: 14px;
  line-height: 1.85;
  color: var(--tg-text-secondary);
}

.nf-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 12px;
}

.nf-actions .el-button {
  margin-left: 0;
  min-width: 120px;
}

.nf-brand {
  display: inline-block;
  margin-top: 26px;
  font-size: 13px;
  color: var(--tg-text-muted);
}

.nf-brand:hover {
  color: var(--tg-primary);
}

@media (max-width: 480px) {
  .nf-card {
    padding: 30px 20px 26px;
  }

  .nf-art {
    transform: scale(0.86);
  }

  .nf-card h1 {
    font-size: 22px;
  }
}
</style>
