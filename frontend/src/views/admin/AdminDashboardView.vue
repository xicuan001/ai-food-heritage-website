<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  deleteAdminCommentApi,
  deleteArchiveApi,
  deleteCategoryApi,
  deleteShopApi,
  getAdminCommentsApi,
  getAdminOverviewApi,
  getAdminRecognitionsApi,
  getAdminUsersApi,
  getArchivesApi,
  getCategoriesApi,
  getShopsApi,
  saveArchiveApi,
  saveCategoryApi,
  saveShopApi,
  uploadAudioApi,
  uploadImageApi,
} from '../../api'
import EmptyBlock from '../../components/EmptyBlock.vue'
import MetricCard from '../../components/MetricCard.vue'
import { formatDate, truncate } from '../../composables/useFormat'
import { onImageError, resolveMedia } from '../../composables/useAssets'

const route = useRoute()
const router = useRouter()
const currentTab = computed(() => route.query.tab || 'dashboard')

const overview = ref({})
const categories = ref([])
const archives = ref([])
const shops = ref([])
const comments = ref([])
const recognitions = ref([])
const users = ref([])
const loading = ref(false)

const modalType = ref('')

const categoryForm = reactive({
  id: null,
  name: '',
  sort: 1,
})

const archiveForm = reactive({
  id: null,
  name: '',
  categoryId: '',
  region: '',
  isHeritage: 1,
  intro: '',
  history: '',
  ingredients: '',
  custom: '',
  processText: '',
  coverImage: '',
  audioUrl: '',
})

const shopForm = reactive({
  id: null,
  name: '',
  categoryId: '',
  archiveId: '',
  address: '',
  longitude: '',
  latitude: '',
  businessHours: '',
  phone: '',
  intro: '',
  coverImage: '',
  navigationUrl: '',
})

async function loadAllData() {
  loading.value = true
  try {
    const [overviewRes, categoryRes, archiveRes, shopRes, commentRes, recognitionRes, userRes] = await Promise.all([
      getAdminOverviewApi(),
      getCategoriesApi(),
      getArchivesApi({ current: 1, size: 50 }),
      getShopsApi({ current: 1, size: 50 }),
      getAdminCommentsApi(),
      getAdminRecognitionsApi(),
      getAdminUsersApi(),
    ])
    overview.value = overviewRes.data || {}
    categories.value = categoryRes.data || []
    archives.value = archiveRes.data.records || []
    shops.value = shopRes.data.records || []
    comments.value = commentRes.data || []
    recognitions.value = recognitionRes.data || []
    users.value = userRes.data || []
  } finally {
    loading.value = false
  }
}

function changeTab(tab) {
  router.replace({ query: { tab } })
}

function resetCategoryForm() {
  Object.assign(categoryForm, { id: null, name: '', sort: 1 })
}

function resetArchiveForm() {
  Object.assign(archiveForm, {
    id: null,
    name: '',
    categoryId: '',
    region: '',
    isHeritage: 1,
    intro: '',
    history: '',
    ingredients: '',
    custom: '',
    processText: '',
    coverImage: '',
    audioUrl: '',
  })
}

function resetShopForm() {
  Object.assign(shopForm, {
    id: null,
    name: '',
    categoryId: '',
    archiveId: '',
    address: '',
    longitude: '',
    latitude: '',
    businessHours: '',
    phone: '',
    intro: '',
    coverImage: '',
    navigationUrl: '',
  })
}

function openCategoryModal(item) {
  resetCategoryForm()
  if (item) Object.assign(categoryForm, item)
  modalType.value = 'category'
}

function openArchiveModal(item) {
  resetArchiveForm()
  if (item) Object.assign(archiveForm, item)
  modalType.value = 'archive'
}

function openShopModal(item) {
  resetShopForm()
  if (item) Object.assign(shopForm, item)
  modalType.value = 'shop'
}

function closeModal() {
  modalType.value = ''
}

async function saveCategory() {
  await saveCategoryApi({ ...categoryForm, sort: Number(categoryForm.sort) })
  closeModal()
  await loadAllData()
}

async function saveArchive() {
  await saveArchiveApi({
    ...archiveForm,
    categoryId: Number(archiveForm.categoryId),
    isHeritage: Number(archiveForm.isHeritage),
  })
  closeModal()
  await loadAllData()
}

async function saveShop() {
  await saveShopApi({
    ...shopForm,
    categoryId: Number(shopForm.categoryId),
    archiveId: shopForm.archiveId ? Number(shopForm.archiveId) : null,
    longitude: Number(shopForm.longitude),
    latitude: Number(shopForm.latitude),
  })
  closeModal()
  await loadAllData()
}

