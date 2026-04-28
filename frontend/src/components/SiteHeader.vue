<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const navItems = [
  { name: 'home', label: '首页' },
  { name: 'ai', label: 'AI识别' },
  { name: 'archives', label: '美食档案' },
  { name: 'map', label: '美食地图' },
  { name: 'profile', label: '个人中心' },
]

const isActive = computed(() => route.name)

function goLogin(type = 'login') {
  router.push({ name: 'login', query: { mode: type } })
}

function logout() {
  authStore.logout()
  router.push({ name: 'home' })
}
</script>

<template>
  <header class="site-header">
    <div class="container nav-shell">
      <router-link class="brand headline-font" :to="{ name: 'home' }">AI美食文化传承</router-link>
      <nav class="nav-links">
        <router-link
          v-for="item in navItems"
          :key="item.name"
          :to="{ name: item.name }"
          :class="['nav-link', isActive === item.name && 'active']"
        >
          {{ item.label }}
        </router-link>
      </nav>
      <div class="nav-actions">
        <template v-if="authStore.isLoggedIn">
          <router-link v-if="authStore.isAdmin" class="ghost-button action-button" :to="{ name: 'admin' }">后台管理</router-link>
          <router-link class="ghost-button action-button" :to="{ name: 'profile' }">{{ authStore.user?.nickname || '个人中心' }}</router-link>
          <button class="action-link" @click="logout">退出</button>
        </template>
        <template v-else>
          <button class="action-link" @click="goLogin('login')">登录</button>
          <button class="gradient-button action-button" @click="goLogin('register')">注册</button>
        </template>
      </div>
    </div>
  </header>
</template>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(250, 249, 245, 0.94);
  border-bottom: 1px solid rgba(225, 191, 185, 0.18);
  backdrop-filter: blur(14px);
}

.nav-shell {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 18px 0;
}

.brand {
  color: var(--color-primary);
  font-style: italic;
  font-size: 28px;
  font-weight: 700;
  white-space: nowrap;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 28px;
  flex-wrap: wrap;
}

.nav-link {
  position: relative;
  font-family: "Noto Serif", serif;
  font-weight: 600;
  color: var(--color-secondary-soft);
}

.nav-link.active,
.nav-link:hover {
  color: var(--color-primary);
}

.nav-link.active::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: -8px;
  height: 2px;
  background: var(--color-primary);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-button {
  padding: 11px 18px;
}

.action-link {
  border: none;
  background: transparent;
  color: var(--color-primary);
  font-weight: 700;
}

@media (max-width: 980px) {
  .nav-shell {
    flex-wrap: wrap;
  }

  .nav-links {
    order: 3;
    width: 100%;
    gap: 18px;
    overflow-x: auto;
    padding-bottom: 6px;
  }
}
</style>
