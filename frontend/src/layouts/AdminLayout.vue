<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AdminSidebar from '../components/AdminSidebar.vue'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const currentTab = ref(route.query.tab || 'dashboard')

watch(
  () => route.query.tab,
  (value) => {
    currentTab.value = value || 'dashboard'
  },
  { immediate: true },
)

function changeTab(tab) {
  router.replace({ query: { tab } })
}

function logout() {
  authStore.logout()
  router.push({ name: 'home' })
}

const adminName = computed(() => authStore.user?.nickname || '管理员')
</script>

<template>
  <div class="admin-shell">
    <AdminSidebar :current-tab="currentTab" @change="changeTab" />
    <section class="admin-main">
      <header class="admin-topbar">
        <div>
          <div class="small-muted">后台管理 / {{ currentTab }}</div>
          <h1 class="headline-font">{{ adminName }}</h1>
        </div>
        <button class="ghost-button logout-button" @click="logout">退出后台</button>
      </header>
      <router-view />
    </section>
  </div>
</template>

<style scoped>
.admin-shell {
  display: flex;
  align-items: flex-start;
  min-height: 100vh;
}

.admin-main {
  flex: 1;
  padding: 28px;
}

.admin-topbar {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: center;
  margin-bottom: 24px;
}

.admin-topbar h1 {
  margin: 4px 0 0;
  font-size: 32px;
}

.logout-button {
  padding: 10px 16px;
}

@media (max-width: 960px) {
  .admin-shell {
    flex-direction: column;
  }

  .admin-main {
    width: 100%;
    padding: 18px;
  }

  .admin-topbar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
