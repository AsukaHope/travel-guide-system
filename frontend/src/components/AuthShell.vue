<template>
  <div class="auth-page">
    <div class="auth-card">
      <aside class="auth-aside">
        <router-link to="/" class="auth-brand" aria-label="返回任意门首页">
          <span class="auth-brand-mark">🚪</span>
          <span>任意门</span>
        </router-link>

        <div class="auth-art" aria-hidden="true">
          <span class="art-pin pin-1">🏔️</span>
          <span class="art-pin pin-2">🏝️</span>
          <span class="art-pin pin-3">🎒</span>
          <span class="art-pin pin-4">🔔</span>
          <DoraMascot class="art-dora" />
        </div>

        <div class="auth-aside-text">
          <h2>{{ asideTitle }}</h2>
          <p>{{ asideText }}</p>
          <ul class="auth-points">
            <li><span aria-hidden="true">🗺️</span>发现值得去的远方</li>
            <li><span aria-hidden="true">📖</span>收藏别人的旅行故事</li>
            <li><span aria-hidden="true">✍️</span>写下属于你的攻略</li>
          </ul>
        </div>

        <div class="auth-aside-foot">任意门 · 旅游攻略系统</div>
      </aside>

      <section class="auth-main">
        <router-link to="/" class="auth-back">← 返回首页</router-link>
        <div class="auth-heading">
          <p class="auth-eyebrow">你好，旅行者</p>
          <h1>{{ title }}</h1>
          <p v-if="subtitle" class="auth-sub">{{ subtitle }}</p>
        </div>
        <slot />
      </section>
    </div>
    <p class="auth-copyright">© {{ year }} 任意门 · 记录旅途，分享攻略</p>
  </div>
</template>

<script setup>
import DoraMascot from '@/components/DoraMascot.vue'

defineProps({
  title: { type: String, default: '你好，旅行者' },
  subtitle: { type: String, default: '' },
  asideTitle: { type: String, default: '推开任意门，去看看世界' },
  asideText: { type: String, default: '从口袋掏出勇气，推开任意门，把沿途的风景写成攻略。' }
})

const year = new Date().getFullYear()
</script>

<style scoped>
.auth-page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 32px 16px 20px;
  background:
    radial-gradient(circle at 12% 8%, rgba(56, 182, 255, 0.18), transparent 40%),
    radial-gradient(circle at 88% 90%, rgba(230, 57, 70, 0.14), transparent 42%),
    #eef8ff;
}

.auth-card {
  display: grid;
  grid-template-columns: 1.02fr 1fr;
  width: 100%;
  max-width: 980px;
  overflow: hidden;
  background: #ffffff;
  border-radius: 26px;
  box-shadow: 0 28px 70px rgba(13, 82, 130, 0.16);
}

.auth-aside {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 560px;
  padding: 40px 36px;
  overflow: hidden;
  color: #ffffff;
  background: linear-gradient(150deg, #0a6fc4 0%, #1b9df0 45%, #58c7ff 100%);
}

.auth-aside::before {
  content: "";
  position: absolute;
  top: -140px;
  right: -120px;
  width: 340px;
  height: 340px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.auth-aside::after {
  content: "";
  position: absolute;
  bottom: -160px;
  left: -130px;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.1);
}

.auth-brand {
  position: relative;
  z-index: 1;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  width: fit-content;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: 3px;
  color: #ffffff;
}

.auth-brand-mark {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 14px;
  font-size: 22px;
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(4px);
}

.auth-art {
  position: relative;
  z-index: 1;
  height: 190px;
  margin: 26px 0 8px;
}

.art-dora {
  position: absolute;
  top: 20%;
  left: 0;
  right: 0;
  width: 136px;
  margin: 0 auto;
  filter: drop-shadow(0 16px 22px rgba(0, 0, 0, 0.22));
  animation: tg-float 5.5s ease-in-out infinite;
}

.art-pin {
  position: absolute;
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  border-radius: 16px;
  font-size: 26px;
  background: rgba(255, 255, 255, 0.16);
  backdrop-filter: blur(6px);
  animation: tg-float 5.5s ease-in-out infinite;
}

.pin-1 {
  top: 6%;
  left: 6%;
  animation-delay: 0.2s;
}

.pin-2 {
  top: 0;
  right: 4%;
  animation-delay: 0.9s;
}

.pin-3 {
  bottom: 0;
  left: 12%;
  width: 44px;
  height: 44px;
  font-size: 22px;
  animation-delay: 1.4s;
}

.pin-4 {
  right: 10%;
  bottom: 6%;
  width: 46px;
  height: 46px;
  font-size: 22px;
  animation-delay: 0.6s;
}

@keyframes tg-float {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-9px);
  }
}

.auth-aside-text {
  position: relative;
  z-index: 1;
}

.auth-aside-text h2 {
  margin: 0 0 10px;
  font-size: 26px;
  letter-spacing: 1px;
  color: #ffffff;
}

.auth-aside-text p {
  margin: 0 0 20px;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.82);
}

.auth-points {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin: 0;
  padding: 0;
  list-style: none;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.auth-points li {
  display: flex;
  align-items: center;
  gap: 8px;
}

.auth-points span {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 9px;
  font-size: 14px;
  background: rgba(255, 255, 255, 0.14);
}

.auth-aside-foot {
  position: relative;
  z-index: 1;
  margin-top: auto;
  padding-top: 22px;
  font-size: 12px;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.55);
}

.auth-main {
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
  padding: 44px 46px 40px;
}

.auth-back {
  width: fit-content;
  margin-bottom: 26px;
  font-size: 13px;
  color: var(--tg-text-muted);
  transition: color 0.2s ease;
}

.auth-back:hover {
  color: var(--tg-primary);
}

.auth-heading {
  margin-bottom: 22px;
}

.auth-eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 2px;
  color: var(--tg-primary);
}

.auth-heading h1 {
  margin: 0 0 8px;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: 1px;
  color: var(--tg-text);
}

.auth-sub {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: var(--tg-text-secondary);
}

.auth-copyright {
  margin: 22px 0 0;
  font-size: 12px;
  text-align: center;
  color: var(--tg-text-muted);
}

@media (max-width: 860px) {
  .auth-card {
    grid-template-columns: 1fr;
    max-width: 520px;
  }

  .auth-aside {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    min-height: 0;
    padding: 20px 24px;
  }

  .auth-art,
  .auth-aside-text,
  .auth-aside-foot {
    display: none;
  }

  .auth-main {
    padding: 30px 26px 32px;
  }

  .auth-back {
    margin-bottom: 18px;
  }

  .auth-heading h1 {
    font-size: 26px;
  }
}
</style>
