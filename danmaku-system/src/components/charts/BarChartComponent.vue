<template>
  <v-chart :option="chartOption" autoresize style="height: 280px; width: 100%" />
</template>

<script setup>
import { computed } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { BarChart } from 'echarts/charts'
import {
  GridComponent,
  TooltipComponent,
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

use([BarChart, GridComponent, TooltipComponent, CanvasRenderer])

const props = defineProps({
  data: {
    type: Array,
    default: () => [],
  },
})

const chartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    backgroundColor: '#1E293B',
    borderColor: '#334155',
    textStyle: { color: '#F8FAFC' },
  },
  grid: {
    left: 0,
    right: 10,
    top: 10,
    bottom: 0,
    containLabel: true,
  },
  xAxis: {
    type: 'category',
    data: props.data.map((d) => d.name),
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#94A3B8', fontSize: 12 },
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#94A3B8', fontSize: 12 },
    splitLine: { lineStyle: { type: 'dashed', color: '#334155' } },
  },
  series: [
    {
      type: 'bar',
      data: props.data.map((d) => d.value),
      itemStyle: {
        color: '#06B6D4',
        borderRadius: [4, 4, 0, 0],
      },
      barMaxWidth: 40,
    },
  ],
}))
</script>
