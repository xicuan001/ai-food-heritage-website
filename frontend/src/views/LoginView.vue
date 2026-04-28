<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const mode = ref(route.query.mode === 'register' ? 'register' : 'login')
const loading = ref(false)
const errorMessage = ref('')

const loginForm = reactive({
  username: '',
  password: '',
})

const registerForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: '',
})

watch(
  () => route.query.mode,
  (value) => {
    mode.value = value === 'register' ? 'register' : 'login'
    errorMessage.value = ''
  },
)

const title = computed(() => (mode.value === 'login' ? '欢迎回来' : '创建账号'))

async function submit() {
  loading.value = true
  errorMessage.value = ''
  try {
    if (mode.value === 'login') {
      await authStore.login(loginForm)
      const redirect = route.query.redirect || (authStore.isAdmin ? '/admin' : '/profile')
      router.push(redirect)
    } else {
      await authStore.register(registerForm)
      mode.value = 'login'
      router.replace({ query: { mode: 'login' } })
      loginForm.username = registerForm.username
      loginForm.password = registerForm.password
      errorMessage.value = '注册成功，请直接登录。'
    }
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <div class="ink-overlay" />
    <div class="container login-shell">
      <div class="paper-card login-card">
        <div class="login-banner">
          <div class="headline-font brand">Heritage &amp; Intelligence</div>
          <h1 class="headline-font">AI地方特色美食文化传承</h1>
          <p>THE DIGITAL ARCHIVIST</p>
        </div>
        <div class="login-form">
          <div class="toggle-row">
            <button :class="['tag', mode === 'login' && 'active']" @click="router.replace({ query: { mode: 'login' } })">登录</button>
            <button :class="['tag', mode === 'register' && 'active']" @click="router.replace({ query: { mode: 'register' } })">注册</button>
          </div>
          <h2 class="headline-font">{{ title }}</h2>
          <p class="small-muted">管理员可使用 `admin / 123456` 登录后台。</p>

          <div v-if="errorMessage" class="message">{{ errorMessage }}</div>

          <form class="form-grid" @submit.prevent="submit">
            <template v-if="mode === 'register'">
              <label>
                <span>昵称</span>
                <input v-model="registerForm.nickname" class="field" placeholder="请输入昵称">
              </label>
            </template>
            <label v-if="mode === 'login'">
              <span>用户名</span>
              <input v-model="loginForm.username" class="field" placeholder="请输入用户名">
            </label>
            <label v-else>
              <span>用户名</span>
              <input v-model="registerForm.username" class="field" placeholder="请输入用户名">
            </label>
            <label v-if="mode === 'login'">
              <span>密码</span>
              <input v-model="loginForm.password" class="field" type="password" placeholder="请输入密码">
            </label>
            <label v-else>
              <span>密码</span>
              <input v-model="registerForm.password" class="field" type="password" placeholder="请输入密码">
            </label>
            <label v-if="mode === 'register'">
              <span>手机号</span>
              <input v-model="registerForm.phone" class="field" placeholder="选填">
            </label>
            <button class="gradient-button submit-button" :disabled="loading">
              {{ loading ? '提交中...' : mode === 'login' ? '登录' : '立即注册' }}
            </button>
          </form>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.login-page {
  position: relative;
  padding: 56px 0;
  overflow: hidden;
}

.ink-overlay {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(rgba(250, 249, 245, 0.9), rgba(250, 249, 245, 0.92)),
    url('https://lh3.googleusercontent.com/aida-public/AB6AXuCgGgEi-ix_TDJENLNIKVLSOYIP5ZjXRRH6OBfBal2dO9t_eCWQAvsju9iO325keSW8OiikwNItCywoLESIMvoJdlZLJ9qAcBbYlwPUsD2OWA6l5jwWNtMaAQQnfGyJHdNvTO6ekKzh7UF8hd_G1JVEN7oMoWoHjOFsL1GcMcUw27YtQRE3FWjFScLzCGnZAR33ojFJ8YMn_4YF8aRQEg8V5HbLADK9QPCtpe33nO9EU22AEKDAvyeGwBA0yxmBsN-ZOC4gNkrDICU');
  background-size: cover;
  opacity: 0.75;
}

.login-shell {
  position: relative;
  z-index: 1;
}

.login-card {
  max-width: 520px;
  margin: 0 auto;
  overflow: hidden;
}

.login-banner {
  padding: 38px 32px;
  text-align: center;
  border-bottom: 1px solid rgba(225, 191, 185, 0.22);
}

.brand {
  color: var(--color-primary);
  font-size: 32px;
  font-style: italic;
  font-weight: 700;
}

.login-banner h1 {
  margin: 18px 0 8px;
  font-size: 34px;
}

.login-banner p {
  margin: 0;
  color: var(--color-secondary-soft);
  font-size: 12px;
  letter-spacing: 0.14em;
  font-weight: 800;
}

.login-form {
  padding: 28px 32px 34px;
}

.toggle-row {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.login-form h2 {
  margin: 0 0 8px;
  font-size: 30px;
}

.message {
  margin-top: 18px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(158, 32, 22, 0.08);
  color: var(--color-primary);
  font-weight: 700;
}

.form-grid {
  display: grid;
  gap: 16px;
  margin-top: 22px;
}

label span {
  display: block;
  margin-bottom: 8px;
  color: var(--color-secondary-soft);
  font-weight: 700;
}

.submit-button {
  padding: 15px 16px;
  margin-top: 8px;
}
</style>
