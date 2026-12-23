<template>
  <AuthShell
    title="加入旅迹"
    subtitle="注册一个账号，记录并分享你的旅行故事"
    aside-title="把走过的路，写成别人的光"
    aside-text="每一次出发都值得被记录，每一篇攻略都可能点亮别人的旅程。"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      class="auth-form register-form"
      @submit.prevent="handleSubmit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="3-20 位字母、数字或下划线" autocomplete="username" clearable>
          <template #prefix><span class="input-emoji" aria-hidden="true">👤</span></template>
        </el-input>
      </el-form-item>

      <div class="form-two-col">
        <el-form-item label="昵称（选填）" prop="nickname">
          <el-input v-model="form.nickname" maxlength="30" placeholder="大家怎么称呼你？" autocomplete="nickname">
            <template #prefix><span class="input-emoji" aria-hidden="true">🏷️</span></template>
          </el-input>
        </el-form-item>
        <el-form-item label="邮箱（选填）" prop="email">
          <el-input v-model="form.email" maxlength="100" placeholder="name@example.com" autocomplete="email">
            <template #prefix><span class="input-emoji" aria-hidden="true">📧</span></template>
          </el-input>
        </el-form-item>
      </div>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="至少 6 位，建议字母与数字组合"
          autocomplete="new-password"
        >
          <template #prefix><span class="input-emoji" aria-hidden="true">🔒</span></template>
        </el-input>
      </el-form-item>

      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          type="password"
          show-password
          placeholder="请再次输入密码"
          autocomplete="new-password"
        >
          <template #prefix><span class="input-emoji" aria-hidden="true">🔐</span></template>
        </el-input>
      </el-form-item>

      <el-button class="auth-submit" type="primary" native-type="submit" :loading="submitting">
        {{ submitting ? '注册中…' : '注册并登录' }}
      </el-button>
    </el-form>

    <div class="auth-switch">
      已有账号？<router-link :to="loginLink">立即登录</router-link>
    </div>
    <p class="auth-agreement">注册即表示遵守社区规范，发布真实、友善的旅行内容。</p>
  </AuthShell>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/AuthShell.vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: ''
})

function validateEmail(rule, value, callback) {
  if (!value || !String(value).trim()) return callback()
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(value).trim())) {
    return callback(new Error('邮箱格式不正确'))
  }
  callback()
}

function validateConfirm(rule, value, callback) {
  if (!value) return callback(new Error('请再次输入密码'))
  if (value !== form.password) return callback(new Error('两次输入的密码不一致'))
  callback()
}

const rules = {
  username: [
    { required: true, whitespace: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  nickname: [{ max: 30, message: '昵称不能超过 30 个字符', trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: ['blur', 'change'] }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度为 6-32 个字符', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validateConfirm, trigger: ['blur', 'change'] }]
}

watch(
  () => form.password,
  () => {
    if (form.confirmPassword && formRef.value) {
      const result = formRef.value.validateField('confirmPassword')
      if (result && typeof result.catch === 'function') result.catch(() => {})
    }
  }
)

const loginLink = computed(() => {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  return redirect ? { path: '/login', query: { redirect } } : { path: '/login' }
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

async function handleSubmit() {
  if (submitting.value || !formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    const payload = {
      username: form.username.trim(),
      password: form.password,
      nickname: form.nickname.trim() || undefined,
      email: form.email.trim() || undefined
    }
    await userStore.registerAction(payload)
    ElMessage.success('注册成功，已为你自动登录！')
    const target = safeRedirect() || '/'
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
  margin-bottom: 18px;
}

.auth-form :deep(.el-form-item__label) {
  padding-bottom: 4px;
  font-weight: 600;
  color: var(--tg-text-secondary);
}

.form-two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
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

.auth-agreement {
  margin: 12px 0 0;
  text-align: center;
  font-size: 12px;
  line-height: 1.7;
  color: var(--tg-text-muted);
}

@media (max-width: 480px) {
  .form-two-col {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
