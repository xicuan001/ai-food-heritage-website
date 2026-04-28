<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getArchivesApi, getCategoriesApi } from '../api'
import ArchiveCard from '../components/ArchiveCard.vue'
import EmptyBlock from '../components/EmptyBlock.vue'

const categories = ref([])
const archives = ref([])
const pagination = reactive({
  current: 1,
  size: 6,
  total: 0,
})
const filters = reactive({
  keyword: '',
  categoryId: '',
})
const loading = ref(false)

async function loadCategories() {
  const response = await getCategoriesApi()
  categories.value = response.data || []
}

async function loadArchives(page = 1) {
  loading.value = true
  pagination.current = page
  try {
    const response = await getArchivesApi({
      current: pagination.current,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      categoryId: filters.categoryId || undefined,
    })
    archives.value = response.data.records || []
    pagination.total = response.data.total || 0
  } finally {
    loading.value = false
  }
}

function changeCategory(categoryId = '') {
  filters.categoryId = categoryId
  loadArchives(1)
}

onMounted(async () => {
  await loadCategories()
  await loadArchives()
})
</script>

<template>
  <main class="container archive-page">
    <section class="archive-intro">
      <h1 class="page-title">Archives of Taste</h1>
      <p class="small-muted">以编辑式排版展示地方美食档案，支持分类筛选、关键词搜索与详情浏览。</p>
    </section>

    <section class="section-block filter-panel">
      <div class="filter-row">
        <input v-model="filters.keyword" class="field" placeholder="按名称或地区搜索档案">
        <button class="gradient-button search-button" @click="loadArchives(1)">搜索</button>
      </div>
      <div class="tag-row">
        <button :class="['tag', !filters.categoryId && 'active']" @click="changeCategory('')">全部档案</button>
        <button
          v-for="category in categories"
          :key="category.id"
          :class="['tag', String(filters.categoryId) === String(category.id) && 'active']"
          @click="changeCategory(category.id)"
        >
          {{ category.name }}
        </button>
      </div>
    </section>

    <div v-if="loading" class="empty-state">档案加载中...</div>
    <div v-else-if="archives.length" class="archive-grid">
      <ArchiveCard v-for="archive in archives" :key="archive.id" :archive="archive" />
    </div>
    <EmptyBlock v-else title="没有找到匹配档案" description="你可以换一个关键词，或者在后台增加新的档案记录。" />

    <div class="pager">
      <button class="ghost-button pager-button" :disabled="pagination.current <= 1" @click="loadArchives(pagination.current - 1)">上一页</button>
      <span>第 {{ pagination.current }} 页 / 共 {{ Math.max(1, Math.ceil(pagination.total / pagination.size)) }} 页</span>
      <button
        class="ghost-button pager-button"
        :disabled="pagination.current >= Math.ceil(pagination.total / pagination.size || 1)"
        @click="loadArchives(pagination.current + 1)"
      >
        下一页
      </button>
    </div>
  </main>
</template>

<style scoped>
.archive-page {
  padding: 42px 0 0;
}

.archive-intro {
  margin-bottom: 22px;
}

.filter-panel {
  margin-bottom: 30px;
}

.filter-row {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 14px;
}

.search-button {
  padding: 0 22px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.archive-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 24px;
}

.pager {
  display: flex;
  justify-content: center;
  gap: 18px;
  align-items: center;
  margin-top: 32px;
  color: var(--color-secondary-soft);
  font-weight: 700;
}

.pager-button {
  padding: 12px 18px;
}

@media (max-width: 980px) {
  .archive-grid {
    grid-template-columns: 1fr;
  }

  .filter-row {
    grid-template-columns: 1fr;
  }

  .pager {
    flex-direction: column;
  }
}
</style>