async function confirmDelete(type, id) {
  if (!window.confirm('确认删除这条记录吗？')) return
  if (type === 'category') await deleteCategoryApi(id)
  if (type === 'archive') await deleteArchiveApi(id)
  if (type === 'shop') await deleteShopApi(id)
  if (type === 'comment') await deleteAdminCommentApi(id)
  await loadAllData()
}

async function uploadFile(event, field, kind = 'image') {
  const selected = event.target.files?.[0]
  if (!selected) return
  const formData = new FormData()
  formData.append('file', selected)
  const response = kind === 'audio' ? await uploadAudioApi(formData) : await uploadImageApi(formData)
  if (modalType.value === 'archive') {
    archiveForm[field] = response.data.url
  }
  if (modalType.value === 'shop') {
    shopForm[field] = response.data.url
  }
}

function categoryNameById(categoryId) {
  return categories.value.find((item) => Number(item.id) === Number(categoryId))?.name || '--'
}

function archiveNameById(archiveId) {
  return archives.value.find((item) => Number(item.id) === Number(archiveId))?.name || '--'
}

watch(
  () => route.query.tab,
  (value) => {
    if (!value) {
      router.replace({ query: { tab: 'dashboard' } })
    }
  },
  { immediate: true },
)

onMounted(loadAllData)
</script>

