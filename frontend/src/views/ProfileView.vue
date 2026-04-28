<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getMyFavoritesApi, getMyRecognitionsApi, updateProfileApi, uploadImageApi } from '../api'
import ArchiveCard from '../components/ArchiveCard.vue'
import EmptyBlock from '../components/EmptyBlock.vue'
import { formatDate } from '../composables/useFormat'
import { onImageError, resolveMedia } from '../composables/useAssets'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const activeTab = ref('profile')
const saving = ref(false)
const favorites = ref([])
const recognitions = ref([])

const profileForm = reactive({
  nickname: '',
  avatar: '',
  phone: '',
})

async function loadProfileData() {
  await authStore.fetchCurrentUser()
  profileForm.nickname = authStore.user?.nickname || ''
  profileForm.avatar = authStore.user?.avatar || ''
  profileForm.phone = authStore.user?.phone || ''
  const [favoriteRes, recognitionRes] = await Promise.all([getMyFavoritesApi(), getMyRecognitionsApi()])
  favorites.value = favoriteRes.data || []
  recognitions.value = recognitionRes.data || []
}

async function saveProfile() {
  saving.value = true
  try {
    const response = await updateProfileApi(profileForm)
    authStore.setUser(response.data)
    window.alert('个人信息已更新')
  } catch (error) {
    window.alert(error.message)
  } finally {
    saving.value = false
  }
}

async function uploadAvatar(event) {
  const selected = event.target.files?.[0]
  if (!selected) return
  const formData = new FormData()
  formData.append('file', selected)
  const response = await uploadImageApi(formData)
  profileForm.avatar = response.data.url
}

onMounted(loadProfileData)
</script>

<template>
  <main class="container profile-page">
    <div class="profile-shell">
      <aside class="paper-card side-menu">
        <p class="small-muted">User Menu</p>
        <h2 class="headline-font">{{ authStore.user?.nickname || '个人中心' }}</h2>
        <button :class="['menu-button', activeTab === 'profile' && 'active']" @click="activeTab = 'profile'">我的资料</button>
        <button :class="['menu-button', activeTab === 'favorites' && 'active']" @click="activeTab = 'favorites'">我的收藏</button>
        <button :class="['menu-button', activeTab === 'records' && 'active']" @click="activeTab = 'records'">AI 识别历史</button>
      </aside>

      <section class="content-area">
        <div v-if="activeTab === 'profile'" class="paper-card content-card">
          <div class="section-head">
            <div>
              <h1 class="headline-font">我的资料</h1>
              <p class="small-muted">你可以在这里维护昵称、头像和手机信息。</p>
            </div>
            <button class="gradient-button action-button" :disabled="saving" @click="saveProfile">{{ saving ? '保存中...' : '保存修改' }}</button>
          </div>

          <div class="profile-grid">
            <div class="avatar-block">
              <img
                class="avatar-image"
                :src="resolveMedia(profileForm.avatar, authStore.user?.username, 'avatar')"
                alt="avatar"
                @error="onImageError($event, authStore.user?.username, 'avatar')"
              >
              <label class="ghost-button upload-avatar">
                <input hidden accept="image/*" type="file" @change="uploadAvatar">
                上传头像
              </label>
            </div>
            <div class="form-grid">
              <label>
                <span>昵称</span>
                <input v-model="profileForm.nickname" class="field">
              </label>
              <label>
                <span>用户名</span>
                <input :value="authStore.user?.username" class="field" disabled>
              </label>
              <label>
                <span>手机号</span>
                <input v-model="profileForm.phone" class="field">
              </label>
              <label>
                <span>角色</span>
                <input :value="authStore.user?.role" class="field" disabled>
              </label>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'favorites'" class="content-card">
          <div class="section-head">
            <div>
              <h1 class="headline-font">我的收藏</h1>
              <p class="small-muted">收藏内容来自档案详情页的收藏操作。</p>
            </div>
          </div>
          <div v-if="favorites.length" class="favorite-grid">
            <ArchiveCard
              v-for="item in favorites"
              :key="item.favoriteId"
              :archive="{ id: item.archiveId, name: item.archiveName, intro: item.region, categoryName: item.categoryName, region: item.region, coverImage: item.coverImage, isHeritage: 1, viewCount: 0 }"
            />
          </div>
          <EmptyBlock v-else title="还没有收藏" description="去档案详情页收藏你感兴趣的地方美食。" />
        </div>

        <div v-else class="content-card">
          <div class="section-head">
            <div>
              <h1 class="headline-font">AI 识别历史</h1>
              <p class="small-muted">展示后端保存的识别记录和档案匹配结果。</p>
            </div>
          </div>
          <div v-if="recognitions.length" class="record-grid">
            <article v-for="record in recognitions" :key="record.recordId" class="paper-card record-card">
              <img
                :src="resolveMedia(record.imageUrl, record.aiName)"
                :alt="record.aiName"
                @error="onImageError($event, record.aiName)"
              >
              <div class="record-body">
                <div class="record-top">
                  <h3 class="headline-font">{{ record.foodName || record.aiName }}</h3>
                  <span class="status-pill status-tech">{{ record.confidence }}</span>
                </div>
                <p>{{ record.intro || '暂无对应档案简介。' }}</p>
                <div class="record-bottom">
                  <span>{{ formatDate(record.createTime) }}</span>
                  <span>{{ record.region || '未匹配地区' }}</span>
                </div>
              </div>
            </article>
          </div>
          <EmptyBlock v-else title="还没有识别记录" description="上传图片完成 AI 识别后，这里会自动出现历史记录。" />
        </div>
      </section>
    </div>
  </main>
