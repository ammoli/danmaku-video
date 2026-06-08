<template>
  <span
    class="inline-flex items-center px-2 py-0.5 text-xs font-medium rounded-full border"
    :class="variantStyles[variant]"
  >
    <slot />
  </span>
</template>

<script setup>
const variantStyles = {
  success: 'bg-success/10 text-success border-success/20',
  warning: 'bg-warning/10 text-warning border-warning/20',
  danger: 'bg-accent/10 text-accent border-accent/20',
  info: 'bg-secondary/10 text-secondary border-secondary/20',
  default: 'bg-surface-light text-slate-300 border-surface-light',
}

defineProps({
  variant: {
    type: String,
    default: 'default',
    validator: (v) => ['success', 'warning', 'danger', 'info', 'default'].includes(v),
  },
})
</script>
