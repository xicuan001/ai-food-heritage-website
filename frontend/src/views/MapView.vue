<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { addCommentApi, getCategoriesApi, getShopDetailApi, getShopsApi } from '../api'
import EmptyBlock from '../components/EmptyBlock.vue'
import { normalizeScore } from '../composables/useFormat'
import { onImageError, resolveMedia } from '../composables/useAssets'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const categories = ref([])
const shops = ref([])
const selectedShop = ref(null)
const filters = reactive({
  keyword: '厦门',
  categoryId: '',
})
const commentForm = reactive({
  score: 5,
  content: '',
})
const loading = ref(false)
const commentLoading = ref(false)
const mapElement = ref(null)

let mapInstance = null
let markerLayer = null
const markerMap = new Map()

function hasCoordinates(item) {
  return Number.isFinite(Number(item?.latitude)) && Number.isFinite(Number(item?.longitude))
}

function setMarkerStyle(id) {
  markerMap.forEach((marker, markerId) => {
    marker.setStyle({
      radius: markerId === id ? 11 : 9,
      fillColor: markerId === id ? '#7b261a' : '#b5412f',
      color: '#fff8f1',
      weight: markerId === id ? 3 : 2,
      fillOpacity: markerId === id ? 1 : 0.92,
    })
  })
}

function initMap() {
  if (mapInstance || !mapElement.value) return
  mapInstance = L.map(mapElement.value, {
    zoomControl: true,
    scrollWheelZoom: true,
  }).setView([24.4798, 118.0894], 12)

  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; OpenStreetMap contributors',
  }).addTo(mapInstance)

  markerLayer = L.layerGroup().addTo(mapInstance)
}

function renderMarkers() {
  if (!mapInstance || !markerLayer) return
  markerLayer.clearLayers()
  markerMap.clear()
  const validShops = shops.value.filter(hasCoordinates)
  validShops.forEach((shop) => {
    const marker = L.circleMarker([Number(shop.latitude), Number(shop.longitude)], {
      radius: 9,
      fillColor: '#b5412f',
      color: '#fff8f1',
      weight: 2,
      fillOpacity: 0.92,
    })
      .addTo(markerLayer)
      .bindTooltip(shop.name, {
        direction: 'top',
        offset: [0, -10],
      })
      .on('click', () => {
        selectShop(shop.id, false)
      })
    markerMap.set(shop.id, marker)
  })

  if (!validShops.length) return
  if (validShops.length === 1) {
    mapInstance.setView([Number(validShops[0].latitude), Number(validShops[0].longitude)], 15)
    return
  }
  const bounds = L.latLngBounds(validShops.map((shop) => [Number(shop.latitude), Number(shop.longitude)]))
  mapInstance.fitBounds(bounds, {
    padding: [36, 36],
    maxZoom: 14,
  })
}

async function loadBase() {
  const [categoryRes] = await Promise.all([getCategoriesApi()])
  categories.value = categoryRes.data || []
}

async function loadShops() {
  loading.value = true
  try {
    const response = await getShopsApi({
      current: 1,
      size: 20,
      keyword: filters.keyword || undefined,
      categoryId: filters.categoryId || undefined,
    })
    shops.value = response.data.records || []
    await nextTick()
    initMap()
    renderMarkers()
    if (shops.value.length) {
      const targetId = shops.value.some((shop) => shop.id === selectedShop.value?.id)
        ? selectedShop.value.id
        : shops.value[0].id
      await selectShop(targetId, false)
    } else {
      selectedShop.value = null
    }
  } finally {
    loading.value = false
  }
}

async function selectShop(id, moveMap = true) {
  const response = await getShopDetailApi(id)
  selectedShop.value = response.data
  setMarkerStyle(id)
  if (moveMap && mapInstance && hasCoordinates(selectedShop.value)) {
    mapInstance.flyTo([Number(selectedShop.value.latitude), Number(selectedShop.value.longitude)], 15, {
      duration: 0.8,
    })
  }
}

