<template>
  <span
    class="inline-flex items-center gap-1.5 px-2.5 py-0.5 text-xs font-medium rounded-full border backdrop-blur-sm"
    :class="variantStyles[variant]"
  >
    <span
      class="w-1.5 h-1.5 rounded-full"
      :class="dotColor[variant]"
      style="animation: breathe 2s ease-in-out infinite;"
    />
    <slot />
  </span>
</template>

<script setup>
const variantStyles = {
  success: 'bg-success/10 text-success border-success/20',
  warning: 'bg-warning/10 text-warning border-warning/20',
  danger: 'bg-accent/10 text-accent border-accent/20',
  info: 'bg-secondary/10 text-secondary border-secondary/20',
  default: 'bg-surface-light text-slate-300 border-slate-600/30',
}

const dotColor = {
  success: 'bg-success',
  warning: 'bg-warning',
  danger: 'bg-accent',
  info: 'bg-secondary',
  default: 'bg-slate-400',
}

defineProps({
  variant: {
    type: String,
    default: 'default',
    validator: (v) => ['success', 'warning', 'danger', 'info', 'default'].includes(v),
  },
})
</script>
