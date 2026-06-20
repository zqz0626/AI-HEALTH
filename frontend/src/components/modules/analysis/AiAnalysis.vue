<template>
  <div class="analysis__ai">
    <div class="analysis__ai-header">
      <div class="analysis__ai-actions">
        <button
          class="btn--secondary"
          @click="isGeneratingAiAnalysis ? cancelAiAnalysis() : generateAiAnalysis()"
        >
          <span v-if="!isGeneratingAiAnalysis">生成 AI 分析</span>
          <span v-else>取消生成</span>
        </button>
        <button 
          v-if="aiAnalysisData.analysisContent"
          class="btn--secondary"
          @click="saveAnalysis"
          :disabled="isSavingAnalysis"
        >
          <span v-if="!isSavingAnalysis">保存报告</span>
          <span v-else>保存中...</span>
        </button>
      </div>
    </div>
    <div class="analysis__ai">
      <div class="analysis__ai-header-row" v-if="aiAnalysisData.healthLevel">
        <div class="analysis__ai-health-score">
          <span class="analysis__ai-health-score-label">健康评价：</span>
          <span class="analysis__ai-health-score-value">{{ getRatingLabel(aiAnalysisData.healthLevel) }}</span>
        </div>
        <div class="analysis__ai-analysis-date">
          <span class="analysis__ai-analysis-date-label">分析日期：</span>
          <span class="analysis__ai-analysis-date-value">{{ aiAnalysisData.analysisDate }}</span>
        </div>
      </div>
      <div v-if="aiAnalysisData.analysisContent" class="analysis__ai-content">
        <div class="analysis__ai-content-formatted" v-html="formatAnalysisContent(aiAnalysisData.analysisContent)"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { marked } from 'marked'
import { useHealthStore } from '../../../stores/healthStore'
import '../../../styles/components/analysis.css'

const props = defineProps({
  selectedRange: {
    type: String,
    required: true
  },
  customDate: {
    type: String,
    default: ''
  },
  customDateRange: {
    type: Object,
    default: () => ({ start: '', end: '' })
  }
})

const emit = defineEmits(['analysis-generated', 'analysis-saved', 'show-message'])

const healthStore = useHealthStore()

onMounted(() => {
})

const aiAnalysisData = computed(() => {
  return {
    analysisContent: healthStore.aiAnalysis.analysisContent,
    healthLevel: healthStore.aiAnalysis.healthLevel,
    analysisDate: healthStore.aiAnalysis.analysisDate
  }
})
const isGeneratingAiAnalysis = computed(() => healthStore.aiAnalysis.isGenerating)
const isSavingAnalysis = computed(() => healthStore.aiAnalysis.isSaving)

const formatAnalysisContent = (content) => {
  if (!content) return ''
  
  // 直接对整个内容进行markdown解析，不添加额外的标题
  let formattedContent = ''
  
  // 解析整个内容
  formattedContent = marked.parse(content)
  return formattedContent
}

// 获取评价等级标签
const getRatingLabel = (level) => {
  return level || '未评价'
}

