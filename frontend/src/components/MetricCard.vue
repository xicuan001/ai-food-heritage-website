<script setup>
defineProps({
  title: String,
  value: [String, Number],
  icon: String,
  hint: String,
})
</script>

<template>
  <div class="metric-card soft-card">
    <div class="metric-top">
      <div class="metric-icon">
        <span class="material-symbols-outlined">{{ icon }}</span>
      </div>
      <span class="status-pill status-tech">{{ hint }}</span>
    </div>
    <strong>{{ value }}</strong>
    <p>{{ title }}</p>
  </div>
</template>

<style scoped>
.metric-card {
  padding: 24px;
}

.metric-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.metric-icon {
  width: 48px;
  height: 48px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  background: rgba(158, 32, 22, 0.08);
  color: var(--color-primary);
}

strong {
  display: block;
  margin-top: 22px;
  font-size: 34px;
  color: var(--color-text);
}

p {
  margin: 8px 0 0;
  color: var(--color-secondary-soft);
}
</style>
