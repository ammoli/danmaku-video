<template>
  <button class="theme-toggle" @click="themeStore.toggleTheme()" :title="themeStore.isDark ? '切换亮色模式' : '切换暗色模式'">
    <span v-if="themeStore.isDark" class="toggle-icon">☀️</span>
    <span v-else class="toggle-icon">🌙</span>
  </button>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()
</script>

<style scoped>
.theme-toggle {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: var(--dy-bg-card);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  border: 1px solid var(--dy-border);
}

.theme-toggle:hover {
  background: var(--dy-bg-hover);
  transform: rotate(15deg);
}

.toggle-icon {
  font-size: 18px;
}
</style>
