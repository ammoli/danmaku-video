<template>
  <div class="bg-surface rounded-xl p-6 border border-surface-light hover:border-primary/30 transition-all duration-300 group">
    <div class="flex items-start justify-between">
      <div
        class="w-12 h-12 rounded-xl flex items-center justify-center"
        :style="{ backgroundColor: `${color}20` }"
      >
        <div :style="{ color }">
          <slot name="icon" />
        </div>
      </div>
      <div
        v-if="change !== undefined"
        class="flex items-center gap-1 text-xs font-medium px-2 py-1 rounded-full"
        :class="isPositive ? 'bg-success/10 text-success' : 'bg-accent/10 text-accent'"
      >
        <el-icon :size="12">
          <Top v-if="isPositive" />
          <Bottom v-else />
        </el-icon>
        {{ Math.abs(change) }}%
      </div>
    </div>

    <div class="mt-4">
      <p class="text-3xl font-bold text-slate-100">{{ value }}</p>
      <p class="text-sm text-slate-400 mt-1">{{ label }}</p>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Top, Bottom } from '@element-plus/icons-vue'

const props = defineProps({
  label: {
    type: String,
    default: '',
  },
  value: {
    type: [Number, String],
    default: 0,
  },
  change: {
    type: Number,
    default: undefined,
  },
  color: {
    type: String,
    default: '#8B5CF6',
  },
})

const isPositive = computed(() => props.change && props.change > 0)
</script>
