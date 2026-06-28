<template>
  <div
    class="relative overflow-hidden rounded-2xl p-6 border transition-all duration-300 group hover:-translate-y-1 hover:shadow-2xl"
    :style="cardStyle"
  >
    <!-- 顶部彩色光带 -->
    <div
      class="absolute top-0 left-0 right-0 h-[3px] opacity-80"
      :style="{ background: `linear-gradient(90deg, ${color}, transparent)` }"
    />

    <!-- 背景光晕装饰 -->
    <div
      class="absolute -top-8 -right-8 w-32 h-32 rounded-full blur-3xl opacity-20 group-hover:opacity-40 transition-opacity duration-500"
      :style="{ background: color }"
    />

    <div class="relative flex items-start justify-between">
      <div
        class="w-12 h-12 rounded-xl flex items-center justify-center transition-transform duration-300 group-hover:scale-110"
        :style="{ backgroundColor: `${color}20`, boxShadow: `0 4px 14px ${color}30` }"
      >
        <div :style="{ color }">
          <slot name="icon" />
        </div>
      </div>
      <div
        v-if="change !== undefined"
        class="flex items-center gap-1 text-xs font-medium px-2 py-1 rounded-full backdrop-blur-sm"
        :class="isPositive ? 'bg-success/15 text-success' : 'bg-accent/15 text-accent'"
      >
        <el-icon :size="12">
          <Top v-if="isPositive" />
          <Bottom v-else />
        </el-icon>
        {{ Math.abs(change) }}%
      </div>
    </div>

    <div class="relative mt-4">
      <p class="text-3xl font-bold text-slate-50 tracking-tight">{{ value }}</p>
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

const cardStyle = computed(() => ({
  background: 'linear-gradient(135deg, rgba(27, 37, 64, 0.6) 0%, rgba(19, 28, 49, 0.6) 100%)',
  backdropFilter: 'blur(12px)',
  borderColor: 'rgba(148, 163, 184, 0.14)',
  boxShadow: '0 4px 12px rgba(0, 0, 0, 0.3)',
}))
</script>
