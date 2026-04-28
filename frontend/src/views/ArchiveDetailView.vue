<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { favoriteArchiveApi, getArchiveDetailApi, unfavoriteArchiveApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { onImageError, resolveMedia } from '../composables/useAssets'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const archive = ref(null)
const loading = ref(true)
const actionLoading = ref(false)

const favoriteLabel = computed(() => (archive.value?.favorite ? '已收藏' : '加入收藏'))

async function loadDetail() {
  loading.value = true
  try {
    const response = await getArchiveDetailApi(route.params.id)
    archive.value = response.data
  } finally {
    loading.value = false
  }
}

async function toggleFavorite() {
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  actionLoading.value = true
  try {
    if (archive.value.favorite) {
      await unfavoriteArchiveApi(archive.value.id)
      archive.value.favorite = false
    } else {
      await favoriteArchiveApi(archive.value.id)
      archive.value.favorite = true
    }
  } finally {
    actionLoading.value = false
  }
}

onMounted(loadDetail)
</script>

<template>
  <main class="container detail-page">
    <div v-if="loading" class="empty-state">档案详情加载中...</div>
    <template v-else-if="archive">
      <section class="hero-detail">
        <div class="editorial-frame cover-frame">
          <img
            class="cover-image"
            :src="resolveMedia(archive.coverImage, archive.name)"
            :alt="archive.name"
            @error="onImageError($event, archive.name)"
          >
        </div>
        <div class="hero-copy">
          <span class="eyebrow">{{ archive.isHeritage ? '非遗保护项目' : '地方美食档案' }}</span>
          <h1 class="page-title">{{ archive.name }}</h1>
          <p class="lead">{{ archive.intro }}</p>
          <div class="meta-row">
            <span class="status-pill status-primary">{{ archive.region }}</span>
            <span class="status-pill status-tech">{{ archive.categoryName }}</span>
            <span class="status-pill">{{ archive.viewCount }} 次浏览</span>
          </div>
          <div class="actions">
            <button class="gradient-button action-button" :disabled="actionLoading" @click="toggleFavorite">{{ favoriteLabel }}</button>
            <router-link class="ghost-button action-button" :to="{ name: 'map' }">去看相关门店</router-link>
          </div>
        </div>
      </section>

      <section class="detail-grid">
        <article class="section-block">
          <h2 class="headline-font">传承历史</h2>
          <p>{{ archive.history || '暂无详细历史介绍。' }}</p>
        </article>
        <article class="paper-card side-card">
          <h3 class="headline-font">主要用料</h3>
          <p>{{ archive.ingredients || '暂无用料说明。' }}</p>
        </article>
        <article class="section-block">
          <h2 class="headline-font">民俗文化</h2>
          <p>{{ archive.custom || '暂无民俗文化资料。' }}</p>
        </article>
        <article class="paper-card side-card">
          <h3 class="headline-font">制作工艺</h3>
          <p>{{ archive.processText || '暂无制作工艺介绍。' }}</p>
          <audio v-if="archive.audioUrl" class="audio-player" :src="resolveMedia(archive.audioUrl, archive.name)" controls />
        </article>
      </section>
    </template>
  </main>
</template>

<style scoped>
.detail-page {
  padding: 44px 0 0;
}

.hero-detail {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 36px;
  align-items: center;
}

.cover-image {
  width: 100%;
  min-height: 520px;
  border-radius: 24px;
  object-fit: cover;
  box-shadow: var(--shadow-card);
}

.lead {
  color: var(--color-text-soft);
  font-size: 18px;
  line-height: 1.9;
}

.meta-row,
.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 20px;
}

.action-button {
  padding: 14px 20px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 24px;
  margin-top: 40px;
}

.detail-grid p {
  margin: 16px 0 0;
  color: var(--color-text-soft);
  line-height: 1.9;
}

.side-card {
  padding: 28px;
}

.side-card h3,
.section-block h2 {
  margin: 0;
  font-size: 30px;
}

.audio-player {
  width: 100%;
  margin-top: 18px;
}

@media (max-width: 980px) {
  .hero-detail,
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
