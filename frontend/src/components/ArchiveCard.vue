<script setup>
import { resolveMedia, onImageError } from '../composables/useAssets'
import { truncate } from '../composables/useFormat'

defineProps({
  archive: {
    type: Object,
    required: true,
  },
})
</script>

<template>
  <router-link class="archive-card" :to="{ name: 'archive-detail', params: { id: archive.id } }">
    <div class="media-wrap">
      <img
        :src="resolveMedia(archive.coverImage, archive.name)"
        :alt="archive.name"
        @error="onImageError($event, archive.name)"
      />
      <span class="status-pill status-primary media-tag">{{ archive.isHeritage ? '非遗档案' : '地方名吃' }}</span>
    </div>
    <div class="content">
      <div class="top">
        <h3 class="headline-font">{{ archive.name }}</h3>
        <span class="region">{{ archive.region }}</span>
      </div>
      <p>{{ truncate(archive.intro, 82) }}</p>
      <div class="bottom">
        <span>{{ archive.categoryName || '特色分类' }}</span>
        <span class="icon-text">
          <span class="material-symbols-outlined">visibility</span>
          {{ archive.viewCount || 0 }}
        </span>
      </div>
    </div>
  </router-link>
</template>

<style scoped>
.archive-card {
  display: block;
  background: var(--color-surface-card);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-soft);
  transition: transform 0.18s ease, box-shadow 0.18s ease, background 0.18s ease;
}

.archive-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-card);
  background: var(--color-surface-low);
}

.media-wrap {
  position: relative;
  height: 240px;
  overflow: hidden;
}

.media-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.archive-card:hover .media-wrap img {
  transform: scale(1.06);
}

.media-tag {
  position: absolute;
  top: 16px;
  left: 16px;
}

.content {
  padding: 22px;
}

.top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.top h3 {
  margin: 0;
  font-size: 28px;
}

.region {
  white-space: nowrap;
  padding: 6px 10px;
  background: rgba(121, 86, 75, 0.08);
  color: var(--color-secondary);
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.content p {
  margin: 0;
  color: var(--color-text-soft);
  min-height: 58px;
  line-height: 1.65;
}

.bottom {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid rgba(225, 191, 185, 0.2);
  color: var(--color-secondary-soft);
  font-size: 13px;
  font-weight: 700;
}

.bottom .material-symbols-outlined {
  font-size: 18px;
}
</style>
