<template>
  <button
    class="inline-flex items-center justify-center gap-2 rounded-lg font-medium transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
    :class="[variantStyles[variant], sizeStyles[size], customClass]"
    :disabled="disabled || loading"
    v-bind="$attrs"
  >
    <el-icon v-if="loading" class="animate-spin" :size="16"><Loading /></el-icon>
    <slot />
  </button>
</template>

<script setup>
import { Loading } from '@element-plus/icons-vue'

const variantStyles = {
  primary: 'bg-primary hover:bg-primary/90 text-white',
  secondary: 'bg-surface-light hover:bg-surface-light/80 text-slate-200',
  danger: 'bg-accent hover:bg-accent/90 text-white',
  ghost: 'bg-transparent hover:bg-surface-light text-slate-300',
}

const sizeStyles = {
  sm: 'px-3 py-1.5 text-xs',
  md: 'px-4 py-2 text-sm',
  lg: 'px-6 py-3 text-base',
}

defineProps({
  variant: {
    type: String,
    default: 'primary',
  },
  size: {
    type: String,
    default: 'md',
  },
  loading: {
    type: Boolean,
    default: false,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  customClass: {
    type: String,
    default: '',
  },
})
</script>
