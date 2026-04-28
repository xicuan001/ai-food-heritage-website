import { createRouter, createWebHashHistory, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/PublicLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/HomeView.vue') },
      { path: 'login', name: 'login', component: () => import('../views/LoginView.vue') },
      { path: 'ai-recognition', name: 'ai', component: () => import('../views/AiRecognitionView.vue') },
      { path: 'archives', name: 'archives', component: () => import('../views/ArchiveListView.vue') },
      { path: 'archives/:id', name: 'archive-detail', component: () => import('../views/ArchiveDetailView.vue') },
      { path: 'map', name: 'map', component: () => import('../views/MapView.vue') },
      { path: 'profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { requiresAuth: true } },
    ],
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [{ path: '', name: 'admin', component: () => import('../views/admin/AdminDashboardView.vue') }],
  },
]

const router = createRouter({
  history: import.meta.env.VITE_USE_HASH_ROUTER === 'true' ? createWebHashHistory() : createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()
  if (authStore.token && !authStore.userLoaded) {
    await authStore.fetchCurrentUser()
  }
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    return { name: 'home' }
  }
  return true
})

export default router