async function submitComment() {
  if (!authStore.isLoggedIn || !selectedShop.value) return
  commentLoading.value = true
  try {
    await addCommentApi({
      shopId: selectedShop.value.id,
      score: Number(commentForm.score),
      content: commentForm.content,
    })
    commentForm.content = ''
    commentForm.score = 5
    await selectShop(selectedShop.value.id)
  } catch (error) {
    window.alert(error.message)
  } finally {
    commentLoading.value = false
  }
}

onMounted(async () => {
  await loadBase()
  await nextTick()
  initMap()
  await loadShops()
})

onBeforeUnmount(() => {
  markerMap.clear()
  if (mapInstance) {
    mapInstance.remove()
    mapInstance = null
    markerLayer = null
  }
})
</script>

<template>
  <main class="container map-page">
    <header class="map-header">
      <h1 class="page-title">美食地图导航</h1>
      <p class="small-muted">默认聚焦厦门非遗美食门店，可按分类或关键字继续筛选，并查看真实坐标与导航入口。</p>
    </header>

    <section class="map-shell">
      <aside class="list-panel">
        <div class="panel-top">
          <input v-model="filters.keyword" class="field" placeholder="搜索门店或地址">
          <div class="tag-row">
            <button :class="['tag', !filters.categoryId && 'active']" @click="filters.categoryId = ''">全部</button>
            <button
              v-for="category in categories"
              :key="category.id"
              :class="['tag', String(filters.categoryId) === String(category.id) && 'active']"
              @click="filters.categoryId = category.id"
            >
              {{ category.name }}
            </button>
          </div>
          <button class="gradient-button search-btn" @click="loadShops">筛选门店</button>
        </div>

        <div v-if="loading" class="empty-state">门店加载中...</div>
        <div v-else-if="shops.length" class="shop-list">
          <button
            v-for="shop in shops"
            :key="shop.id"
            :class="['shop-item', selectedShop?.id === shop.id && 'active']"
            @click="selectShop(shop.id)"
          >
            <img
              :src="resolveMedia(shop.coverImage, shop.name, 'place')"
              :alt="shop.name"
              @error="onImageError($event, shop.name, 'place')"
            >
            <div>
              <h3>{{ shop.name }}</h3>
              <p>{{ shop.address }}</p>
              <div class="shop-line">
                <span>{{ shop.businessHours }}</span>
                <span>{{ normalizeScore(shop.averageScore) }}</span>
              </div>
            </div>
          </button>
        </div>
        <EmptyBlock v-else title="暂无店铺数据" description="请在后台新增门店，或切换筛选条件。" />
      </aside>

      <section class="map-panel">
        <div ref="mapElement" class="map-board"></div>
        <div v-if="selectedShop" class="map-summary">
          <span class="status-pill status-primary">{{ selectedShop.categoryName }}</span>
          <span class="status-pill">{{ selectedShop.businessHours }}</span>
          <span class="status-pill status-tech">经纬度 {{ selectedShop.longitude }}, {{ selectedShop.latitude }}</span>
        </div>

        <div v-if="selectedShop" class="paper-card detail-panel">
          <div class="detail-top">
            <div>
              <h2 class="headline-font">{{ selectedShop.name }}</h2>
              <p class="small-muted">{{ selectedShop.address }}</p>
            </div>
            <a
              v-if="selectedShop.navigationUrl"
              class="gradient-button nav-link"
              :href="selectedShop.navigationUrl"
              target="_blank"
              rel="noreferrer"
            >
              导航
            </a>
          </div>
          <div class="detail-meta">
            <span class="status-pill status-primary">{{ selectedShop.categoryName }}</span>
            <span class="status-pill status-tech">评分 {{ normalizeScore(selectedShop.averageScore) }}</span>
            <span class="status-pill">{{ selectedShop.businessHours }}</span>
          </div>
          <p class="detail-intro">{{ selectedShop.intro }}</p>

          <div class="comment-area">
            <h3>用户评论</h3>
            <div v-if="selectedShop.comments?.length" class="comment-list">
              <article v-for="comment in selectedShop.comments" :key="comment.id" class="comment-item">
                <strong>{{ comment.nickname || comment.username }}</strong>
                <span>{{ comment.score }} 分</span>
                <p>{{ comment.content }}</p>
              </article>
            </div>
            <EmptyBlock v-else title="还没有评论" description="成为第一个留下评价的用户。" />
          </div>

          <div v-if="authStore.isLoggedIn" class="comment-form">
            <select v-model="commentForm.score" class="field">
              <option :value="5">5 分</option>
              <option :value="4">4 分</option>
              <option :value="3">3 分</option>
              <option :value="2">2 分</option>
              <option :value="1">1 分</option>
            </select>
            <textarea v-model="commentForm.content" class="field" rows="3" placeholder="写下你的评价"></textarea>
            <button class="gradient-button search-btn" :disabled="commentLoading" @click="submitComment">{{ commentLoading ? '提交中...' : '发表评论' }}</button>
          </div>
        </div>
      </section>
    </section>
  </main>
