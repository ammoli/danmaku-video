<template>
  <Teleport to="body">
    <div v-if="modelValue" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="handleClose" />
      <div
        class="relative w-full mx-4 bg-surface rounded-xl border border-surface-light shadow-2xl"
        :class="sizeStyles[size]"
      >
        <div class="flex items-center justify-between px-6 py-4 border-b border-surface-light">
          <h2 class="text-lg font-semibold text-slate-100">{{ title }}</h2>
          <button
            class="p-1 rounded-lg hover:bg-surface-light transition-colors text-slate-400 hover:text-slate-200"
            @click="handleClose"
          >
            <el-icon :size="20"><Close /></el-icon>
          </button>
        </div>
        <div class="p-6">
          <slot />
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup>
import { watch } from 'vue'
import { Close } from '@element-plus/icons-vue'

const sizeStyles = {
  sm: 'max-w-md',
  md: 'max-w-lg',
  lg: 'max-w-2xl',
}

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: '',
  },
  size: {
    type: String,
    default: 'md',
  },
})

const emit = defineEmits(['update:modelValue'])

const handleClose = () => {
  emit('update:modelValue', false)
}

watch(() => props.modelValue, (val) => {
  if (val) {
    document.body.style.overflow = 'hidden'
  } else {
    document.body.style.overflow = 'unset'
  }
})

const handleEscape = (e) => {
  if (e.key === 'Escape') handleClose()
}

watch(() => props.modelValue, (val) => {
  if (val) {
    document.addEventListener('keydown', handleEscape)
  } else {
    document.removeEventListener('keydown', handleEscape)
  }
})
</script>
