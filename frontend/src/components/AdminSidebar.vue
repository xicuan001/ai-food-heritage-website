<script setup>
defineProps({
  currentTab: {
    type: String,
    required: true,
  },
})

const emit = defineEmits(['change'])

const tabs = [
  ['dashboard', '控制台', 'dashboard'],
  ['archives', '档案管理', 'inventory_2'],
  ['categories', '分类管理', 'category'],
  ['shops', '店铺管理', 'storefront'],
  ['comments', '评论管理', 'forum'],
  ['recognitions', 'AI日志', 'history_edu'],
  ['users', '用户管理', 'group'],
]
</script>

<template>
  <aside class="admin-sidebar">
    <div class="brand-block">
      <div class="headline-font brand">Admin Center</div>
      <p>Heritage Intelligence Console</p>
    </div>
    <button
      v-for="[key, label, icon] in tabs"
      :key="key"
      :class="['side-link', currentTab === key && 'active']"
      @click="emit('change', key)"
    >
      <span class="material-symbols-outlined">{{ icon }}</span>
      <span>{{ label }}</span>
    </button>
  </aside>
</template>

<style scoped>
.admin-sidebar {
  width: 260px;
  min-height: 100vh;
  padding: 24px 14px;
  background: rgba(250, 249, 245, 0.96);
  border-right: 1px solid rgba(225, 191, 185, 0.24);
  position: sticky;
  top: 0;
}

.brand-block {
  padding: 12px 12px 20px;
}

.brand {
  color: var(--color-primary);
  font-size: 28px;
  font-weight: 700;
}

.brand-block p {
  margin: 8px 0 0;
  color: var(--color-text-soft);
  font-size: 13px;
}

.side-link {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
  border: none;
  background: transparent;
  color: var(--color-secondary-soft);
  padding: 14px 16px;
  border-radius: 14px;
  margin-bottom: 8px;
  text-align: left;
  transition: background 0.2s ease, transform 0.2s ease;
}

.side-link:hover {
  background: var(--color-surface-low);
}

.side-link.active {
  background: var(--color-primary);
  color: white;
}

@media (max-width: 960px) {
  .admin-sidebar {
    width: 100%;
    min-height: auto;
    position: static;
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
    gap: 8px;
  }

  .brand-block {
    grid-column: 1 / -1;
  }

  .side-link {
    margin-bottom: 0;
  }
}
</style>
