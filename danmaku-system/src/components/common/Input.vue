<template>
  <div class="space-y-1.5">
    <label v-if="label" class="block text-sm font-medium text-slate-300">
      {{ label }}
    </label>
    <input
      ref="inputRef"
      class="w-full px-4 py-2 bg-background border border-surface-light rounded-lg text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/30 transition-all"
      :class="error ? 'border-accent' : ''"
      :value="modelValue"
      @input="$emit('update:modelValue', $event.target.value)"
      v-bind="forwardedAttrs"
    />
    <p v-if="error" class="text-xs text-accent">{{ error }}</p>
  </div>
</template>

<script setup>
import { ref, useAttrs } from 'vue'

const props = defineProps({
  label: {
    type: String,
    default: '',
  },
  error: {
    type: String,
    default: '',
  },
  modelValue: {
    type: String,
    default: '',
  },
})

defineEmits(['update:modelValue'])

const inputRef = ref(null)
const attrs = useAttrs()
const forwardedAttrs = (() => {
  const { modelValue, 'onUpdate:modelValue': onUpdate, ...rest } = attrs
  return rest
})()

defineExpose({
  focus: () => inputRef.value?.focus(),
})
</script>
