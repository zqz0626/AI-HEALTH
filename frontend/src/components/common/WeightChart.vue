<template>
  <div class="chart-container">
    <div v-if="props.records.length === 0" class="chart-empty-state">
      <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
        <circle cx="12" cy="5" r="3"></circle>
        <path d="M19 12c-1.5 0-3-1-3-2.5s1.5-2.5 3-2.5 3 1 3 2.5-1.5 2.5-3 2.5z"></path>
        <path d="M5 12c1.5 0 3-1 3-2.5S6.5 7 5 7 2 8 2 9.5 3.5 12 5 12z"></path>
        <path d="M12 22c4.4 0 8-3.6 8-8s-3.6-8-8-8-8 3.6-8 8 3.6 8 8 8z"></path>
      </svg>
      <p>暂无体重记录</p>
      <p class="chart-empty-hint">添加体重记录后将显示趋势图表</p>
    </div>
    <canvas v-else ref="weightChart"></canvas>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Chart, registerables } from 'chart.js'

// 注册Chart.js组件
Chart.register(...registerables)

// 定义属性
const props = defineProps({
  records: {
    type: Array,
    required: true
  }
})

// 图表相关
const weightChart = ref(null)
let chartInstance = null

// 响应式调整函数
const resizeHandler = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

// 生命周期钩子
onMounted(() => {
  updateChart()
  // 添加resize事件监听器
  window.addEventListener('resize', resizeHandler)
})

onUnmounted(() => {
  if (chartInstance) {
    chartInstance.destroy()
  }
  // 移除resize事件监听器
  window.removeEventListener('resize', resizeHandler)
})

// 监听记录变化，更新图表
watch(() => props.records, () => {
  updateChart()
}, { deep: true })

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

// 更新图表
const updateChart = () => {
  if (!weightChart.value || props.records.length === 0) return
  
  // 确保容器大小正确
  const container = weightChart.value.parentElement
  if (container) {
    weightChart.value.style.width = '100%'
    weightChart.value.style.height = '100%'
  }
  
  // 准备数据，按日期排序
  const sortedRecords = [...props.records].sort((a, b) => new Date(a.recordDate) - new Date(b.recordDate))
  const labels = sortedRecords.map(record => {
    const date = new Date(record.recordDate)
    return `${date.getMonth() + 1}/${date.getDate()}`
  })
  const data = sortedRecords.map(record => record.weight)
  
  // 计算Y轴范围
  let minValue = 0
  let maxValue = 100
  if (data.length > 0) {
    const min = Math.min(...data)
    const max = Math.max(...data)
    // 确保即使所有值相同，也有合理的范围
    if (min === max) {
      minValue = Math.max(0, min - 5)
      maxValue = max + 5
    } else {
      // 计算合适的范围，确保数据点在图表中显示合理
      const range = max - min
      const padding = Math.max(2, range * 0.1) // 至少2kg的 padding
      minValue = Math.max(0, min - padding)
      maxValue = max + padding
    }
  }
  
  // 销毁旧的图表实例
  if (chartInstance) {
    chartInstance.destroy()
  }
  
  // 获取主题色
  const getThemeColor = () => {
    const root = document.documentElement;
    return getComputedStyle(root).getPropertyValue('--theme-color').trim() || '#4CAF50';
  };
  
  const themeColor = getThemeColor();
  
  // 创建新的Chart.js实例
  chartInstance = new Chart(weightChart.value, {
    type: 'line',
    data: {
      labels: labels,
      datasets: [{
        label: '体重 (kg)',
        data: data,
        borderColor: themeColor,
        backgroundColor: `${themeColor}20`,
        borderWidth: 2,
        pointBackgroundColor: themeColor,
        pointBorderColor: '#fff',
        pointBorderWidth: 2,
        pointRadius: 6,
        pointHoverRadius: 8,
        pointHoverBackgroundColor: '#fff',
        pointHoverBorderColor: themeColor,
        pointHoverBorderWidth: 3,
        tension: 0.4,
        fill: true,
        // 添加渐变填充
        fill: {
          target: 'origin',
          above: `${themeColor}30`,
          below: `${themeColor}10`
        }
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      interaction: {
        intersect: false,
        mode: 'index'
      },
      plugins: {
        title: {
          display: false
        },
        legend: {
          display: false
        },
        tooltip: {
          backgroundColor: 'rgba(0, 0, 0, 0.8)',
          titleColor: '#fff',
          bodyColor: '#fff',
          borderColor: themeColor,
          borderWidth: 2,
          padding: 12,
          cornerRadius: 4,
          displayColors: false,
          callbacks: {
            title: function(context) {
              return `日期: ${context[0].label}`
            },
            label: function(context) {
              return `体重: ${context.parsed.y.toFixed(1)} kg`
            }
          }
        }
      },
      scales: {
        x: {
          title: {
            display: true,
            text: '日期',
            color: themeColor,
            font: {
              size: 12,
              weight: 'bold'
            }
          },
          ticks: {
            color: themeColor,
            font: {
              size: 10
            },
            maxRotation: 45,
            minRotation: 0,
            // 智能显示标签，避免拥挤
            autoSkip: true,
            maxTicksLimit: 10
          },
          grid: {
            color: `${themeColor}20`
          },
          border: {
            color: themeColor
          }
        },
        y: {
          title: {
            display: true,
            text: '体重 (kg)',
            color: themeColor,
            font: {
              size: 12,
              weight: 'bold'
            }
          },
          ticks: {
            color: themeColor,
            font: {
              size: 10
            },
            // 确保刻度值是整数
            stepSize: 1
          },
          grid: {
            color: `${themeColor}20`
          },
          border: {
            color: themeColor
          },
          min: minValue,
          max: maxValue
        }
      },
      animation: {
        duration: 1000,
        easing: 'easeOutQuart'
      },
      // 添加悬停效果
      hover: {
        mode: 'index',
        intersect: false
      }
    }
  })
}
</script>

<style scoped>
/* 图表容器样式 */
.chart-container {
  height: 100%;
  min-height: 400px;
  width: 100%;
  padding: 10px;
  background-color: transparent;
  border-radius: 8px;
  position: relative;
}

/* 空状态样式 */
.chart-empty-state {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: var(--text-secondary);
  opacity: 0.7;
}

.chart-empty-state svg {
  margin-bottom: 16px;
  color: var(--theme-color);
  opacity: 0.5;
}

.chart-empty-state p {
  margin: 8px 0;
  font-size: 16px;
  font-weight: 500;
}

.chart-empty-hint {
  font-size: 14px !important;
  color: var(--text-tertiary);
}

/* 夜间主题 */
[data-theme="night"] .chart-container {
  background-color: transparent;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chart-container {
    min-height: 300px;
    padding: 5px;
  }
  
  .chart-empty-state svg {
    width: 48px;
    height: 48px;
  }
  
  .chart-empty-state p {
    font-size: 14px;
  }
  
  .chart-empty-hint {
    font-size: 12px !important;
  }
}
</style>