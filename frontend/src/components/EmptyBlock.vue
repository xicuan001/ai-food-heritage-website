<script setup>
defineProps({
  title: {
    type: String,
    default: '暂无数据',
  },
  description: {
    type: String,
    default: '当前没有可展示的内容。',
  },
})
</script>

<template>
  <div class="empty-state">
    <div class="material-symbols-outlined icon">history_edu</div>
    <h3>{{ title }}</h3>
    <p>{{ description }}</p>
  </div>
</template>

<style scoped>
.icon {
  font-size: 42px;
  color: var(--color-primary);
  margin-bottom: 12px;
}

h3 {
  margin: 0 0 8px;
  font-family: "Noto Serif", serif;
  font-size: 24px;
}

p {
  margin: 0;
  line-height: 1.7;
}
</style>
