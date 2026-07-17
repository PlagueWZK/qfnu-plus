<script setup>
defineProps({
  icon: { type: String, default: '📦' },
  title: { type: String, default: '' },
  desc: { type: String, default: '即将开放' },
})
</script>

<template>
  <div class="placeholder">
    <div class="ph-icon">{{ icon }}</div>
    <h2 v-if="title" class="ph-title">{{ title }}</h2>
    <p class="ph-desc">{{ desc }}</p>
  </div>
</template>

<style scoped>
.placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 64px 24px;
  text-align: center;
}

.ph-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.ph-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--ink);
  margin-bottom: 8px;
}

.ph-desc {
  font-size: 14px;
  color: var(--ink-muted);
  line-height: 1.6;
}
</style>