<template>
  <section>
    <div v-if="loading" class="empty-state">后台数据加载中...</div>

    <template v-else>
      <section v-if="currentTab === 'dashboard'" class="grid-auto">
        <div class="grid-metrics">
          <MetricCard title="档案总数" :value="overview.archiveCount || 0" icon="inventory_2" hint="Archive" />
          <MetricCard title="分类总数" :value="overview.categoryCount || 0" icon="category" hint="Category" />
          <MetricCard title="店铺总数" :value="overview.shopCount || 0" icon="storefront" hint="Store" />
          <MetricCard title="识别记录" :value="overview.recognitionCount || 0" icon="history_edu" hint="AI Log" />
        </div>
        <div class="grid-metrics">
          <MetricCard title="评论总数" :value="overview.commentCount || 0" icon="forum" hint="Comment" />
          <MetricCard title="用户总数" :value="overview.userCount || 0" icon="group" hint="User" />
          <div class="section-block dashboard-note">
            <h2 class="headline-font">后台说明</h2>
            <p>这里保留了模板里的控制台节奏，但只实现课程设计需要的轻量管理能力，不引入复杂审批流或企业化模块。</p>
          </div>
        </div>
      </section>

      <section v-if="currentTab === 'archives'" class="paper-card admin-panel">
        <div class="panel-head">
          <div>
            <h2 class="headline-font">档案管理</h2>
            <p class="small-muted">新增、编辑、删除美食非遗档案。</p>
          </div>
          <button class="gradient-button panel-button" @click="openArchiveModal()">新增档案</button>
        </div>
        <div class="table-wrap">
          <table class="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>封面</th>
                <th>名称</th>
                <th>分类</th>
                <th>地区</th>
                <th>非遗</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in archives" :key="item.id">
                <td>#{{ item.id }}</td>
                <td>
                  <img class="table-cover" :src="resolveMedia(item.coverImage, item.name)" :alt="item.name" @error="onImageError($event, item.name)">
                </td>
                <td>{{ item.name }}</td>
                <td>{{ item.categoryName }}</td>
                <td>{{ item.region }}</td>
                <td><span class="status-pill" :class="item.isHeritage ? 'status-primary' : 'status-tech'">{{ item.isHeritage ? '是' : '否' }}</span></td>
                <td>{{ formatDate(item.createTime) }}</td>
                <td class="action-cell">
                  <button class="action-link" @click="openArchiveModal(item)">编辑</button>
                  <button class="action-link danger" @click="confirmDelete('archive', item.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section v-if="currentTab === 'categories'" class="paper-card admin-panel">
        <div class="panel-head">
          <div>
            <h2 class="headline-font">分类管理</h2>
            <p class="small-muted">维护档案与店铺共用的分类数据。</p>
          </div>
          <button class="gradient-button panel-button" @click="openCategoryModal()">新增分类</button>
        </div>
        <div class="table-wrap">
          <table class="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>名称</th>
                <th>排序</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in categories" :key="item.id">
                <td>#{{ item.id }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.sort }}</td>
                <td>{{ formatDate(item.createTime) }}</td>
                <td class="action-cell">
                  <button class="action-link" @click="openCategoryModal(item)">编辑</button>
                  <button class="action-link danger" @click="confirmDelete('category', item.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section v-if="currentTab === 'shops'" class="paper-card admin-panel">
        <div class="panel-head">
          <div>
            <h2 class="headline-font">店铺管理</h2>
            <p class="small-muted">维护门店坐标、营业时间、导航链接和封面图。</p>
          </div>
          <button class="gradient-button panel-button" @click="openShopModal()">新增店铺</button>
        </div>
        <div class="table-wrap">
          <table class="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>店铺</th>
                <th>分类</th>
                <th>关联档案</th>
                <th>地址</th>
                <th>营业时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in shops" :key="item.id">
                <td>#{{ item.id }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.categoryName }}</td>
                <td>{{ archiveNameById(item.archiveId) }}</td>
                <td>{{ truncate(item.address, 32) }}</td>
                <td>{{ item.businessHours }}</td>
                <td class="action-cell">
                  <button class="action-link" @click="openShopModal(item)">编辑</button>
                  <button class="action-link danger" @click="confirmDelete('shop', item.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section v-if="currentTab === 'comments'" class="paper-card admin-panel">
        <div class="panel-head">
          <div>
            <h2 class="headline-font">评论管理</h2>
            <p class="small-muted">管理员可查看并删除不当评论。</p>
          </div>
        </div>
        <div v-if="comments.length" class="table-wrap">
          <table class="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>用户</th>
                <th>评分</th>
                <th>内容</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in comments" :key="item.id">
                <td>#{{ item.id }}</td>
                <td>{{ item.nickname || item.username }}</td>
                <td>{{ item.score }}</td>
                <td>{{ item.content }}</td>
                <td>{{ formatDate(item.createTime) }}</td>
                <td class="action-cell">
                  <button class="action-link danger" @click="confirmDelete('comment', item.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <EmptyBlock v-else title="暂无评论数据" description="当前没有评论需要管理。" />
      </section>

      <section v-if="currentTab === 'recognitions'" class="paper-card admin-panel">
        <div class="panel-head">
          <div>
            <h2 class="headline-font">AI 识别日志</h2>
            <p class="small-muted">查看用户上传图片后的识别结果与匹配情况。</p>
          </div>
        </div>
        <div v-if="recognitions.length" class="table-wrap">
          <table class="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>用户</th>
                <th>图片</th>
                <th>识别名称</th>
                <th>置信度</th>
                <th>描述</th>
                <th>时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in recognitions" :key="item.id">
                <td>#{{ item.id }}</td>
                <td>{{ item.nickname || item.username }}</td>
                <td><img class="table-cover" :src="resolveMedia(item.imageUrl, item.aiName)" :alt="item.aiName" @error="onImageError($event, item.aiName)"></td>
                <td>{{ item.aiName }}</td>
                <td>{{ item.confidence }}</td>
                <td>{{ truncate(item.description, 60) }}</td>
                <td>{{ formatDate(item.createTime) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <EmptyBlock v-else title="暂无识别日志" description="目前还没有用户上传识别记录。" />
      </section>

      <section v-if="currentTab === 'users'" class="paper-card admin-panel">
        <div class="panel-head">
          <div>
            <h2 class="headline-font">用户列表</h2>
            <p class="small-muted">展示当前系统内用户信息。</p>
          </div>
        </div>
        <div v-if="users.length" class="table-wrap">
          <table class="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>昵称</th>
                <th>角色</th>
                <th>手机号</th>
                <th>创建时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in users" :key="item.id">
                <td>#{{ item.id }}</td>
                <td>{{ item.username }}</td>
                <td>{{ item.nickname }}</td>
                <td><span class="status-pill" :class="item.role === 'admin' ? 'status-primary' : 'status-tech'">{{ item.role }}</span></td>
                <td>{{ item.phone || '--' }}</td>
                <td>{{ formatDate(item.createTime) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <EmptyBlock v-else title="暂无用户数据" description="当前没有用户可显示。" />
      </section>
    </template>

    <div v-if="modalType" class="overlay" @click.self="closeModal">
      <div class="modal">
        <div class="panel-head modal-head">
          <div>
            <h2 class="headline-font">
              {{ modalType === 'category' ? (categoryForm.id ? '编辑分类' : '新增分类') : modalType === 'archive' ? (archiveForm.id ? '编辑档案' : '新增档案') : (shopForm.id ? '编辑店铺' : '新增店铺') }}
            </h2>
          </div>
          <button class="ghost-button panel-button" @click="closeModal">关闭</button>
        </div>

        <form v-if="modalType === 'category'" class="modal-grid" @submit.prevent="saveCategory">
          <label>
            <span>分类名称</span>
            <input v-model="categoryForm.name" class="field">
          </label>
          <label>
            <span>排序</span>
            <input v-model="categoryForm.sort" class="field" type="number">
          </label>
          <button class="gradient-button panel-button">保存分类</button>
        </form>

        <form v-else-if="modalType === 'archive'" class="modal-grid modal-grid-wide" @submit.prevent="saveArchive">
          <label><span>名称</span><input v-model="archiveForm.name" class="field"></label>
          <label>
            <span>分类</span>
            <select v-model="archiveForm.categoryId" class="field">
              <option value="">请选择分类</option>
              <option v-for="item in categories" :key="item.id" :value="item.id">{{ item.name }}</option>
            </select>
          </label>
          <label><span>地区</span><input v-model="archiveForm.region" class="field"></label>
          <label>
            <span>是否非遗</span>
            <select v-model="archiveForm.isHeritage" class="field">
              <option :value="1">是</option>
              <option :value="0">否</option>
            </select>
          </label>
          <label class="full"><span>简介</span><textarea v-model="archiveForm.intro" class="field" rows="3"></textarea></label>
          <label class="full"><span>历史</span><textarea v-model="archiveForm.history" class="field" rows="3"></textarea></label>
          <label class="full"><span>主要用料</span><textarea v-model="archiveForm.ingredients" class="field" rows="2"></textarea></label>
          <label class="full"><span>民俗文化</span><textarea v-model="archiveForm.custom" class="field" rows="2"></textarea></label>
          <label class="full"><span>制作工艺</span><textarea v-model="archiveForm.processText" class="field" rows="2"></textarea></label>
          <label><span>封面图 URL</span><input v-model="archiveForm.coverImage" class="field"></label>
          <label class="upload-label">
            <span>上传封面图</span>
            <input class="field" type="file" accept="image/*" @change="uploadFile($event, 'coverImage', 'image')">
          </label>
          <label><span>音频 URL</span><input v-model="archiveForm.audioUrl" class="field"></label>
          <label class="upload-label">
            <span>上传音频</span>
            <input class="field" type="file" accept="audio/*" @change="uploadFile($event, 'audioUrl', 'audio')">
          </label>
          <button class="gradient-button panel-button full">保存档案</button>
        </form>

        <form v-else class="modal-grid modal-grid-wide" @submit.prevent="saveShop">
          <label><span>店铺名称</span><input v-model="shopForm.name" class="field"></label>
          <label>
            <span>分类</span>
            <select v-model="shopForm.categoryId" class="field">
              <option value="">请选择分类</option>
              <option v-for="item in categories" :key="item.id" :value="item.id">{{ item.name }}</option>
            </select>
          </label>
          <label>
            <span>关联档案</span>
            <select v-model="shopForm.archiveId" class="field">
              <option value="">不关联</option>
              <option v-for="item in archives" :key="item.id" :value="item.id">{{ item.name }}</option>
            </select>
          </label>
          <label><span>营业时间</span><input v-model="shopForm.businessHours" class="field"></label>
          <label class="full"><span>地址</span><input v-model="shopForm.address" class="field"></label>
          <label><span>经度</span><input v-model="shopForm.longitude" class="field"></label>
          <label><span>纬度</span><input v-model="shopForm.latitude" class="field"></label>
          <label><span>电话</span><input v-model="shopForm.phone" class="field"></label>
          <label><span>导航链接</span><input v-model="shopForm.navigationUrl" class="field"></label>
          <label class="full"><span>简介</span><textarea v-model="shopForm.intro" class="field" rows="3"></textarea></label>
          <label><span>封面图 URL</span><input v-model="shopForm.coverImage" class="field"></label>
          <label class="upload-label">
            <span>上传封面图</span>
            <input class="field" type="file" accept="image/*" @change="uploadFile($event, 'coverImage', 'image')">
          </label>
          <button class="gradient-button panel-button full">保存店铺</button>
        </form>
      </div>
    </div>
  </section>
</template>

<style scoped>
.grid-metrics {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.dashboard-note {
  grid-column: span 2;
}

.dashboard-note h2 {
  margin: 0;
  font-size: 28px;
}

.dashboard-note p {
  margin: 14px 0 0;
  color: var(--color-text-soft);
  line-height: 1.8;
}

.admin-panel {
  padding: 24px;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
  margin-bottom: 18px;
}

.panel-head h2 {
  margin: 0 0 8px;
  font-size: 32px;
}

.panel-button {
  padding: 12px 18px;
}

.table-cover {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  object-fit: cover;
}

.action-cell {
  display: flex;
  gap: 10px;
}

.action-link {
  border: none;
  background: transparent;
  color: var(--color-primary);
  font-weight: 700;
}

.action-link.danger {
  color: var(--color-danger);
}

.modal-head {
  position: sticky;
  top: 0;
  background: white;
  z-index: 2;
}

.modal-grid {
  display: grid;
  gap: 16px;
}

.modal-grid-wide {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.modal-grid label span {
  display: block;
  margin-bottom: 8px;
  font-weight: 700;
  color: var(--color-secondary-soft);
}

.modal-grid .full {
  grid-column: 1 / -1;
}

.upload-label input[type="file"] {
  padding: 12px;
}

@media (max-width: 1080px) {
  .grid-metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .grid-metrics,
  .modal-grid-wide {
    grid-template-columns: 1fr;
  }

  .panel-head {
    flex-direction: column;
  }

  .action-cell {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
