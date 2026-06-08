<template>
  <v-chart :option="chartOption" autoresize style="height: 280px; width: 100%" />
</template>

<script setup>
import { computed } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart } from 'echarts/charts'
import {
  TooltipComponent,
  LegendComponent,
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

use([PieChart, TooltipComponent, LegendComponent, CanvasRenderer])

const COLORS = ['#8B5CF6', '#06B6D4', '#F43F5E', '#10B981', '#F59E0B']

const props = defineProps({
  data: {
    type: Array,
    default: () => [],
  },
})

const chartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: '#1E293B',
    borderColor: '#334155',
    textStyle: { color: '#F8FAFC' },
  },
  series: [
    {
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '50%'],
      data: props.data.map((d, i) => ({
        name: d.name,
        value: d.value,
        itemStyle: { color: COLORS[i % COLORS.length] },
      })),
      label: {
        color: '#CBD5E1',
        fontSize: 12,
        formatter: '{b} {d}%',
      },
      labelLine: { show: false },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0,0,0,0.5)',
        },
      },
    },
  ],
}))
</script>
