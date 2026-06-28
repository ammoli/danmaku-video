<template>
  <div class="fans-analysis">
    <div class="page-header">
      <h2 class="page-title">粉丝分析</h2>
    </div>

    <div class="summary-cards">
      <div class="summary-card">
        <div class="card-icon"><Icon name="users" :size="28" /></div>
        <div class="card-content">
          <div class="card-label">粉丝总数</div>
          <div class="card-value">{{ formatCount(fansStats.totalFans) }}</div>
          <div class="card-trend" :class="fansStats.fansTrend >= 0 ? 'up' : 'down'">
            较上周 {{ fansStats.fansTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(fansStats.fansTrend).toFixed(1) }}%
          </div>
        </div>
      </div>
      <div class="summary-card">
        <div class="card-icon"><Icon name="user-plus" :size="28" /></div>
        <div class="card-content">
          <div class="card-label">新增粉丝</div>
          <div class="card-value">{{ formatCount(fansStats.newFans) }}</div>
        </div>
      </div>
      <div class="summary-card">
        <div class="card-icon"><Icon name="user-minus" :size="28" /></div>
        <div class="card-content">
          <div class="card-label">流失粉丝</div>
          <div class="card-value">{{ formatCount(fansStats.lostFans) }}</div>
        </div>
      </div>
      <div class="summary-card">
        <div class="card-icon"><Icon name="trending-up" :size="28" /></div>
        <div class="card-content">
          <div class="card-label">净增长</div>
          <div class="card-value">{{ formatCount(fansStats.netGrowth) }}</div>
        </div>
      </div>
    </div>

    <div class="charts-section">
      <div class="chart-card full-width">
        <h3 class="chart-title">粉丝增长趋势（近30天）</h3>
        <div class="chart-container" ref="fansTrendChartRef"></div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card">
        <h3 class="chart-title">粉丝年龄分布</h3>
        <div class="chart-container" ref="ageChartRef"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">粉丝性别比例</h3>
        <div class="chart-container" ref="genderChartRef"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">粉丝活跃时段</h3>
        <div class="chart-container" ref="activeTimeChartRef"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">粉丝兴趣标签</h3>
        <div class="chart-container" ref="interestChartRef"></div>
      </div>
    </div>

    <div class="recent-fans-section">
      <h3 class="section-title">最近关注</h3>
      <div class="fans-grid">
        <div class="fan-card" v-for="fan in recentFans" :key="fan.id">
          <div class="fan-avatar">
            <img v-if="fan.avatar" :src="fan.avatar" />
            <div v-else class="default-avatar">{{ fan.name?.charAt(0) || 'U' }}</div>
          </div>
          <div class="fan-name">{{ fan.name }}</div>
          <div class="fan-follow-time">{{ fan.followTime }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { creatorApi } from '@/services/creatorApi'
import Icon from '@/components/Icon.vue'
import * as echarts from 'echarts'
import { useThemeStore } from '@/stores/theme'

const fansStats = ref({
  totalFans: 0,
  newFans: 0,
  lostFans: 0,
  netGrowth: 0,
  fansTrend: 0
})

const fansTrendData = ref([])
const ageData = ref([])
const genderData = ref([])
const activeTimeData = ref([])
const interestData = ref([])
const recentFans = ref([])

const themeStore = useThemeStore()
const fansTrendChartRef = ref(null)
const ageChartRef = ref(null)
const genderChartRef = ref(null)
const activeTimeChartRef = ref(null)
const interestChartRef = ref(null)

let fansTrendChart = null
let ageChart = null
let genderChart = null
let activeTimeChart = null
let interestChart = null

const formatCount = (count) => {
  if (!count || count === 0) return '0'
  if (count >= 100000000) return (count / 100000000).toFixed(1) + '亿'
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toString()
}

const loadFansData = async () => {
  try {
    const res = await creatorApi.getFansAnalysis()
    if (res) {
      fansStats.value = res.stats || fansStats.value
      fansTrendData.value = (res.fansTrendChart && res.fansTrendChart.length > 0)
        ? res.fansTrendChart : getDefaultFansTrendData()
      ageData.value = (res.ageChart && res.ageChart.length > 0)
        ? res.ageChart : getDefaultAgeData()
      genderData.value = (res.genderChart && res.genderChart.length > 0)
        ? res.genderChart : getDefaultGenderData()
      activeTimeData.value = (res.activeTimeChart && res.activeTimeChart.length > 0)
        ? res.activeTimeChart : getDefaultActiveTimeData()
      interestData.value = (res.interestChart && res.interestChart.length > 0)
        ? res.interestChart : getDefaultInterestData()
      recentFans.value = (res.recentFans && res.recentFans.length > 0)
        ? res.recentFans : getDefaultRecentFans()
      initCharts()
    }
  } catch (e) {
    console.error('加载粉丝分析失败', e)
    loadMockData()
  }
}

const getDefaultFansTrendData = () => {
  const dates = []
  const now = new Date()
  for (let i = 29; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
  }
  return dates.map((date, index) => ({
    date,
    newFans: Math.floor(Math.random() * 100) + 30,
    lostFans: Math.floor(Math.random() * 30) + 5,
    totalFans: 55000 + index * 30 + Math.floor(Math.random() * 100)
  }))
}

const getDefaultAgeData = () => [
  { value: 8500, name: '13-17岁' },
  { value: 23000, name: '18-24岁' },
  { value: 18000, name: '25-30岁' },
  { value: 6200, name: '31-40岁' },
  { value: 1000, name: '40岁以上' }
]

const getDefaultGenderData = () => [
  { value: 32000, name: '男' },
  { value: 24700, name: '女' }
]

const getDefaultActiveTimeData = () => [
  { time: '6:00', value: 500 },
  { time: '8:00', value: 1200 },
  { time: '10:00', value: 1800 },
  { time: '12:00', value: 2800 },
  { time: '14:00', value: 2200 },
  { time: '16:00', value: 2500 },
  { time: '18:00', value: 3500 },
  { time: '20:00', value: 4800 },
  { time: '22:00', value: 5200 },
  { time: '0:00', value: 3800 },
  { time: '2:00', value: 1500 },
  { time: '4:00', value: 600 }
]

const getDefaultInterestData = () => [
  { value: 45000, name: '动漫' },
  { value: 32000, name: '游戏' },
  { value: 28000, name: '生活' },
  { value: 22000, name: '音乐' },
  { value: 18000, name: '科技' },
  { value: 15000, name: '美食' },
  { value: 12000, name: '运动' },
  { value: 8000, name: '旅游' }
]

const getDefaultRecentFans = () => [
  { id: 1, name: '小明同学', avatar: '', followTime: '5分钟前' },
  { id: 2, name: '小红花', avatar: '', followTime: '15分钟前' },
  { id: 3, name: '视频达人', avatar: '', followTime: '1小时前' },
  { id: 4, name: '动漫爱好者', avatar: '', followTime: '2小时前' },
  { id: 5, name: '游戏小王子', avatar: '', followTime: '3小时前' },
  { id: 6, name: '音乐发烧友', avatar: '', followTime: '5小时前' },
  { id: 7, name: '美食探索家', avatar: '', followTime: '8小时前' },
  { id: 8, name: '科技控', avatar: '', followTime: '1天前' }
]

const loadMockData = () => {
  fansStats.value = {
    totalFans: 56700,
    newFans: 1260,
    lostFans: 321,
    netGrowth: 939,
    fansTrend: 22.3
  }

  const dates = []
  const now = new Date()
  for (let i = 29; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
  }

  fansTrendData.value = dates.map((date, index) => ({
    date,
    newFans: Math.floor(Math.random() * 100) + 30,
    lostFans: Math.floor(Math.random() * 30) + 5,
    totalFans: 55000 + index * 30 + Math.floor(Math.random() * 100)
  }))

  ageData.value = [
    { value: 8500, name: '13-17岁' },
    { value: 23000, name: '18-24岁' },
    { value: 18000, name: '25-30岁' },
    { value: 6200, name: '31-40岁' },
    { value: 1000, name: '40岁以上' }
  ]

  genderData.value = [
    { value: 32000, name: '男' },
    { value: 24700, name: '女' }
  ]

  activeTimeData.value = [
    { time: '6:00', value: 500 },
    { time: '8:00', value: 1200 },
    { time: '10:00', value: 1800 },
    { time: '12:00', value: 2800 },
    { time: '14:00', value: 2200 },
    { time: '16:00', value: 2500 },
    { time: '18:00', value: 3500 },
    { time: '20:00', value: 4800 },
    { time: '22:00', value: 5200 },
    { time: '0:00', value: 3800 },
    { time: '2:00', value: 1500 },
    { time: '4:00', value: 600 }
  ]

  interestData.value = [
    { value: 45000, name: '动漫' },
    { value: 32000, name: '游戏' },
    { value: 28000, name: '生活' },
    { value: 22000, name: '音乐' },
    { value: 18000, name: '科技' },
    { value: 15000, name: '美食' },
    { value: 12000, name: '运动' },
    { value: 8000, name: '旅游' }
  ]

  recentFans.value = [
    { id: 1, name: '小明同学', avatar: '', followTime: '5分钟前' },
    { id: 2, name: '小红花', avatar: '', followTime: '15分钟前' },
    { id: 3, name: '视频达人', avatar: '', followTime: '1小时前' },
    { id: 4, name: '动漫爱好者', avatar: '', followTime: '2小时前' },
    { id: 5, name: '游戏小王子', avatar: '', followTime: '3小时前' },
    { id: 6, name: '音乐发烧友', avatar: '', followTime: '5小时前' },
    { id: 7, name: '美食探索家', avatar: '', followTime: '8小时前' },
    { id: 8, name: '科技控', avatar: '', followTime: '1天前' }
  ]

  initCharts()
}

const initCharts = () => {
  const colors = themeStore.echartsColors
  if (fansTrendChartRef.value) {
    if (fansTrendChart) fansTrendChart.dispose()
    fansTrendChart = echarts.init(fansTrendChartRef.value)
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['新增粉丝', '取关粉丝', '粉丝总数']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: fansTrendData.value.map(item => item.date)
      },
      yAxis: [
        {
          type: 'value',
          name: '粉丝数',
          axisLabel: {
            formatter: (value) => {
              if (value >= 10000) return (value / 10000).toFixed(1) + '万'
              return value
            }
          }
        },
        {
          type: 'value',
          name: '总数',
          position: 'right',
          axisLabel: {
            formatter: (value) => {
              if (value >= 10000) return (value / 10000).toFixed(1) + '万'
              return value
            }
          }
        }
      ],
      series: [
        {
          name: '新增粉丝',
          type: 'bar',
          data: fansTrendData.value.map(item => item.newFans),
          itemStyle: { color: colors.brand }
        },
        {
          name: '取关粉丝',
          type: 'bar',
          data: fansTrendData.value.map(item => item.lostFans),
          itemStyle: { color: colors.brandSecondary }
        },
        {
          name: '粉丝总数',
          type: 'line',
          yAxisIndex: 1,
          data: fansTrendData.value.map(item => item.totalFans),
          smooth: true,
          itemStyle: { color: colors.info },
          symbol: 'none'
        }
      ]
    }
    fansTrendChart.setOption(option)
  }

  if (ageChartRef.value) {
    if (ageChart) ageChart.dispose()
    ageChart = echarts.init(ageChartRef.value)
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}人 ({d}%)'
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: colors.borderColor,
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}\n{d}%'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: true
        },
        data: ageData.value
      }]
    }
    ageChart.setOption(option)
  }

  if (genderChartRef.value) {
    if (genderChart) genderChart.dispose()
    genderChart = echarts.init(genderChartRef.value)
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}人 ({d}%)'
      },
      series: [{
        type: 'pie',
        radius: '70%',
        center: ['50%', '50%'],
        data: genderData.value,
        itemStyle: {
          borderRadius: 8
        },
        label: {
          formatter: '{b}\n{c}人\n{d}%'
        },
        color: [colors.info, colors.brand]
      }]
    }
    genderChart.setOption(option)
  }

  if (activeTimeChartRef.value) {
    if (activeTimeChart) activeTimeChart.dispose()
    activeTimeChart = echarts.init(activeTimeChartRef.value)
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: activeTimeData.value.map(item => item.time),
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '活跃粉丝数'
      },
      series: [{
        type: 'line',
        data: activeTimeData.value.map(item => item.value),
        smooth: true,
        itemStyle: { color: colors.success },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: `rgba(${colors.successRgb}, 0.3)` },
            { offset: 1, color: `rgba(${colors.successRgb}, 0.05)` }
          ])
        }
      }]
    }
    activeTimeChart.setOption(option)
  }

  if (interestChartRef.value) {
    if (interestChart) interestChart.dispose()
    interestChart = echarts.init(interestChartRef.value)
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}人 ({d}%)'
      },
      series: [{
        type: 'pie',
        radius: ['30%', '70%'],
        center: ['50%', '50%'],
        roseType: 'area',
        itemStyle: {
          borderRadius: 4
        },
        label: {
          formatter: '{b}'
        },
        data: interestData.value
      }]
    }
    interestChart.setOption(option)
  }
}