</template>

<style scoped>
.map-page {
  padding: 42px 0 0;
}

.map-shell {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 24px;
}

.list-panel,
.map-panel {
  min-height: 760px;
}

.list-panel {
  padding: 20px;
  border-radius: 22px;
  background: var(--color-surface-low);
}

.panel-top {
  display: grid;
  gap: 14px;
}

.search-btn {
  padding: 14px 18px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.shop-list {
  display: grid;
  gap: 12px;
  margin-top: 18px;
}

.shop-item {
  display: grid;
  grid-template-columns: 92px 1fr;
  gap: 14px;
  text-align: left;
  border: none;
  padding: 12px;
  background: var(--color-surface-card);
  border-radius: 16px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
  border: 1px solid transparent;
}

.shop-item.active,
.shop-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-soft);
  border-color: rgba(159, 58, 42, 0.2);
}

.shop-item img {
  width: 92px;
  height: 92px;
  border-radius: 14px;
  object-fit: cover;
}

.shop-item h3 {
  margin: 0 0 8px;
  font-size: 18px;
}

.shop-item p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.6;
  font-size: 13px;
}

.shop-line {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-top: 10px;
  color: var(--color-secondary-soft);
  font-size: 12px;
  font-weight: 700;
}

.map-board {
  position: relative;
  min-height: 460px;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: var(--shadow-soft);
  background: #efe5d6;
}

.map-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 16px;
}

.map-board :deep(.leaflet-control-attribution) {
  background: rgba(255, 248, 241, 0.9);
  color: var(--color-text-soft);
}

.map-board :deep(.leaflet-tooltip) {
  border: none;
  border-radius: 999px;
  padding: 6px 10px;
  background: rgba(123, 38, 26, 0.92);
  color: #fff8f1;
  box-shadow: var(--shadow-soft);
}

.detail-panel {
  margin-top: 18px;
  padding: 24px;
}

.detail-top {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
}

.detail-top h2 {
  margin: 0 0 8px;
  font-size: 32px;
}

.nav-link {
  padding: 12px 18px;
  align-self: center;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.detail-intro {
  margin: 18px 0 0;
  color: var(--color-text-soft);
  line-height: 1.8;
}

.comment-area {
  margin-top: 24px;
}

.comment-area h3 {
  margin: 0 0 14px;
  font-family: "Noto Serif", serif;
  font-size: 26px;
}

.comment-list {
  display: grid;
  gap: 12px;
}

.comment-item {
  padding: 16px;
  border-radius: 16px;
  background: var(--color-surface-low);
}

.comment-item strong,
.comment-item span {
  display: inline-block;
}

.comment-item span {
  margin-left: 10px;
  color: var(--color-primary);
  font-weight: 700;
}

.comment-item p {
  margin: 10px 0 0;
  color: var(--color-text-soft);
}

.comment-form {
  display: grid;
  gap: 12px;
  margin-top: 22px;
}

@media (max-width: 980px) {
  .map-shell {
    grid-template-columns: 1fr;
  }

  .detail-top {
    flex-direction: column;
  }
}
</style>
