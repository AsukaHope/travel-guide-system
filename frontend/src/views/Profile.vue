<template>
  <div class="profile-page">
    <div class="tg-container profile-container">
      <section class="tg-page-banner">
        <div>
          <p class="banner-eyebrow">👤 个人中心</p>
          <h1>管理你的旅行名片</h1>
          <p class="banner-desc">完善个人资料，让其他旅行者更了解你。</p>
        </div>
        <div class="profile-quick-links">
          <el-button round @click="router.push('/favorites')">⭐ 我的收藏</el-button>
          <el-button round @click="router.push('/my-guides')">📚 我的攻略</el-button>
        </div>
      </section>

      <el-row :gutter="22">
        <el-col :xs="24" :md="8">
          <div class="profile-summary tg-card">
            <div class="profile-cover" aria-hidden="true"></div>
            <el-avatar
              :size="84"
              :src="form.avatar.trim() || undefined"
              class="profile-avatar"
              :style="form.avatar.trim() ? {} : { background: avatarGradient }"
            >
              {{ avatarInitial }}
            </el-avatar>
            <h2 class="profile-name">{{ form.nickname || userStore.nickname }}</h2>
            <p class="profile-username">@{{ userStore.user?.username || '任意门用户' }}</p>
            <el-tag :type="userStore.isAdmin ? 'warning' : 'success'" effect="plain" round>
              {{ roleLabel(userStore.user?.role, '旅行者') }}
            </el-tag>

            <div class="profile-divider"></div>
            <ul class="profile-tips">
              <li><span aria-hidden="true">📧</span>{{ form.email || '还没有填写邮箱' }}</li>
              <li><span aria-hidden="true">📱</span>{{ form.phone || '还没有填写手机号' }}</li>
            </ul>
            <p class="profile-tip-text">头像 URL 留空时，将使用昵称首字作为默认头像。</p>
          </div>
        </el-col>

        <el-col :xs="24" :md="16">
          <el-card shadow="never" class="profile-card">
            <template #header>
              <h2 class="card-heading">✏️ 编辑资料</h2>
            </template>

            <el-form
              ref="profileFormRef"
              :model="form"
              :rules="profileRules"
              label-position="top"
              @submit.prevent="saveProfile"
            >
              <el-form-item label="用户名">
                <el-input :model-value="userStore.user?.username || ''" disabled />
                <span class="field-hint">用户名用于登录，暂不支持修改。</span>
              </el-form-item>

              <el-row :gutter="16">
                <el-col :xs="24" :sm="12">
                  <el-form-item label="昵称" prop="nickname">
                    <el-input v-model="form.nickname" maxlength="50" placeholder="大家怎么称呼你？" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12">
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model="form.email" maxlength="100" placeholder="name@example.com" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="16">
                <el-col :xs="24" :sm="12">
                  <el-form-item label="手机号" prop="phone">
                    <el-input v-model="form.phone" maxlength="20" placeholder="选填，方便接收通知" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12">
                  <el-form-item label="头像 URL（选填）" prop="avatar">
                    <el-input v-model="form.avatar" maxlength="255" clearable placeholder="https://… 留空使用默认头像" />
                  </el-form-item>
                </el-col>
              </el-row>

              <div class="profile-actions">
                <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
              </div>
            </el-form>
          </el-card>

          <el-card shadow="never" class="profile-card">
            <template #header>
              <h2 class="card-heading">🔒 修改密码</h2>
            </template>

            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-position="top"
              @submit.prevent="savePassword"
            >
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  show-password
                  autocomplete="current-password"
                  placeholder="请输入当前密码"
                />
              </el-form-item>

              <el-row :gutter="16">
                <el-col :xs="24" :sm="12">
                  <el-form-item label="新密码" prop="newPassword">
                    <el-input
                      v-model="passwordForm.newPassword"
                      type="password"
                      show-password
                      autocomplete="new-password"
                      placeholder="至少 6 位"
                    />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="12">
                  <el-form-item label="确认新密码" prop="confirmPassword">
                    <el-input
                      v-model="passwordForm.confirmPassword"
                      type="password"
                      show-password
                      autocomplete="new-password"
                      placeholder="请再次输入新密码"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <div class="profile-actions">
                <el-button type="primary" plain :loading="changingPassword" @click="savePassword">修改密码</el-button>
                <span class="password-tip">修改成功后需要使用新密码重新登录</span>
              </div>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updatePassword, updateProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { avatarBackground } from '@/utils/cover'
import { roleLabel } from '@/utils/enums'

const router = useRouter()
const userStore = useUserStore()

const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const saving = ref(false)
const changingPassword = ref(false)

const form = reactive({
  nickname: '',
  email: '',
  phone: '',
  avatar: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const avatarGradient = computed(() => avatarBackground(userStore.user?.username || form.nickname || '任意门'))
const avatarInitial = computed(() => (form.nickname || userStore.nickname || '旅').trim().slice(0, 1).toUpperCase())

function fillForm(user) {
  form.nickname = (user && user.nickname) || ''
  form.email = (user && user.email) || ''
  form.phone = (user && user.phone) || ''
  form.avatar = (user && user.avatar) || ''
}

function validateEmail(rule, value, callback) {
  if (!value || !String(value).trim()) return callback()
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(value).trim())) {
    return callback(new Error('邮箱格式不正确'))
  }
  callback()
}

