<template>
  <div class="bg-surface rounded-xl p-6 border border-surface-light">
    <h3 class="text-base font-medium text-slate-200 mb-4">
      <slot name="title">{{ title }}</slot>
    </h3>
    <slot />
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '',
  },
})
</script>
