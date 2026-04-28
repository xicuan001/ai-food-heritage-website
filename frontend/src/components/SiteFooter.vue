<template>
  <footer class="site-footer">
    <div class="container footer-shell">
      <div>
        <div class="headline-font footer-brand">Heritage &amp; Intelligence</div>
        <p class="footer-text">让地方特色美食在数字时代被看见、被识别、被传承。</p>
      </div>
      <div class="footer-links">
        <router-link :to="{ name: 'archives' }">档案库</router-link>
        <router-link :to="{ name: 'ai' }">AI识别</router-link>
        <router-link :to="{ name: 'map' }">美食地图</router-link>
      </div>
      <div class="footer-copy">© 2026 AI地方特色美食文化传承网站</div>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  margin-top: 64px;
  padding: 32px 0 40px;
  background: rgba(244, 244, 240, 0.85);
  border-top: 1px solid rgba(225, 191, 185, 0.2);
}

.footer-shell {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr auto;
  gap: 24px;
  align-items: center;
}

.footer-brand {
  color: var(--color-primary);
  font-size: 24px;
  font-weight: 700;
}

.footer-text,
.footer-copy,
.footer-links a {
  color: var(--color-secondary-soft);
}

.footer-links {
  display: flex;
  gap: 18px;
  flex-wrap: wrap;
}

@media (max-width: 900px) {
  .footer-shell {
    grid-template-columns: 1fr;
  }
}
</style>