function validatePhone(rule, value, callback) {
  if (!value || !String(value).trim()) return callback()
  if (!/^[0-9+\-\s]{6,20}$/.test(String(value).trim())) {
    return callback(new Error('请输入正确的手机号（6-20 位数字，可含 +、- 或空格）'))
  }
  callback()
}

const profileRules = {
  nickname: [
    { required: true, whitespace: true, message: '请输入昵称', trigger: 'blur' },
    { max: 50, message: '昵称不能超过 50 个字符', trigger: 'blur' }
  ],
  email: [{ validator: validateEmail, trigger: ['blur', 'change'] }],
  phone: [{ validator: validatePhone, trigger: ['blur', 'change'] }],
  avatar: [{ max: 255, message: '头像 URL 不能超过 255 个字符', trigger: 'blur' }]
}

function validateConfirm(rule, value, callback) {
  if (!value) return callback(new Error('请再次输入新密码'))
  if (value !== passwordForm.newPassword) return callback(new Error('两次输入的新密码不一致'))
  callback()
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度为 6-32 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: ['blur', 'change'] }
  ]
}

watch(
  () => passwordForm.newPassword,
  () => {
    if (passwordForm.confirmPassword && passwordFormRef.value) {
      const result = passwordFormRef.value.validateField('confirmPassword')
      if (result && typeof result.catch === 'function') result.catch(() => {})
    }
  }
)

async function saveProfile() {
  if (!profileFormRef.value || saving.value) return
  try {
    await profileFormRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload = {
      nickname: form.nickname.trim(),
      email: form.email.trim(),
      phone: form.phone.trim(),
      avatar: form.avatar.trim()
    }
    const result = await updateProfile(payload)
    if (result && typeof result === 'object' && result.id) {
      userStore.setUser({ ...(userStore.user || {}), ...result })
    } else {
      userStore.setUser({ ...(userStore.user || {}), ...payload })
    }
    fillForm(userStore.user)
    ElMessage.success('个人资料已更新')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    saving.value = false
  }
}

async function savePassword() {
  if (!passwordFormRef.value || changingPassword.value) return
  try {
    await passwordFormRef.value.validate()
  } catch (e) {
    return
  }
  changingPassword.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请使用新密码重新登录')
    userStore.logout()
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    await router.replace('/login')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    changingPassword.value = false
  }
}

onMounted(async () => {
  if (userStore.isLogin && !userStore.user) {
    try {
      await userStore.fetchMe()
    } catch (e) {
      // 拦截器已处理
    }
  }
  fillForm(userStore.user)
})
</script>

<style scoped>
.profile-container {
  max-width: 1080px;
}

.profile-quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.profile-summary {
  position: relative;
  overflow: hidden;
  margin-bottom: 22px;
  padding: 0 22px 26px;
  text-align: center;
}

.profile-cover {
  height: 92px;
  margin: 0 -22px;
  background:
    radial-gradient(circle at 80% 20%, rgba(255, 224, 138, 0.45), transparent 42%),
    linear-gradient(120deg, #0a6fc4, #2f9fe8 55%, #58c7ff);
}

.profile-avatar {
  position: relative;
  margin-top: -46px;
  border: 4px solid #ffffff;
  font-size: 30px;
  font-weight: 800;
  color: #ffffff;
  box-shadow: 0 10px 22px rgba(15, 100, 160, 0.18);
}

.profile-name {
  margin: 12px 0 2px;
  font-size: 21px;
  font-weight: 800;
  color: var(--tg-text);
  word-break: break-word;
}

.profile-username {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--tg-text-muted);
}

.profile-divider {
  height: 1px;
  margin: 20px 0 14px;
  background: rgba(15, 143, 230, 0.12);
}

.profile-tips {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin: 0;
  padding: 0;
  list-style: none;
  text-align: left;
  font-size: 13px;
  color: var(--tg-text-secondary);
}

.profile-tips li {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  word-break: break-all;
}

.profile-tip-text {
  margin: 14px 0 0;
  font-size: 12px;
  line-height: 1.7;
  color: var(--tg-text-muted);
}

.profile-card {
  margin-bottom: 22px;
  border: 1px solid rgba(15, 143, 230, 0.1);
  border-radius: 16px;
}

.profile-card :deep(.el-card__header) {
  padding: 16px 22px;
  border-bottom: 1px dashed rgba(15, 143, 230, 0.15);
}

.profile-card :deep(.el-card__body) {
  padding: 20px 22px 10px;
}

.card-heading {
  margin: 0;
  font-size: 17px;
  font-weight: 800;
  color: var(--tg-text);
}

.field-hint {
  width: 100%;
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--tg-text-muted);
}

.profile-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
}

.password-tip {
  font-size: 12px;
  color: var(--tg-text-muted);
}

@media (max-width: 640px) {
  .profile-card :deep(.el-card__header) {
    padding: 14px 16px;
  }

  .profile-card :deep(.el-card__body) {
    padding: 16px 14px 6px;
  }
}
</style>
