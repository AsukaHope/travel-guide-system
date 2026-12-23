<template>
  <nav class="admin-nav" aria-label="管理后台导航">
    <router-link
      v-for="item in navItems"
      :key="item.to"
      :to="item.to"
      class="admin-nav-link"
      :class="{ 'is-active': isActive(item) }"
    >
      <span aria-hidden="true">{{ item.icon }}</span>{{ item.label }}
    </router-link>
  </nav>
</template>

<script setup>
import { useRoute } from 'vue-router'

const route = useRoute()

const navItems = [
  { to: '/admin', label: '数据概览', icon: '📊', exact: true },
  { to: '/admin/audit', label: '攻略审核', icon: '🛡️' },
  { to: '/admin/manage', label: '内容管理', icon: '🧰' }
]

function isActive(item) {
  return item.exact ? route.path === item.to : route.path.startsWith(item.to)
}
</script>

<style scoped>
.admin-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 20px;
  padding: 8px;
  background: #ffffff;
  border: 1px solid rgba(22, 160, 133, 0.08);
  border-radius: 14px;
  box-shadow: var(--tg-shadow);
}

.admin-nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 16px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--tg-text-secondary);
  transition: all 0.2s ease;
}

.admin-nav-link:hover {
  color: var(--tg-primary);
  background: var(--tg-primary-soft);
}

.admin-nav-link.is-active {
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #16a085, #2bb99f);
  box-shadow: 0 6px 14px rgba(22, 160, 133, 0.25);
}

@media (max-width: 640px) {
  .admin-nav-link {
    flex: 1;
    justify-content: center;
    padding: 8px 10px;
    font-size: 13px;
  }
}
</style>
