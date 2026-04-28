<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { addRecognitionToArchiveApi, recognizeFoodApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { onImageError, resolveMedia } from '../composables/useAssets'
import EmptyBlock from '../components/EmptyBlock.vue'

const authStore = useAuthStore()
const router = useRouter()
const file = ref(null)
const previewUrl = ref('')
const result = ref(null)
const loading = ref(false)
const savingArchive = ref(false)
const errorMessage = ref('')

function chooseFile(event) {
  const selected = event.target.files?.[0]
  if (!selected) return
  file.value = selected
  previewUrl.value = URL.createObjectURL(selected)
}

async function startRecognition() {
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: '/ai-recognition' } })
    return
  }
  if (!file.value) {
    errorMessage.value = '请先选择一张图片。'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const formData = new FormData()
    formData.append('file', file.value)
    const response = await recognizeFoodApi(formData)
    result.value = response.data
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    loading.value = false
  }
}

async function addToArchive() {
  if (!result.value?.recordId || result.value.archiveId || !authStore.isAdmin) return
  savingArchive.value = true
  errorMessage.value = ''
  try {
    const response = await addRecognitionToArchiveApi(result.value.recordId)
    result.value.archiveId = response.data
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    savingArchive.value = false
  }
}
</script>

<template>
  <main class="container page-wrap">
    <header class="page-header">
      <h1 class="page-title">AI 智能美食识别</h1>
      <p class="small-muted">上传地方特色小吃图片，识别结果会自动联动本地档案库并沉淀为个人识别历史。</p>
    </header>

    <div class="split-grid">
      <section class="section-block">
        <label class="upload-panel">
          <input accept="image/*" hidden type="file" @change="chooseFile">
          <template v-if="previewUrl">
            <img class="preview-image" :src="previewUrl" alt="预览图">
            <div class="scan-overlay">
              <div class="scan-line" />
              <span class="status-pill status-tech">AI ready</span>
            </div>
          </template>
          <template v-else>
            <span class="material-symbols-outlined upload-icon">add_a_photo</span>
            <strong class="headline-font">点击上传或拖拽图片</strong>
            <p>支持 JPG / PNG，推荐上传清晰的俯拍或近景食物照片。</p>
          </template>
        </label>
        <div v-if="errorMessage" class="feedback">{{ errorMessage }}</div>
        <button class="gradient-button action-button" :disabled="loading" @click="startRecognition">
          {{ loading ? '识别中...' : '开始识别' }}
        </button>
      </section>

      <section class="paper-card result-panel">
        <template v-if="result">
          <div class="result-head">
            <div>
              <div class="status-pill status-tech">AI 置信度 {{ result.confidence }}</div>
              <h2 class="headline-font">{{ result.foodName || result.aiName }}</h2>
              <p class="small-muted">{{ result.region || '待补充地区信息' }}</p>
            </div>
            <div class="result-status">
              <div class="status-pill status-primary">{{ result.foodCategory || '待补充分类' }}</div>
              <div class="status-pill">{{ result.archiveId ? '已入库' : '未入库' }}</div>
            </div>
          </div>
          <div class="action-row">
            <router-link
              v-if="result.archiveId"
              class="ghost-button mini-button"
              :to="{ name: 'archive-detail', params: { id: result.archiveId } }"
            >
              查看档案详情
            </router-link>
            <button
              v-else-if="authStore.isAdmin"
              class="ghost-button mini-button"
              :disabled="savingArchive"
              @click="addToArchive"
            >
              {{ savingArchive ? '加入中...' : '一键加入数据库' }}
            </button>
            <span v-else class="small-muted">当前未入库，管理员登录后可一键加入数据库。</span>
          </div>
          <div class="result-grid">
            <div>
              <h3>AI 识别结果</h3>
              <p>{{ result.aiName }}</p>
            </div>
            <div>
              <h3>文化概述</h3>
              <p>{{ result.description || '暂无概述。' }}</p>
            </div>
            <div>
              <h3>图片记录</h3>
              <img
                class="result-thumb"
                :src="resolveMedia(result.imageUrl, result.aiName)"
                :alt="result.aiName"
                @error="onImageError($event, result.aiName)"
              >
            </div>
            <div>
              <h3>简介</h3>
              <p>{{ result.intro || '当前未匹配到本地档案，可继续扩充档案库。' }}</p>
            </div>
            <div>
              <h3>传承历史</h3>
              <p>{{ result.history || '暂无历史资料。' }}</p>
            </div>
            <div>
              <h3>主要用料</h3>
              <p>{{ result.ingredients || '暂无用料信息。' }}</p>
            </div>
            <div>
              <h3>民俗文化</h3>
              <p>{{ result.custom || '暂无民俗说明。' }}</p>
            </div>
            <div>
              <h3>制作工艺</h3>
              <p>{{ result.processText || '暂无制作工艺说明。' }}</p>
            </div>
          </div>
          <div class="tag-row">
            <span v-for="item in result.similarityFoods || []" :key="item" class="tag">{{ item }}</span>
          </div>
        </template>
        <EmptyBlock v-else title="等待识别" description="上传图片后，这里会展示 AI 返回的名称、置信度和档案匹配信息。" />
      </section>
    </div>
  </main>
</template>

<style scoped>
.page-wrap {
  padding: 44px 0 0;
}

.page-header {
  margin-bottom: 28px;
}

.upload-panel {
  position: relative;
  display: grid;
  place-items: center;
  min-height: 520px;
  border: 2px dashed rgba(225, 191, 185, 0.4);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.55);
  overflow: hidden;
  text-align: center;
  padding: 28px;
}

.upload-icon {
  font-size: 60px;
  color: var(--color-primary);
}

.upload-panel strong {
  margin-top: 16px;
  font-size: 28px;
}

.upload-panel p {
  max-width: 320px;
  color: var(--color-text-soft);
  line-height: 1.7;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.scan-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 26px;
  background: rgba(0, 111, 168, 0.08);
}

.scan-line {
  position: absolute;
  left: 0;
  right: 0;
  top: 32px;
  height: 2px;
  background: linear-gradient(90deg, transparent, var(--color-tech), transparent);
  animation: scan 2.2s linear infinite;
}

@keyframes scan {
  from { transform: translateY(0); }
  to { transform: translateY(420px); }
}

.feedback {
  margin-top: 14px;
  color: var(--color-danger);
  font-weight: 700;
}

.action-button {
  width: 100%;
  margin-top: 18px;
  padding: 16px;
}

.result-panel {
  padding: 28px;
}

.result-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
  margin-bottom: 22px;
}

.result-status {
  display: grid;
  gap: 10px;
  justify-items: end;
}

.result-head h2 {
  margin: 12px 0 8px;
  font-size: 44px;
}

.action-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}

.mini-button {
  padding: 10px 16px;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.result-grid > div {
  padding: 18px;
  border-radius: 16px;
  background: var(--color-surface-low);
}

.result-grid h3 {
  margin: 0 0 10px;
  color: var(--color-secondary);
}

.result-grid p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.75;
}

.result-thumb {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 14px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

@media (max-width: 900px) {
  .result-grid {
    grid-template-columns: 1fr;
  }

  .result-head {
    flex-direction: column;
  }

  .result-status {
    justify-items: start;
  }
}
</style>