const handleResize = () => {
  fansTrendChart?.resize()
  ageChart?.resize()
  genderChart?.resize()
  activeTimeChart?.resize()
  interestChart?.resize()
}

watch(() => themeStore.isDark, () => {
  initCharts()
})

onMounted(() => {
  loadFansData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  fansTrendChart?.dispose()
  ageChart?.dispose()
  genderChart?.dispose()
  activeTimeChart?.dispose()
  interestChart?.dispose()
})
</script>

<style scoped>
.fans-analysis {
  width: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.summary-card {
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s, box-shadow 0.2s;
}

.summary-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.card-icon {
  font-size: 36px;
  background: var(--dy-color-danger-bg);
  color: var(--dy-color-danger);
  border-radius: 12px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-content {
  flex: 1;
}

.card-label {
  font-size: 13px;
  color: var(--dy-text-secondary);
  margin-bottom: 8px;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: var(--dy-text-primary);
  margin-bottom: 4px;
}

.card-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-trend.up {
  color: var(--dy-color-success);
}

.card-trend.down {
  color: var(--dy-color-danger);
}

.charts-section {
  margin-bottom: 24px;
}

.chart-card {
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.chart-card.full-width {
  width: 100%;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0 0 16px;
}

.chart-container {
  width: 100%;
  height: 300px;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.recent-fans-section {
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0 0 16px;
}

.fans-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
}

.fan-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  border-radius: 8px;
  background: var(--dy-bg-secondary);
  transition: background 0.2s;
}

.fan-card:hover {
  background: var(--dy-bg-hover);
}

.fan-avatar {
  width: 48px;
  height: 48px;
  margin-bottom: 8px;
}

.fan-avatar img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

.default-avatar {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #fe2c55 0%, #ff6b8a 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  color: white;
}

.fan-name {
  font-size: 14px;
  color: var(--dy-text-primary);
  margin-bottom: 4px;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
}

.fan-follow-time {
  font-size: 12px;
  color: var(--dy-text-muted);
}

@media (max-width: 1200px) {
  .charts-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .summary-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-grid {
    grid-template-columns: 1fr;
  }
}
</style>