const generateAiAnalysis = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      emit('show-message', '请先登录', 'error')
      return
    }
    
    let startDate, endDate
    const now = new Date()
    
    const formatDate = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day}T${hours}:${minutes}`
    }
    
    if (props.selectedRange === 'day') {
      const startDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 0, 0, 0)
      const endDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'yesterday') {
      const yesterday = new Date(now)
      yesterday.setDate(yesterday.getDate() - 1)
      const startDateObj = new Date(yesterday.getFullYear(), yesterday.getMonth(), yesterday.getDate(), 0, 0, 0)
      const endDateObj = new Date(yesterday.getFullYear(), yesterday.getMonth(), yesterday.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'week') {
      const weekStart = new Date(now)
      const dayOfWeek = weekStart.getDay()
      const diffToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1
      weekStart.setDate(weekStart.getDate() - diffToMonday)
      const startDateObj = new Date(weekStart.getFullYear(), weekStart.getMonth(), weekStart.getDate(), 0, 0, 0)
      const weekEnd = new Date(weekStart)
      weekEnd.setDate(weekEnd.getDate() + 6)
      const endDateObj = new Date(weekEnd.getFullYear(), weekEnd.getMonth(), weekEnd.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'month') {
      const monthStart = new Date(now.getFullYear(), now.getMonth(), 1)
      const startDateObj = new Date(monthStart.getFullYear(), monthStart.getMonth(), monthStart.getDate(), 0, 0, 0)
      const monthEnd = new Date(now.getFullYear(), now.getMonth() + 1, 0)
      const endDateObj = new Date(monthEnd.getFullYear(), monthEnd.getMonth(), monthEnd.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'specific') {
      if (!props.customDate) {
        emit('show-message', '请选择日期', 'error')
        return
      }
      const date = new Date(props.customDate)
      const startDateObj = new Date(date.getFullYear(), date.getMonth(), date.getDate(), 0, 0, 0)
      const endDateObj = new Date(date.getFullYear(), date.getMonth(), date.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'range') {
      if (!props.customDateRange.start || !props.customDateRange.end) {
        emit('show-message', '请选择日期范围', 'error')
        return
      }
      const start = new Date(props.customDateRange.start)
      const end = new Date(props.customDateRange.end)
      const startDateObj = new Date(start.getFullYear(), start.getMonth(), start.getDate(), 0, 0, 0)
      const endDateObj = new Date(end.getFullYear(), end.getMonth(), end.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else {
      return
    }
    
    const analysis = await healthStore.generateAiAnalysis(username, startDate, endDate)
    
    // 格式化分析日期显示
    const formatAnalysisDate = (start, end) => {
      const startDateObj = new Date(start)
      const endDateObj = new Date(end)
      const formatDateShort = (date) => {
        const year = date.getFullYear()
        const month = String(date.getMonth() + 1).padStart(2, '0')
        const day = String(date.getDate()).padStart(2, '0')
        return `${year}-${month}-${day}`
      }
      // 检查是否是同一天
      const isSameDay = startDateObj.getFullYear() === endDateObj.getFullYear() &&
                       startDateObj.getMonth() === endDateObj.getMonth() &&
                       startDateObj.getDate() === endDateObj.getDate()
      
      if (isSameDay) {
        return formatDateShort(startDateObj)
      } else {
        return `${formatDateShort(startDateObj)} ~ ${formatDateShort(endDateObj)}`
      }
    }
    
    const analysisDate = formatAnalysisDate(startDate, endDate)
    
    emit('analysis-generated', {
      analysisContent: analysis.analysis,
      healthLevel: analysis.healthLevel,
      analysisDate: analysisDate
    })
  } catch (error) {
    // 只处理非取消的错误
    if (error && error.name !== 'CanceledError') {
      let errorMessage = '生成AI分析失败，请稍后重试'
      if (error.response && error.response.data && error.response.data.error) {
        errorMessage = error.response.data.error
      } else if (error.response && error.response.status === 400) {
        errorMessage = '请求参数错误，请检查日期范围'
      } else if (error.code === 'ECONNABORTED') {
        errorMessage = 'AI分析超时，请稍后重试'
      }
      console.error('AI分析错误:', errorMessage)
      emit('show-message', errorMessage, 'error')
    }
  }
}

const cancelAiAnalysis = () => {

  const cancelled = healthStore.cancelAiAnalysis()
  if (cancelled) {
    emit('show-message', '用户已取消分析', 'info')
  }
}

const saveAnalysis = async () => {
  let username, startDate, endDate
  try {
    username = localStorage.getItem('username')
    const token = localStorage.getItem('token')
    
    if (!username) {
      emit('show-message', '请先登录', 'error')
      return
    }
    
    if (!token) {
      emit('show-message', '登录已过期，请重新登录', 'error')
      window.location.href = '/'
      return
    }

    if (!aiAnalysisData.value.analysisContent) {
      emit('show-message', '请先生成分析报告', 'error')
      return
    }

    const now = new Date()
    
    const formatDate = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day}T${hours}:${minutes}`
    }

    if (props.selectedRange === 'day') {
      const startDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 0, 0, 0)
      const endDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'yesterday') {
      const yesterday = new Date(now)
      yesterday.setDate(yesterday.getDate() - 1)
      const startDateObj = new Date(yesterday.getFullYear(), yesterday.getMonth(), yesterday.getDate(), 0, 0, 0)
      const endDateObj = new Date(yesterday.getFullYear(), yesterday.getMonth(), yesterday.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'week') {
      const weekStart = new Date(now)
      const dayOfWeek = weekStart.getDay()
      const diffToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1
      weekStart.setDate(weekStart.getDate() - diffToMonday)
      const startDateObj = new Date(weekStart.getFullYear(), weekStart.getMonth(), weekStart.getDate(), 0, 0, 0)
      const weekEnd = new Date(weekStart)
      weekEnd.setDate(weekEnd.getDate() + 6)
      const endDateObj = new Date(weekEnd.getFullYear(), weekEnd.getMonth(), weekEnd.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'month') {
      const monthStart = new Date(now.getFullYear(), now.getMonth(), 1)
      const startDateObj = new Date(monthStart.getFullYear(), monthStart.getMonth(), monthStart.getDate(), 0, 0, 0)
      const monthEnd = new Date(now.getFullYear(), now.getMonth() + 1, 0)
      const endDateObj = new Date(monthEnd.getFullYear(), monthEnd.getMonth(), monthEnd.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'specific') {
      if (!props.customDate) {
        emit('show-message', '请选择日期', 'error')
        return
      }
      const date = new Date(props.customDate)
      const startDateObj = new Date(date.getFullYear(), date.getMonth(), date.getDate(), 0, 0, 0)
      const endDateObj = new Date(date.getFullYear(), date.getMonth(), date.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else if (props.selectedRange === 'range') {
      if (!props.customDateRange.start || !props.customDateRange.end) {
        emit('show-message', '请选择日期范围', 'error')
        return
      }
      const start = new Date(props.customDateRange.start)
      const end = new Date(props.customDateRange.end)
      const startDateObj = new Date(start.getFullYear(), start.getMonth(), start.getDate(), 0, 0, 0)
      const endDateObj = new Date(end.getFullYear(), end.getMonth(), end.getDate(), 23, 59, 59)
      startDate = formatDate(startDateObj)
      endDate = formatDate(endDateObj)
    } else {
      return
    }

    const analysisData = {
      analysis: aiAnalysisData.value.analysisContent,
      healthLevel: aiAnalysisData.value.healthLevel,
      analysisDate: aiAnalysisData.value.analysisDate
    }
    
    await healthStore.saveAiAnalysis(username, startDate, endDate, analysisData)
    emit('show-message', '分析已保存')
    emit('analysis-saved')
  } catch (error) {
    let errorMessage = '保存分析失败，请稍后重试'
    if (error.response && error.response.data && error.response.data.error) {
      errorMessage = error.response.data.error
    } else if (error.response && error.response.status === 400) {
      errorMessage = '请求参数错误，请检查数据'
    } else if (error.response && error.response.status === 401) {
      errorMessage = '登录已过期，请重新登录'
      window.location.href = '/'
    } else if (error.response && error.response.status === 500) {
      errorMessage = '服务器内部错误，请稍后重试'
    }
    emit('show-message', errorMessage, 'error')
  }
}
</script>
