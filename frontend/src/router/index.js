import { createRouter, createWebHistory, createWebHashHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import MainLayout from '@/layout/MainLayout.vue'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: MainLayout,
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'guides',
        name: 'guides',
        component: () => import('@/views/GuideList.vue'),
        meta: { title: '攻略' }
      },
      {
        path: 'guide/new',
        name: 'guide-new',
        component: () => import('@/views/GuideEdit.vue'),
        meta: { title: '发布攻略', requiresAuth: true }
      },
      {
        path: 'guide/edit/:id',
        name: 'guide-edit',
        component: () => import('@/views/GuideEdit.vue'),
        meta: { title: '编辑攻略', requiresAuth: true }
      },
      {
        path: 'guide/:id',
        name: 'guide-detail',
        component: () => import('@/views/GuideDetail.vue'),
        meta: { title: '攻略详情' }
      },
      {
        path: 'scenic',
        name: 'scenic-list',
        component: () => import('@/views/ScenicList.vue'),
        meta: { title: '景区' }
      },
      {
        path: 'scenic/:id',
        name: 'scenic-detail',
        component: () => import('@/views/ScenicDetail.vue'),
        meta: { title: '景区详情' }
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'favorites',
        name: 'favorites',
        component: () => import('@/views/MyFavorites.vue'),
        meta: { title: '我的收藏', requiresAuth: true }
      },
      {
        path: 'my-guides',
        name: 'my-guides',
        component: () => import('@/views/MyGuides.vue'),
        meta: { title: '我发布的攻略', requiresAuth: true }
      },
      {
        path: 'admin',
        name: 'admin',
        component: () => import('@/views/AdminDashboard.vue'),
        meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'admin/audit',
        name: 'admin-audit',
        component: () => import('@/views/AdminAudit.vue'),
        meta: { title: '攻略审核', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'admin/manage',
        name: 'admin-manage',
        component: () => import('@/views/AdminManage.vue'),
        meta: { title: '内容管理', requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', guestOnly: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面未找到' }
  }
]

// GitHub Pages 静态演示使用 hash 路由（无需服务端重写规则）；本地开发/部署仍用 history 路由
const routerHistory = import.meta.env.VITE_DEMO === 'true' ? createWebHashHistory() : createWebHistory()

const router = createRouter({
  history: routerHistory,
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, top: 88 }
    return { top: 0 }
  }
})

// 全局前置守卫：登录校验 + 管理员角色校验
router.beforeEach((to) => {
  const userStore = useUserStore()

  if (to.meta.requiresAdmin) {
    if (!userStore.isLogin) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (!userStore.isAdmin) {
      ElMessage.warning('无权限访问管理后台')
      return { path: '/' }
    }
    return true
  }

  if (to.meta.requiresAuth && !userStore.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 已登录用户不再进入登录/注册页
  if (to.meta.guestOnly && userStore.isLogin) {
    return { path: '/' }
  }

  return true
})

router.afterEach((to) => {
  const baseTitle = '旅迹 · 旅游攻略系统'
  document.title = to.meta && to.meta.title ? `${to.meta.title} · 旅迹` : baseTitle
})

export default router
