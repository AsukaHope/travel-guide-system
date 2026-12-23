<template>
  <AuthShell
    title="欢迎回来"
    subtitle="登录任意门，继续发现旅途中的灵感"
    aside-title="推开任意门，去看看世界"
    aside-text="从口袋掏出勇气，推开任意门，把沿途的风景写成攻略。"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      class="auth-form"
      @submit.prevent="handleSubmit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username" clearable>
          <template #prefix><span class="input-emoji" aria-hidden="true">👤</span></template>
        </el-input>
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="请输入密码"
          autocomplete="current-password"
        >
          <template #prefix><span class="input-emoji" aria-hidden="true">🔒</span></template>
        </el-input>
      </el-form-item>

      <el-button class="auth-submit" type="primary" native-type="submit" :loading="submitting">
        {{ submitting ? '登录中…' : '登录' }}
      </el-button>
    </el-form>

    <div class="auth-switch">
      还没有账号？<router-link :to="registerLink">立即注册</router-link>
    </div>

    <div class="auth-hint">
      <div><strong>演示账号</strong>：点击下方按钮即可自动填入</div>
      <div class="demo-row">
        <button type="button" class="demo-chip" @click="fillDemo('demo', '123456')">演示用户 demo / 123456</button>
        <button type="button" class="demo-chip" @click="fillDemo('admin', 'admin123')">管理员 admin / admin123</button>
      </div>
    </div>
  </AuthShell>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/AuthShell.vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [
    { required: true, whitespace: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, message: '用户名至少 3 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' }
  ]
}

const registerLink = computed(() => {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  return redirect ? { path: '/register', query: { redirect } } : { path: '/register' }
})

function safeRedirect() {
  const redirect = route.query.redirect
  if (
    typeof redirect === 'string' &&
    redirect.startsWith('/') &&
    !redirect.startsWith('//') &&
    !redirect.startsWith('/login') &&
    !redirect.startsWith('/register')
  ) {
    return redirect
  }
  return null
}

function fillDemo(username, password) {
  form.username = username
  form.password = password
  if (formRef.value) formRef.value.clearValidate()
}

async function handleSubmit() {
  if (submitting.value || !formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    await userStore.loginAction({ username: form.username.trim(), password: form.password })
    ElMessage.success('登录成功，欢迎回来！')
    const target = safeRedirect() || (userStore.isAdmin ? '/admin' : '/')
    await router.replace(target)
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.input-emoji {
  font-size: 15px;
  opacity: 0.75;
}

.auth-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.auth-form :deep(.el-form-item__label) {
  padding-bottom: 4px;
  font-weight: 600;
  color: var(--tg-text-secondary);
}

.auth-submit {
  width: 100%;
  height: 44px;
  margin-top: 4px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 2px;
}

.auth-switch {
  margin-top: 18px;
  text-align: center;
  font-size: 14px;
  color: var(--tg-text-secondary);
}

.auth-switch a {
  margin-left: 4px;
  font-weight: 600;
  color: var(--tg-primary);
}

.auth-switch a:hover {
  text-decoration: underline;
}

.auth-hint {
  margin-top: 22px;
  padding: 12px 14px;
  border: 1px dashed rgba(15, 143, 230, 0.3);
  border-radius: 12px;
  font-size: 12px;
  line-height: 1.9;
  color: var(--tg-text-secondary);
  background: #f4fbff;
}

.demo-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 6px;
}

.demo-chip {
  padding: 4px 10px;
  border: 1px solid rgba(15, 143, 230, 0.25);
  border-radius: 8px;
  font-size: 12px;
  color: var(--tg-primary);
  background: #ffffff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.demo-chip:hover {
  background: var(--tg-primary-soft);
}
</style>
