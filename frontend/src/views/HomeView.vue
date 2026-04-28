<script setup>
import { onMounted, ref } from 'vue'
import { getArchivesApi, getShopsApi } from '../api'
import ArchiveCard from '../components/ArchiveCard.vue'
import EmptyBlock from '../components/EmptyBlock.vue'
import { onImageError, resolveMedia } from '../composables/useAssets'

const featuredArchives = ref([])
const featuredShops = ref([])
const loading = ref(true)

async function loadHomeData() {
  loading.value = true
  try {
    const [archiveRes, shopRes] = await Promise.all([
      getArchivesApi({ current: 1, size: 4 }),
      getShopsApi({ current: 1, size: 3 }),
    ])
    featuredArchives.value = archiveRes.data.records || []
    featuredShops.value = shopRes.data.records || []
  } finally {
    loading.value = false
  }
}

onMounted(loadHomeData)
</script>

<template>
  <main>
    <section class="hero-section">
      <div class="container hero-grid">
        <div>
          <span class="eyebrow">地方风味数字传承平台</span>
          <h1 class="hero-title">AI地方特色美食<br><span class="hero-accent">文化传承</span></h1>
          <p class="hero-copy">
            围绕厦门非遗小吃与本土老字号，整合图文档案、音频讲解、AI识别与门店地图，帮助用户理解一道美食背后的地域记忆。
          </p>
          <div class="hero-actions">
            <router-link class="gradient-button hero-button" :to="{ name: 'ai' }">开启 AI 识别</router-link>
            <router-link class="ghost-button hero-button" :to="{ name: 'archives' }">探索非遗档案</router-link>
          </div>
        </div>
        <div class="hero-visual editorial-frame">
          <img
            :src="resolveMedia('/uploads/images/materials/gulangyu-xianbing-1.jpg', '鼓浪屿馅饼')"
            alt="传统美食"
          >
          <div class="glass-panel">
            <div class="status-pill status-tech">AI 可识别地方小吃</div>
            <strong>识别结果会自动匹配本地档案库、配料、传承史与门店信息。</strong>
          </div>
        </div>
      </div>
    </section>

    <section class="container feature-grid">
      <article class="soft-card feature-card">
        <div class="feature-icon tech">
          <span class="material-symbols-outlined">camera_enhance</span>
        </div>
        <h3 class="headline-font">AI 小吃识别</h3>
        <p>上传图片，获取美食名称、置信度、文化背景与相似美食建议。</p>
      </article>
      <article class="soft-card feature-card">
        <div class="feature-icon primary">
          <span class="material-symbols-outlined">auto_stories</span>
        </div>
        <h3 class="headline-font">美食非遗档案</h3>
        <p>围绕地方名吃与老字号整理图文、音频和工艺介绍，支持收藏与搜索。</p>
      </article>
      <article class="soft-card feature-card">
        <div class="feature-icon secondary">
          <span class="material-symbols-outlined">map</span>
        </div>
        <h3 class="headline-font">美食地图导航</h3>
        <p>查看传统门店位置、营业信息、评分评论与第三方导航跳转链接。</p>
      </article>
    </section>

    <section class="container section-space">
      <div class="section-head">
        <div>
          <h2 class="headline-font section-title">精选非遗美食档案</h2>
          <p class="small-muted">展示厦门地方风味的历史来源、工艺介绍、文化习俗与音频讲解。</p>
        </div>
        <router-link class="icon-text head-link" :to="{ name: 'archives' }">
          查看全部 <span class="material-symbols-outlined">arrow_forward</span>
        </router-link>
      </div>
      <div v-if="loading" class="empty-state">正在加载推荐档案...</div>
      <div v-else-if="featuredArchives.length" class="archive-grid">
        <ArchiveCard v-for="archive in featuredArchives" :key="archive.id" :archive="archive" />
      </div>
      <EmptyBlock v-else title="暂无档案数据" description="请先导入数据库脚本中的测试数据。" />
    </section>

    <section class="container section-space">
      <div class="section-head">
        <div>
          <h2 class="headline-font section-title">老字号店铺与地图线索</h2>
          <p class="small-muted">门店信息直接读取后端坐标与营业数据，可在地图中查看分布并跳转导航。</p>
        </div>
        <router-link class="icon-text head-link" :to="{ name: 'map' }">
          进入地图 <span class="material-symbols-outlined">north_east</span>
        </router-link>
      </div>
      <div v-if="featuredShops.length" class="shop-grid">
        <article v-for="shop in featuredShops" :key="shop.id" class="paper-card shop-card">
          <img
            :src="resolveMedia(shop.coverImage, shop.name, 'place')"
            :alt="shop.name"
            @error="onImageError($event, shop.name, 'place')"
          >
          <div class="shop-content">
            <div class="shop-top">
              <h3 class="headline-font">{{ shop.name }}</h3>
              <span class="status-pill status-primary">{{ shop.categoryName }}</span>
            </div>
            <p class="small-muted">{{ shop.address }}</p>
            <div class="shop-meta">
              <span class="icon-text"><span class="material-symbols-outlined">schedule</span>{{ shop.businessHours }}</span>
              <span class="icon-text"><span class="material-symbols-outlined">star</span>{{ shop.averageScore?.toFixed?.(1) || '0.0' }}</span>
            </div>
          </div>
        </article>
      </div>
    </section>
  </main>
