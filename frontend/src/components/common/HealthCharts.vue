<template>
  <div ref="chartRef" class="health-chart" :style="{ height: height }"></div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  chartData: {
    type: Array,
    default: () => []
  },
  chartType: {
    type: String,
    default: 'weight'
  },
  height: {
    type: String,
    default: '300px'
  }
})

const emit = defineEmits(['chartReady'])
const chartRef = ref(null)
let chartInstance = null

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}/${day}`
}

const getWeightOption = () => {
  const dates = props.chartData.map(item => formatDate(item.date || item.recordDate || ''))
  const weights = props.chartData.map(item => item.weight || 0)
  const validWeights = weights.filter(w => w > 0)
  const minW = validWeights.length > 0 ? Math.min(...validWeights) : 0
  const maxW = validWeights.length > 0 ? Math.max(...validWeights) : 0
  const range = maxW - minW || 2
  // 根据数据范围自动选择标度间隔
  const interval = range <= 1 ? 0.5 : range <= 3 ? 1 : range <= 6 ? 1 : 2
  const min = Math.floor(minW / interval) * interval - interval
  const max = Math.ceil(maxW / interval) * interval + interval
  return {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const p = params[0]
        return `日期：${p.axisValue}<br/>体重：${p.value} kg`
      }
    },
    grid: { top: 20, right: 20, bottom: 30, left: 50 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 0 }
    },
    yAxis: {
      type: 'value',
      name: '体重 (kg)',
      min,
      max,
      interval,
      axisLabel: { formatter: '{value} kg' }
    },
    series: [{
      type: 'line',
      data: weights,
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(99, 102, 241, 0.3)' },
          { offset: 1, color: 'rgba(99, 102, 241, 0.05)' }
        ])
      },
      lineStyle: { color: '#6366f1', width: 2 },
      itemStyle: { color: '#6366f1' },
      symbol: 'circle',
      symbolSize: 6
    }]
  }
}

const getSleepOption = () => {
  const dates = props.chartData.map(item => formatDate(item.date || ''))
  const durations = props.chartData.map(item => item.duration || item.sleepDuration || 0)
  const qualities = props.chartData.map(item => item.quality || item.sleepQuality || 0)
  return {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        let result = `日期：${params[0].axisValue}<br/>`
        params.forEach(p => {
          if (p.seriesName === '睡眠时长') {
            result += `睡眠时长：${p.value} 小时<br/>`
          } else if (p.seriesName === '睡眠质量') {
            result += `睡眠质量：${p.value} 分<br/>`
          }
        })
        return result
      }
    },
    legend: {
      data: ['睡眠时长', '睡眠质量'],
      bottom: 0
    },
    grid: { top: 20, right: 60, bottom: 40, left: 50 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 0 }
    },
    yAxis: [
      {
        type: 'value',
        name: '时长(h)',
        axisLabel: { formatter: '{value}h' }
      },
      {
        type: 'value',
        name: '质量分',
        min: 0,
        max: 5,
        axisLabel: { formatter: '{value}分' }
      }
    ],
    series: [
      {
        name: '睡眠时长',
        type: 'bar',
        data: durations,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#818cf8' },
            { offset: 1, color: '#6366f1' }
          ])
        },
        barWidth: '40%'
      },
      {
        name: '睡眠质量',
        type: 'line',
        yAxisIndex: 1,
        data: qualities,
        smooth: true,
        lineStyle: { color: '#f59e0b', width: 2 },
        itemStyle: { color: '#f59e0b' },
        symbol: 'circle',
        symbolSize: 6
      }
    ]
  }
}

const getNutritionOption = () => {
  const dates = props.chartData.map(item => formatDate(item.date || ''))
  const carbs = props.chartData.map(item => item.carbs || item.carbohydrates || 0)
  const protein = props.chartData.map(item => item.protein || 0)
  const fat = props.chartData.map(item => item.fat || 0)
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        let result = `日期：${params[0].axisValue}<br/>`
        params.forEach(p => {
          result += `${p.marker}${p.seriesName}：${p.value} g<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['碳水化合物', '蛋白质', '脂肪'],
      bottom: 0
    },
    grid: { top: 20, right: 20, bottom: 50, left: 50 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 0 }
    },
    yAxis: {
      type: 'value',
      name: '克 (g)',
      axisLabel: { formatter: '{value}g' }
    },
    series: [
      {
        name: '碳水化合物',
        type: 'bar',
        stack: 'total',
        data: carbs,
        itemStyle: { color: '#60a5fa' }
      },
      {
        name: '蛋白质',
        type: 'bar',
        stack: 'total',
        data: protein,
        itemStyle: { color: '#f472b6' }
      },
      {
        name: '脂肪',
        type: 'bar',
        stack: 'total',
        data: fat,
        itemStyle: { color: '#fbbf24' }
      }
    ]
  }
}

