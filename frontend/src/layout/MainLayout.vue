<template>
  <div class="app-shell">
    <header class="site-header">
      <div class="tg-container header-inner">
        <router-link to="/" class="brand" aria-label="任意门首页">
          <span class="brand-mark" aria-hidden="true">🚪</span>
          <span class="brand-text">
            <strong>任意门</strong>
            <small>推开任意门，去想去的地方</small>
          </span>
        </router-link>

        <nav class="main-nav" aria-label="主导航">
          <router-link
            v-for="item in navItems"
            :key="item.label"
            :to="item.to"
            class="nav-link"
            :class="{ 'is-active': isActive(item) }"
          >
            {{ item.label }}
          </router-link>
        </nav>

        <div class="header-actions">
          <template v-if="userStore.isLogin">
            <el-dropdown trigger="click" @command="handleCommand">
              <button type="button" class="user-trigger" aria-label="用户菜单">
                <el-avatar :size="32" :src="userStore.user?.avatar || undefined">{{ avatarText }}</el-avatar>
                <span class="user-name">{{ userStore.nickname }}</span>
                <span class="caret" aria-hidden="true">▾</span>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="/profile">👤 个人中心</el-dropdown-item>
                  <el-dropdown-item command="/favorites">⭐ 我的收藏</el-dropdown-item>
                  <el-dropdown-item command="/my-guides">📚 我发布的</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="/admin" divided>🛠️ 管理后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button text class="login-btn" @click="router.push('/login')">登录</el-button>
            <el-button type="primary" round @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view v-slot="{ Component }">
        <component :is="Component" :key="route.path" />
      </router-view>
    </main>

    <footer class="site-footer">
      <div class="tg-container footer-grid">
        <div class="footer-brand">
          <div class="footer-logo"><span aria-hidden="true">🚪</span> 任意门</div>
          <p>推开任意门，记录旅途中的风景与故事。</p>
        </div>
        <div class="footer-col">
          <h4>发现</h4>
          <router-link to="/guides">精选攻略</router-link>
          <router-link to="/scenic">热门景区</router-link>
          <router-link to="/guide/new">发布攻略</router-link>
        </div>
        <div class="footer-col">
          <h4>我的</h4>
          <router-link to="/favorites">我的收藏</router-link>
          <router-link to="/my-guides">我发布的攻略</router-link>
          <router-link to="/profile">个人中心</router-link>
        </div>
        <div class="footer-col">
          <h4>关于任意门</h4>
          <p class="footer-note">毕业设计 · 基于 Spring Boot 与 Vue 的旅游攻略系统</p>
          <p class="footer-note">发现 · 记录 · 分享</p>
        </div>
      </div>
      <div class="footer-bottom">© {{ year }} 任意门 · 用心记录每一段旅程</div>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const navItems = [
  { label: '首页', to: '/', match: (path) => path === '/' },
  {
    label: '攻略',
    to: '/guides',
    match: (path) =>
      path === '/guides' ||
      (path.startsWith('/guide/') && !path.startsWith('/guide/new') && !path.startsWith('/guide/edit/'))
  },
  { label: '景区', to: '/scenic', match: (path) => path.startsWith('/scenic') },
  {
    label: '发布攻略',
    to: '/guide/new',
    match: (path) => path === '/guide/new' || path.startsWith('/guide/edit/')
  },
  {
    label: '我的',
    to: '/profile',
    match: (path) => ['/profile', '/favorites', '/my-guides'].includes(path)
  }
]

const avatarText = computed(() => userStore.nickname.slice(0, 1).toUpperCase())
const year = new Date().getFullYear()

function isActive(item) {
  return item.match(route.path)
}

function handleCommand(command) {
  if (command === 'logout') {
    confirmLogout()
    return
  }
  if (typeof command === 'string') router.push(command)
}

function confirmLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '退出登录', {
    confirmButtonText: '退出',
    cancelButtonText: '再想想',
    type: 'warning'
  })
    .then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      if (route.meta.requiresAuth || route.meta.requiresAdmin) router.push('/')
    })
    .catch(() => {})
}

onMounted(async () => {
  // 已有 token 时刷新一次用户信息（登录失效由响应拦截器统一处理）
  if (userStore.isLogin) {
    try {
      await userStore.fetchMe()
    } catch (e) {
      // 忽略：拦截器已提示错误，401 时会清理登录态并跳转
    }
  }
})
</script>

<style scoped>
.app-shell {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(255, 255, 255, 0.92);
  border-bottom: 1px solid rgba(15, 143, 230, 0.1);
  backdrop-filter: blur(12px);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 28px;
  height: 68px;
}