</template>

<style scoped>
.profile-page {
  padding: 42px 0 0;
}

.profile-shell {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 24px;
}

.side-menu {
  padding: 22px;
  align-self: start;
}

.side-menu h2 {
  margin: 8px 0 18px;
  font-size: 28px;
}

.menu-button {
  width: 100%;
  border: none;
  background: transparent;
  text-align: left;
  padding: 14px 16px;
  border-radius: 14px;
  color: var(--color-secondary-soft);
  font-weight: 700;
}

.menu-button.active {
  background: var(--color-primary);
  color: white;
}

.content-card {
  display: grid;
  gap: 20px;
}

.content-card.paper-card,
.content-card:not(.paper-card) {
  background: transparent;
}

.content-area > div {
  padding: 28px;
  border-radius: 22px;
  background: var(--color-surface-low);
}

.section-head {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  align-items: flex-start;
}

.section-head h1 {
  margin: 0 0 8px;
  font-size: 36px;
}

.action-button {
  padding: 14px 20px;
}

.profile-grid {
  display: grid;
  grid-template-columns: 220px 1fr;
  gap: 24px;
}

.avatar-block {
  display: grid;
  justify-items: center;
  gap: 16px;
}

.avatar-image {
  width: 180px;
  height: 180px;
  border-radius: 999px;
  object-fit: cover;
  box-shadow: var(--shadow-soft);
}

.upload-avatar {
  padding: 10px 18px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

label span {
  display: block;
  margin-bottom: 8px;
  font-weight: 700;
  color: var(--color-secondary-soft);
}

.favorite-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 24px;
}

.record-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 24px;
}

.record-card {
  overflow: hidden;
}

.record-card img {
  width: 100%;
  height: 220px;
  object-fit: cover;
}

.record-body {
  padding: 20px;
}

.record-top,
.record-bottom {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.record-top h3 {
  margin: 0 0 10px;
  font-size: 28px;
}

.record-body p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.7;
}

.record-bottom {
  margin-top: 14px;
  color: var(--color-secondary-soft);
  font-size: 13px;
  font-weight: 700;
}

@media (max-width: 980px) {
  .profile-shell,
  .profile-grid,
  .favorite-grid,
  .record-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .section-head {
    flex-direction: column;
  }
}
</style>