const getCalorieOption = () => {
  const dates = props.chartData.map(item => formatDate(item.date || ''))
  const intakeCalories = props.chartData.map(item => item.caloriesIn || item.intakeCalories || 0)
  const burnCalories = props.chartData.map(item => item.caloriesOut || item.burnCalories || 0)
  return {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        let result = `日期：${params[0].axisValue}<br/>`
        let intake = 0
        let burn = 0
        params.forEach(p => {
          if (p.seriesName === '摄入卡路里') {
            intake = p.value
          } else if (p.seriesName === '消耗卡路里') {
            burn = p.value
          }
        })
        const diff = intake - burn
        result += `摄入：${intake} kcal<br/>`
        result += `消耗：${burn} kcal<br/>`
        result += `<b>差值：${diff > 0 ? '+' : ''}${diff} kcal</b>`
        return result
      }
    },
    legend: {
      data: ['摄入卡路里', '消耗卡路里'],
      bottom: 0
    },
    grid: { top: 20, right: 20, bottom: 40, left: 60 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 0 }
    },
    yAxis: {
      type: 'value',
      name: '卡路里 (kcal)',
      axisLabel: { formatter: '{value}' }
    },
    series: [
      {
        name: '摄入卡路里',
        type: 'line',
        data: intakeCalories,
        smooth: true,
        lineStyle: { color: '#ef4444', width: 2 },
        itemStyle: { color: '#ef4444' },
        symbol: 'circle',
        symbolSize: 6,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(239, 68, 68, 0.3)' },
            { offset: 1, color: 'rgba(239, 68, 68, 0.05)' }
          ])
        }
      },
      {
        name: '消耗卡路里',
        type: 'line',
        data: burnCalories,
        smooth: true,
        lineStyle: { color: '#10b981', width: 2 },
        itemStyle: { color: '#10b981' },
        symbol: 'circle',
        symbolSize: 6,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(16, 185, 129, 0.3)' },
            { offset: 1, color: 'rgba(16, 185, 129, 0.05)' }
          ])
        }
      }
    ]
  }
}

const getOption = () => {
  switch (props.chartType) {
    case 'weight':
      return getWeightOption()
    case 'sleep':
      return getSleepOption()
    case 'nutrition':
      return getNutritionOption()
    case 'calorie':
      return getCalorieOption()
    default:
      return getWeightOption()
  }
}

const initChart = () => {
  if (!chartRef.value) return
  if (chartInstance) {
    chartInstance.dispose()
  }
  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption(getOption())
  emit('chartReady', chartInstance)

  window.addEventListener('resize', handleResize)
}

const updateChart = () => {
  if (chartInstance) {
    chartInstance.setOption(getOption(), true)
  }
}

const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

watch(() => props.chartData, () => {
  updateChart()
}, { deep: true })

watch(() => props.chartType, () => {
  updateChart()
})

onMounted(() => {
  initChart()
})

onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.health-chart {
  width: 100%;
  min-height: 300px;
}
</style>