.brand {
  display: inline-flex;
  flex-shrink: 0;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  position: relative;
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  font-size: 22px;
  background: linear-gradient(135deg, #0f8fe6, #5fb9f3);
  border: 2px solid #0a6fc4;
  box-shadow: 0 6px 14px rgba(15, 143, 230, 0.25);
}

/* 哆啦A梦风格的小铃铛 */
.brand-mark::after {
  content: "🔔";
  position: absolute;
  top: -7px;
  right: -7px;
  font-size: 13px;
  line-height: 1;
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-text strong {
  font-size: 22px;
  font-weight: 800;
  line-height: 1.1;
  letter-spacing: 2px;
  color: var(--tg-text);
}

.brand-text small {
  margin-top: 2px;
  font-size: 11px;
  letter-spacing: 0.4px;
  color: var(--tg-text-muted);
  white-space: nowrap;
}

.main-nav {
  display: flex;
  flex: 1;
  align-items: center;
  gap: 4px;
}

.nav-link {
  padding: 8px 14px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  color: var(--tg-text-secondary);
  white-space: nowrap;
  transition: color 0.2s ease, background 0.2s ease;
}

.nav-link:hover {
  color: var(--tg-primary);
  background: var(--tg-primary-soft);
}

.nav-link.is-active {
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #0f8fe6, #38b6ff);
  box-shadow: 0 6px 14px rgba(15, 143, 230, 0.28);
  border-radius: 999px;
}

.header-actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px 4px 5px;
  border: 0;
  border-radius: 999px;
  color: var(--tg-text);
  background: transparent;
  cursor: pointer;
  transition: background 0.2s ease;
}

.user-trigger:hover {
  background: var(--tg-primary-soft);
}

.user-trigger :deep(.el-avatar) {
  flex-shrink: 0;
  font-size: 13px;
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #0f8fe6, #5fb9f3);
}

.user-name {
  max-width: 110px;
  overflow: hidden;
  font-size: 14px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.caret {
  font-size: 12px;
  color: var(--tg-text-muted);
}

.login-btn {
  font-weight: 600;
}

.site-main {
  flex: 1;
  padding: 28px 0 60px;
}

.site-footer {
  margin-top: auto;
  padding-top: 40px;
  background: #ffffff;
  border-top: 1px solid var(--tg-border);
}

.footer-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr 1.4fr;
  gap: 28px;
  padding-bottom: 28px;
}

.footer-logo {
  margin-bottom: 10px;
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 1px;
  color: var(--tg-text);
}

.footer-brand p {
  max-width: 300px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--tg-text-secondary);
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-width: 0;
}

.footer-col h4 {
  margin: 0 0 4px;
  font-size: 15px;
  font-weight: 700;
  color: var(--tg-text);
}

.footer-col a {
  width: fit-content;
  font-size: 14px;
  color: var(--tg-text-secondary);
  transition: color 0.2s ease;
}

.footer-col a:hover {
  color: var(--tg-primary);
}

.footer-note {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: var(--tg-text-muted);
}

.footer-bottom {
  padding: 16px;
  font-size: 13px;
  text-align: center;
  color: var(--tg-text-muted);
  border-top: 1px solid var(--tg-border);
}

@media (max-width: 900px) {
  .header-inner {
    flex-wrap: wrap;
    gap: 6px 12px;
    height: auto;
    min-height: 60px;
    padding-top: 10px;
    padding-bottom: 8px;
  }

  .brand-mark {
    width: 34px;
    height: 34px;
    border-radius: 11px;
    font-size: 18px;
  }

  .brand-text strong {
    font-size: 20px;
  }

  .brand-text small {
    display: none;
  }

  .main-nav {
    order: 3;
    flex: 1 0 100%;
    gap: 0;
    overflow-x: auto;
    padding-bottom: 2px;
    scrollbar-width: none;
  }

  .main-nav::-webkit-scrollbar {
    display: none;
  }

  .nav-link {
    padding: 6px 10px;
    font-size: 14px;
    border-radius: 8px;
  }

  .user-name {
    max-width: 76px;
  }

  .footer-grid {
    grid-template-columns: 1fr 1fr;
  }

  .footer-brand {
    grid-column: 1 / -1;
  }
}

@media (max-width: 640px) {
  .site-main {
    padding: 20px 0 44px;
  }

  .footer-grid {
    gap: 22px 18px;
  }
}

@media (max-width: 460px) {
  .footer-grid {
    grid-template-columns: 1fr;
  }

  .header-actions {
    gap: 2px;
  }
}
</style>