</template>

<style scoped>
.hero-section {
  padding: 56px 0 24px;
}

.hero-grid {
  display: grid;
  grid-template-columns: 1.02fr 0.98fr;
  gap: 36px;
  align-items: center;
}

.hero-accent {
  color: var(--color-primary);
}

.hero-copy {
  max-width: 580px;
  margin: 20px 0 0;
  color: var(--color-secondary-soft);
  font-size: 19px;
  line-height: 1.8;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 30px;
}

.hero-button {
  padding: 15px 26px;
}

.hero-visual {
  position: relative;
}

.hero-visual img {
  width: 100%;
  min-height: 520px;
  object-fit: cover;
  border-radius: 24px;
  box-shadow: var(--shadow-card);
}

.glass-panel {
  position: absolute;
  right: 22px;
  bottom: 22px;
  max-width: 320px;
  padding: 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(16px);
}

.glass-panel strong {
  display: block;
  margin-top: 10px;
  line-height: 1.65;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-top: 12px;
}

.feature-card {
  padding: 28px;
}

.feature-card h3 {
  margin: 20px 0 12px;
  font-size: 30px;
}

.feature-card p {
  margin: 0;
  line-height: 1.75;
  color: var(--color-text-soft);
}

.feature-icon {
  width: 64px;
  height: 64px;
  display: grid;
  place-items: center;
  border-radius: 20px;
  color: white;
}

.feature-icon.tech {
  background: linear-gradient(135deg, rgba(0, 111, 168, 0.9), rgba(0, 86, 131, 1));
}

.feature-icon.primary {
  background: linear-gradient(135deg, var(--color-primary-strong), var(--color-primary));
}

.feature-icon.secondary {
  background: var(--color-secondary);
}

.section-space {
  padding-top: 60px;
}

.section-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: end;
  margin-bottom: 22px;
}

.section-title {
  margin: 0 0 8px;
  font-size: 40px;
}

.head-link {
  color: var(--color-primary);
  font-weight: 700;
}

.archive-grid,
.shop-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 24px;
}

.shop-card img {
  width: 100%;
  height: 220px;
  object-fit: cover;
  border-top-left-radius: 16px;
  border-top-right-radius: 16px;
}

.shop-content {
  padding: 22px;
}

.shop-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.shop-top h3 {
  margin: 0;
  font-size: 28px;
}

.shop-meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 18px;
  color: var(--color-secondary-soft);
}

@media (max-width: 980px) {
  .hero-grid,
  .feature-grid,
  .archive-grid,
  .shop-grid {
    grid-template-columns: 1fr;
  }

  .section-head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
