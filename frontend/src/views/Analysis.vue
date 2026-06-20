<template>
  <Layout title="健康分析">
    <div class="record__content">
      <div class="record__container">
        <!-- 消息提示 -->
        <div v-if="showMessage" class="record__message-toast" :class="messageType">
          {{ message }}
        </div>

        <!-- 健康分析版块 -->
        <div class="record__section">
          <div class="record__section-header">
            <div class="record__section-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="22" y1="12" x2="18" y2="12"></line>
                <line x1="6" y1="12" x2="2" y2="12"></line>
                <rect x="4" y="6" width="16" height="12" rx="2"></rect>
              </svg>
            </div>
            <div class="record__section-header-content">
              <h3 class="record__section-title">健康分析</h3>
              <p class="record__section-hint">根据您的健康数据生成分析报告</p>
            </div>
            <div class="analysis__date-selector">
              <div class="analysis__date-selector-options">
                <button
                  v-for="range in timeRanges"
                  :key="range.value"
                  :class="['analysis__time-range-btn', { 'analysis__time-range-btn--active': selectedRange === range.value }]"
                  @click="selectedRange = range.value"
                >
                  {{ range.label }}
                </button>
              </div>
              <div class="analysis__date-selector-specific" v-if="selectedRange === 'specific'">
                <div class="analysis__date-selector-group">
                  <label>选择日期：</label>
                  <CustomDatePicker v-model="customDate" date-only />
                </div>
              </div>
              <div class="analysis__date-selector-specific" v-if="selectedRange === 'range'">
                <div class="analysis__date-selector-group">
                  <label>开始日期：</label>
                  <CustomDatePicker v-model="customDateRange.start" date-only />
                </div>
                <div class="analysis__date-selector-group">
                  <label>结束日期：</label>
                  <CustomDatePicker v-model="customDateRange.end" date-only />
                </div>
              </div>
            </div>
          </div>
          <div class="record__section-content">
            <h4 class="record__subsection-title">健康总结</h4>
            <div class="analysis__stats-grid">
              <div class="analysis__stat-card">
                <div class="analysis__stat-icon-section">
                  <div class="analysis__stat-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M17 8h1a4 4 0 0 1 0 8h-1"></path>
                      <path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V8z"></path>
                      <line x1="6" y1="1" x2="6" y2="4"></line>
                      <line x1="10" y1="1" x2="10" y2="4"></line>
                      <line x1="14" y1="1" x2="14" y2="4"></line>
                    </svg>
                  </div>
                  <h3 class="analysis__stat-title">饮食</h3>
                </div>
                <div class="analysis__stat-content">
                  <p class="analysis__stat-value" v-html="summaryData.food"></p>
                </div>
              </div>
              <div class="analysis__stat-card">
                <div class="analysis__stat-icon-section">
                  <div class="analysis__stat-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
                    </svg>
                  </div>
                  <h3 class="analysis__stat-title">运动</h3>
                </div>
                <div class="analysis__stat-content">
                  <p class="analysis__stat-value" v-html="summaryData.exercise"></p>
                </div>
              </div>
              <div class="analysis__stat-card">
                <div class="analysis__stat-icon-section">
                  <div class="analysis__stat-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M17 18a5 5 0 0 0-10 0"></path>
                      <line x1="12" y1="2" x2="12" y2="9"></line>
                      <line x1="4.22" y1="10.22" x2="5.64" y2="11.64"></line>
                      <line x1="1" y1="18" x2="3" y2="18"></line>
                      <line x1="21" y1="18" x2="23" y2="18"></line>
                      <line x1="18.36" y1="11.64" x2="19.78" y2="10.22"></line>
                      <line x1="23" y1="22" x2="1" y2="22"></line>
                      <polyline points="8 6 12 2 16 6"></polyline>
                    </svg>
                  </div>
                  <h3 class="analysis__stat-title">睡眠</h3>
                </div>
                <div class="analysis__stat-content">
                  <p class="analysis__stat-value" v-html="summaryData.sleep"></p>
                </div>
              </div>
              <div class="analysis__stat-card">
                <div class="analysis__stat-icon-section">
                  <div class="analysis__stat-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <circle cx="12" cy="12" r="10"></circle>
                      <path d="M8 14s1.5 2 4 2 4-2 4-2"></path>
                      <line x1="9" y1="9" x2="9.01" y2="9"></line>
                      <line x1="15" y1="9" x2="15.01" y2="9"></line>
                    </svg>
                  </div>
                  <h3 class="analysis__stat-title">情绪</h3>
                </div>
                <div class="analysis__stat-content">
                  <p class="analysis__stat-value" v-html="summaryData.mood"></p>
                </div>
              </div>
              <div class="analysis__stat-card">
                <div class="analysis__stat-icon-section">
                  <div class="analysis__stat-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <circle cx="12" cy="5" r="3"></circle>
                      <path d="M19 12c-1.5 0-3-1-3-2.5s1.5-2.5 3-2.5 3 1 3 2.5-1.5 2.5-3 2.5z"></path>
                      <path d="M5 12c1.5 0 3-1 3-2.5S6.5 7 5 7 2 8 2 9.5 3.5 12 5 12z"></path>
                      <path d="M12 22c4.4 0 8-3.6 8-8s-3.6-8-8-8-8 3.6-8 8 3.6 8 8 8z"></path>
                    </svg>
                  </div>
                  <h3 class="analysis__stat-title">体重</h3>
                </div>
                <div class="analysis__stat-content">
                  <p class="analysis__stat-value" v-html="summaryData.weight"></p>
                </div>
              </div>
            </div>

            <!-- 营养对比图表 -->
            <div class="analysis__nutrition-chart">
              <h4 class="record__subsection-title">营养摄入对比</h4>
              <div v-if="nutritionChartLoading" class="dashboard__loading-container">
                <div class="dashboard__loading-spinner"></div>
                <p>加载营养数据...</p>
              </div>
              <div v-else-if="nutritionChartData.length === 0" class="dashboard__activity-empty">
                <p>暂无营养数据</p>
              </div>
              <HealthCharts
                v-else
                :chartData="nutritionChartData"
                chartType="nutrition"
                :height="'320px'"
              />
            </div>

            <!-- AI 健康分析部分 -->
            <AiAnalysis
              :selectedRange="selectedRange"
              :customDate="customDate"
              :customDateRange="customDateRange"
              @show-message="showToast"
              @analysis-saved="fetchAiAnalysisRecords"
            />
          </div>
        </div>

        <!-- AI分析报告版块 -->
        <AiAnalysisRecords 
          :records="aiAnalysisRecords"
          @showDetails="showRecordDetails"
          @edit="editRecord"
          @delete="deleteRecord"
          @toggleFavorite="toggleFavorite"
          @show-message="showToast" 
        />
      </div>
    </div>
    <!-- 删除确认模态框 -->
    <div v-if="showDeleteModal" class="modal__overlay" @click="closeDeleteModal">
      <div class="delete-modal__container" @click.stop>
        <div class="delete-modal__header">
          <h3>确认删除</h3>
        </div>
        <div class="delete-modal__body">
          <p>{{ deleteModalMessage }}</p>
          <div class="delete-modal__checkbox">
            <input type="checkbox" id="skipDeleteConfirm" v-model="skipDeleteConfirm">
            <label for="skipDeleteConfirm">本次登录不再提示</label>
          </div>
        </div>
        <div class="delete-modal__footer">
          <button @click="closeDeleteModal" class="delete-modal__btn delete-modal__btn--cancel">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
            <span>取消</span>
          </button>
          <button @click="confirmDelete" class="delete-modal__btn delete-modal__btn--delete">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="3,6 5,6 21,6"></polyline>
              <path d="M19,6v14a2,2 0 0,1 -2,2H7a2,2 0 0,1 -2,-2V6m3,0V4a2,2 0 0,1 2,-2h4a2,2 0 0,1 2,2v2"></path>
            </svg>
            <span>删除</span>
          </button>
        </div>
      </div>
    </div>
    
    <!-- 查看记录模态框 -->
    <div v-if="showDetailsModal" class="modal__overlay" @click="closeDetailsModal">
      <div class="modal__container" @click.stop>
        <div class="modal__content">
          <div class="modal__header">
            <h3>AI分析报告详情</h3>
            <button @click="closeDetailsModal" class="modal__close-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <div class="modal__body">
            <div v-if="selectedRecord">
              <div class="record__detail-row">
                <div class="record__detail-item">
                  <label>生成日期</label>
                  <span class="record__detail-value">{{ formatDate(selectedRecord.createdAt) }}</span>
                </div>
                <div class="record__detail-item">
                  <label>健康评价</label>
                  <span class="record__detail-value">{{ getRatingLabel(selectedRecord.healthLevel) }}</span>
                </div>
              </div>
              <div class="record__detail-row">
                <div class="record__detail-item record__detail-item--full-width">
                  <label>分析日期</label>
                  <span class="record__detail-value">{{ selectedRecord.analysisDate || '-' }}</span>
                </div>
              </div>
              <div class="analysis__ai-content-formatted" style="font-size: 15px; line-height: 1.7; color: var(--text-secondary); padding: 24px; background: linear-gradient(135deg, var(--bg-card) 0%, rgba(var(--theme-color-rgb), 0.05) 100%); border-radius: 16px; box-shadow: 0 4px 20px rgba(var(--theme-color-rgb), 0.1); border: 1px solid rgba(var(--theme-color-rgb), 0.15); max-height: 600px; overflow-y: auto;" v-html="formatAnalysisContent(selectedRecord.analysisContent || selectedRecord.analysis)"></div>
              <div v-if="selectedRecord.notes" class="analysis__ai-notes">
                <h4>备注</h4>
                <p>{{ selectedRecord.notes }}</p>
              </div>
            </div>
          </div>
          <div class="form__submit-container">
            <button @click="editRecord(selectedRecord)" class="form__submit-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
              </svg>
              <span>编辑</span>
            </button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 编辑记录模态框 -->
    <div v-if="showEditModal" class="modal__overlay" @click="closeEditModal">
      <div class="modal__container" @click.stop>
        <div class="modal__content">
          <div class="modal__header">
            <h3>编辑AI分析报告</h3>
            <button @click="closeEditModal" class="modal__close-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <div class="modal__body">
            <div v-if="selectedRecord">
              <div class="analysis__edit-form">
                <div class="analysis__edit-form-group">
                  <label class="analysis__edit-label">生成日期</label>
                  <CustomDatePicker v-model="editForm.createdAt" />
                </div>
                <div class="analysis__edit-form-group">
                  <label class="analysis__edit-label">备注</label>
                  <textarea v-model="editForm.notes" rows="4" class="analysis__edit-textarea" placeholder="请输入备注..."></textarea>
                </div>
              </div>
            </div>
          </div>
          <div class="form__submit-container">
            <button @click="saveEdit" class="form__submit-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              <span>保存</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, watch, onMounted, computed, onActivated } from 'vue'
import { marked } from 'marked'
import Layout from '../components/common/Layout.vue'
import CustomDatePicker from '../components/common/CustomDatePicker.vue'
import HealthCharts from '../components/common/HealthCharts.vue'
import AiAnalysis from '../components/modules/analysis/AiAnalysis.vue'
import AiAnalysisRecords from '../components/modules/analysis/AiAnalysisRecords.vue'
import { useHealthStore } from '../stores/healthStore'
import healthService from '../services/healthService'
import { formatDate as formatDateUtil } from '../utils/commonUtils'
import '../styles/pages/record.css'
import '../styles/pages/analysis.css'
import '../styles/components/analysis.css'

// 定义组件名称用于keep-alive
defineOptions({
  name: 'Analysis'
})

const healthStore = useHealthStore()

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  return formatDateUtil(dateString)
}

// 确保formatDate在模板中可用
defineExpose({
  formatDate
})

// 格式化分析内容
const formatAnalysisContent = (content) => {
  if (!content) return ''
  
  // 使用marked库解析MD格式
  let formattedContent = marked.parse(content)
  
  // 移除高亮样式，使用普通文本样式
  // 健康评价相关内容
  // 关键建议
  // 重要结论
  
  return formattedContent
}

// 将数值评分转换为评价等级
const getRatingLabel = (level) => {
  return level || '未评价'
}

const selectedRange = ref('day')
const timeRanges = [
  { label: '今天', value: 'day' },
  { label: '昨天', value: 'yesterday' },
  { label: '本周', value: 'week' },
  { label: '本月', value: 'month' },
  { label: '具体日期', value: 'specific' },
  { label: '日期范围', value: 'range' }
]

const customDate = ref('')
const customDateRange = ref({
  start: '',
  end: ''
})

const summaryData = ref({
  food: '加载中...',
  exercise: '加载中...',
  sleep: '加载中...',
  mood: '加载中...',
  weight: '加载中...'
})

const showMessage = ref(false)
const message = ref('')
const messageType = ref('success')

// 营养对比图表数据
const nutritionChartData = ref([])
const nutritionChartLoading = ref(false)

// AI分析报告数据
const aiAnalysisRecords = computed(() => healthStore.aiAnalysisRecords)

// 删除确认模态框状态
const showDeleteModal = ref(false)
const deleteRecordIds = ref([])
const skipDeleteConfirm = ref(false)
const deleteModalMessage = ref('')

// 查看详情模态框状态
const showDetailsModal = ref(false)
const selectedRecord = ref(null)

// 编辑记录模态框状态
const showEditModal = ref(false)
const editForm = ref({
  createdAt: '',
  notes: ''
})

const showToast = (msg, type = 'success') => {
  message.value = msg
  messageType.value = type
  showMessage.value = true
  setTimeout(() => {
    showMessage.value = false
  }, 3000)
}

// 事件处理函数
const showRecordDetails = (record) => {
  selectedRecord.value = record
  showDetailsModal.value = true
}

const editRecord = (record) => {
  selectedRecord.value = record
  
  // 转换日期格式为 datetime-local 期望的格式 (YYYY-MM-DDTHH:mm)，使用北京时间
  let createdAtValue = record.createdAt || ''
  
  // 如果是数字类型（时间戳），转换为字符串
  if (typeof createdAtValue === 'number') {
    createdAtValue = new Date(createdAtValue).toISOString()
  }
  
  // 统一转换为北京时间 (UTC+8)
  if (createdAtValue) {
    try {
      const date = new Date(createdAtValue)
      if (!isNaN(date.getTime())) {
        // 转换为北京时间 (UTC+8) 格式 YYYY-MM-DDTHH:mm
        const beijingTime = new Date(date.getTime() + (8 * 60 * 60 * 1000))
        const year = beijingTime.getUTCFullYear()
        const month = String(beijingTime.getUTCMonth() + 1).padStart(2, '0')
        const day = String(beijingTime.getUTCDate()).padStart(2, '0')
        const hours = String(beijingTime.getUTCHours()).padStart(2, '0')
        const minutes = String(beijingTime.getUTCMinutes()).padStart(2, '0')
        createdAtValue = `${year}-${month}-${day}T${hours}:${minutes}`
      }
    } catch (e) {
      console.error('日期转换失败:', e)
      createdAtValue = ''
    }
  }
  
  editForm.value = {
    createdAt: createdAtValue,
    notes: record.notes || ''
  }
  showEditModal.value = true
  // 关闭查看模态框
  showDetailsModal.value = false
}

// 关闭查看详情模态框
const closeDetailsModal = () => {
  showDetailsModal.value = false
  selectedRecord.value = null
}

// 关闭编辑模态框
const closeEditModal = () => {
  showEditModal.value = false
  selectedRecord.value = null
  editForm.value = {
    createdAt: '',
    notes: ''
  }
}

// 保存编辑
const saveEdit = async () => {
  if (!selectedRecord.value) return
  
  try {
    // 直接调用后端API更新记录
    await healthService.aiAnalysis.updateRecord(selectedRecord.value.id, {
      createdAt: editForm.value.createdAt,
      notes: editForm.value.notes
    })
    
    // 更新本地状态
    selectedRecord.value.createdAt = editForm.value.createdAt
    selectedRecord.value.notes = editForm.value.notes
    
    // 找到并更新aiAnalysisRecords中的对应记录
    const index = aiAnalysisRecords.value.findIndex(r => r.id === selectedRecord.value.id)
    if (index !== -1) {
      aiAnalysisRecords.value[index] = { ...selectedRecord.value }
    }
    
    showEditModal.value = false
    selectedRecord.value = null
    showToast('编辑成功')
  } catch (error) {
    console.error('编辑失败:', error)
    showToast('编辑失败，请稍后重试', 'error')
  }
}

const deleteRecord = (recordIds) => {
  deleteRecordIds.value = recordIds
  
  // 设置删除确认消息
  deleteModalMessage.value = recordIds.length > 1 ? `确定要删除选中的 ${recordIds.length} 条AI分析报告吗？此操作不可撤销。` : '确定要删除这条AI分析报告吗？此操作不可撤销。'
  
  // 检查是否需要显示确认模态框
  const skipConfirm = localStorage.getItem('skipDeleteConfirm') === 'true'
  const savedUsername = localStorage.getItem('skipDeleteConfirmUsername')
  const currentUsername = localStorage.getItem('username')
  
  // 只有当skipConfirm为true且用户名相同（同一登录会话）时才跳过确认
  if (skipConfirm && savedUsername === currentUsername) {
    // 直接删除
    confirmDelete()
  } else {
    // 显示删除确认模态框
    showDeleteModal.value = true
  }
}

const toggleFavorite = async (record) => {
  try {
    const newFavoriteState = !record.favorited
    
    // 先更新本地状态，提供即时反馈
    record.favorited = newFavoriteState
    
    await healthStore.toggleAiAnalysisFavorite(record.id, newFavoriteState)
    showToast(newFavoriteState ? '已添加收藏' : '已取消收藏')
  } catch (error) {
    // 如果失败，恢复原来的状态
    record.favorited = !record.favorited
    console.error('更新收藏状态失败:', error)
    showToast('操作失败，请稍后重试', 'error')
  }
}



// 确认删除
const confirmDelete = async () => {
  try {
    // 调用后端API删除记录
    await healthStore.deleteAiAnalysisRecords(deleteRecordIds.value)
    
    // 保存跳过确认的设置
    if (skipDeleteConfirm.value) {
      localStorage.setItem('skipDeleteConfirm', 'true')
      localStorage.setItem('skipDeleteConfirmUsername', localStorage.getItem('username'))
    }
    
    showDeleteModal.value = false
    showToast('删除成功')
  } catch (error) {
    console.error('删除记录失败:', error)
    showToast('删除失败，请稍后重试', 'error')
  }
}

// 关闭删除模态框
const closeDeleteModal = () => {
  showDeleteModal.value = false
  deleteRecordIds.value = []
}

const getDateRangeText = () => {
  if (selectedRange.value === 'day') {
    return '今日'
  } else if (selectedRange.value === 'yesterday') {
    return '昨日'
  } else if (selectedRange.value === 'week') {
    return '本周'
  } else if (selectedRange.value === 'month') {
    return '本月'
  } else if (selectedRange.value === 'specific') {
    return customDate.value
  } else if (selectedRange.value === 'range') {
    return `${customDateRange.value.start}至${customDateRange.value.end}`
  }
  return ''
}

const fetchAnalysisData = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      console.error('User not logged in')
      return
    }

    let startDate, endDate
    const now = new Date()

    const formatDateForApi = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day}T${hours}:${minutes}`
    }

    if (selectedRange.value === 'day') {
      const startDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 0, 0, 0)
      const endDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59, 59)
      startDate = formatDateForApi(startDateObj)
      endDate = formatDateForApi(endDateObj)
    } else if (selectedRange.value === 'yesterday') {
      const yesterday = new Date(now)
      yesterday.setDate(yesterday.getDate() - 1)
      const startDateObj = new Date(yesterday.getFullYear(), yesterday.getMonth(), yesterday.getDate(), 0, 0, 0)
      const endDateObj = new Date(yesterday.getFullYear(), yesterday.getMonth(), yesterday.getDate(), 23, 59, 59)
      startDate = formatDateForApi(startDateObj)
      endDate = formatDateForApi(endDateObj)
    } else if (selectedRange.value === 'week') {
      const weekStart = new Date(now)
      const dayOfWeek = weekStart.getDay()
      const diffToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1
      weekStart.setDate(weekStart.getDate() - diffToMonday)
      const startDateObj = new Date(weekStart.getFullYear(), weekStart.getMonth(), weekStart.getDate(), 0, 0, 0)
      const weekEnd = new Date(weekStart)
      weekEnd.setDate(weekEnd.getDate() + 6)
      const endDateObj = new Date(weekEnd.getFullYear(), weekEnd.getMonth(), weekEnd.getDate(), 23, 59, 59)
      startDate = formatDateForApi(startDateObj)
      endDate = formatDateForApi(endDateObj)
    } else if (selectedRange.value === 'month') {
      const monthStart = new Date(now.getFullYear(), now.getMonth(), 1)
      const startDateObj = new Date(monthStart.getFullYear(), monthStart.getMonth(), monthStart.getDate(), 0, 0, 0)
      const monthEnd = new Date(now.getFullYear(), now.getMonth() + 1, 0)
      const endDateObj = new Date(monthEnd.getFullYear(), monthEnd.getMonth(), monthEnd.getDate(), 23, 59, 59)
      startDate = formatDateForApi(startDateObj)
      endDate = formatDateForApi(endDateObj)
    } else if (selectedRange.value === 'specific') {
      if (!customDate.value) {
        return
      }
      const date = new Date(customDate.value)
      const startDateObj = new Date(date.getFullYear(), date.getMonth(), date.getDate(), 0, 0, 0)
      const endDateObj = new Date(date.getFullYear(), date.getMonth(), date.getDate(), 23, 59, 59)
      startDate = formatDateForApi(startDateObj)
      endDate = formatDateForApi(endDateObj)
    } else if (selectedRange.value === 'range') {
      if (!customDateRange.value.start || !customDateRange.value.end) {
        return
      }
      const start = new Date(customDateRange.value.start)
      const end = new Date(customDateRange.value.end)
      const startDateObj = new Date(start.getFullYear(), start.getMonth(), start.getDate(), 0, 0, 0)
      const endDateObj = new Date(end.getFullYear(), end.getMonth(), end.getDate(), 23, 59, 59)
      startDate = formatDateForApi(startDateObj)
      endDate = formatDateForApi(endDateObj)
    } else {
      return
    }

    const isSingleDay = selectedRange.value === 'day' || selectedRange.value === 'yesterday' || selectedRange.value === 'specific'

    let foodSummary, weightSummary, moodSummary, exerciseSummary, sleepSummary
    try {
      foodSummary = await healthService.food.getSummary(username, startDate, endDate)
      weightSummary = await healthService.weight.getSummary(username, startDate, endDate)
      moodSummary = await healthService.mood.getSummary(username, startDate, endDate)
      exerciseSummary = await healthService.exercise.getSummary(username, startDate, endDate)
      sleepSummary = await healthService.sleep.getSummary(username, startDate, endDate)
    } catch (error) {
      return
    }

    let foodSummaryText = ''
    if (foodSummary.totalRecords > 0) {
      foodSummaryText = `${getDateRangeText()}共记录<span class="analysis__theme-value">${foodSummary.totalRecords}</span>次饮食，总热量<span class="analysis__theme-value">${foodSummary.totalCalories}卡路里</span>`

      if (foodSummary.dailyRecords && foodSummary.dailyRecords.length > 0) {
        foodSummaryText += '<br>'
        foodSummary.dailyRecords.forEach(day => {
          foodSummaryText += `<span class="analysis__date-label">${day.date}</span>`
          day.meals.forEach(meal => {
            foodSummaryText += ` <span class="analysis__item-box"><span class="analysis__theme-value">${meal.mealType}</span>|${meal.recordTime.substring(11, 16)}</span> <span class="analysis__separator">⟶</span> `
            meal.foodItems.forEach((item, index) => {
              foodSummaryText += `<span class="analysis__item-box">${item.name}`
              if (item.amount) {
                foodSummaryText += `(${item.amount})`
              }
              foodSummaryText += `</span>`
              if (index < meal.foodItems.length - 1) {
                foodSummaryText += ' '
              }
            })
            foodSummaryText += ` <span class="analysis__theme-value">${meal.calories}卡路里</span>&nbsp;<span class="analysis__star-spin">★</span>&nbsp;`
          })
          foodSummaryText += '<br>'
        })
      }
    } else {
      foodSummaryText = `${getDateRangeText()}暂无饮食记录`
    }

    let weightSummaryText = ''
    if (weightSummary.totalRecords > 0) {
      let allRecords = []
      if (weightSummary.dailyRecords && weightSummary.dailyRecords.length > 0) {
        weightSummary.dailyRecords.forEach(day => {
          if (day.records && day.records.length > 0) {
            day.records.forEach((record) => {
              allRecords.push({
                time: record.sortTime || record.recordDate,
                weight: record.weight
              })
            })
          }
        })
      }

      weightSummaryText = `${getDateRangeText()}共记录<span class="analysis__theme-value">${weightSummary.totalRecords}</span>次体重`

      if (!isSingleDay && allRecords.length > 0) {
        allRecords.sort((a, b) => new Date(a.time) - new Date(b.time))
        const firstRecord = allRecords[0]
        const lastRecord = allRecords[allRecords.length - 1]
        const diff = lastRecord.weight - firstRecord.weight
        const diffText = diff > 0
          ? `<span class="analysis__weight-change">胖了${diff.toFixed(1)}kg</span>`
          : `<span class="analysis__weight-change">瘦了${Math.abs(diff).toFixed(1)}kg</span>`
        weightSummaryText += `，<span class="analysis__metric">总体变化：</span>${diffText}`
      }

      if (weightSummary.dailyRecords && weightSummary.dailyRecords.length > 0) {
        weightSummaryText += '<br>'
        weightSummary.dailyRecords.forEach(day => {
          weightSummaryText += `<span class="analysis__date-label">${day.date}</span>`
          if (day.records && day.records.length > 0) {
            day.records.forEach((record, index) => {
              weightSummaryText += `<span class="analysis__metric">${record.weight}kg</span>`
              if (index < day.records.length - 1) {
                weightSummaryText += '<span class="analysis__separator">、</span>'
              }
            })
          }
          weightSummaryText += '&nbsp;<span class="analysis__star-spin">★</span>&nbsp;<br>'
        })
      }
    } else {
      weightSummaryText = `${getDateRangeText()}暂无体重记录`
    }

    let moodSummaryText = ''
    if (moodSummary.totalRecords > 0) {
      const overallMoodCount = {}
      moodSummary.dailyRecords.forEach(day => {
        if (day.moodCount) {
          Object.entries(day.moodCount).forEach(([mood, count]) => {
            overallMoodCount[mood] = (overallMoodCount[mood] || 0) + count
          })
        }
      })

      let overallMoodStatsText = ''
      if (Object.keys(overallMoodCount).length > 0) {
        overallMoodStatsText = Object.entries(overallMoodCount)
          .sort((a, b) => b[1] - a[1])
          .map(([mood, count]) =>
            `<span class="analysis__theme-value">${mood}${count}次</span>`
          ).join('<span class="analysis__separator">，</span>')
      }

      moodSummaryText = `${getDateRangeText()}共记录<span class="analysis__theme-value">${moodSummary.totalRecords}</span>次情绪，${overallMoodStatsText}`

      if (moodSummary.dailyRecords && moodSummary.dailyRecords.length > 0) {
        moodSummaryText += '<br>'
        moodSummary.dailyRecords.forEach(day => {
          moodSummaryText += `<span class="analysis__date-label">${day.date}</span>`
          if (day.moodCount && Object.keys(day.moodCount).length > 0) {
            const dailyMoodStats = Object.entries(day.moodCount)
              .sort((a, b) => b[1] - a[1])
              .map(([mood, count]) =>
                `<span class="analysis__theme-value">${mood}${count}次</span>`
              ).join('<span class="analysis__separator">，</span>')
            moodSummaryText += dailyMoodStats
          }
          moodSummaryText += '&nbsp;<span class="analysis__star-spin">★</span>&nbsp;<br>'
        })
      }
    } else {
      moodSummaryText = `${getDateRangeText()}暂无情绪记录`
    }

    let exerciseSummaryText = ''
    if (exerciseSummary.totalRecords > 0) {
      exerciseSummaryText = `${getDateRangeText()}共记录<span class="analysis__theme-value">${exerciseSummary.totalRecords}</span>次运动，消耗<span class="analysis__theme-value">${exerciseSummary.totalCalories}卡路里</span>`

      if (exerciseSummary.dailyRecords && exerciseSummary.dailyRecords.length > 0) {
        exerciseSummaryText += '<br>'
        exerciseSummary.dailyRecords.forEach(day => {
          exerciseSummaryText += `<span class="analysis__date-label">${day.date}</span>`
          day.workouts.forEach(workout => {
            exerciseSummaryText += ` <span class="analysis__item-box"><span class="analysis__theme-value">${workout.recordName}</span>|${workout.recordTime.substring(11, 16)}</span> <span class="analysis__separator">⟶</span> `
            if (workout.exerciseItems && workout.exerciseItems.length > 0) {
              workout.exerciseItems.forEach((item, index) => {
                const measurement = item.measurement || '未记录'
                const calories = item.calories || ''
                let itemText = item.exerciseType
                if (measurement) {
                  itemText += `(${measurement})`
                }
                if (calories) {
                  itemText += `(${calories}卡路里)`
                }
                exerciseSummaryText += `<span class="analysis__item-box">${itemText}</span>`
                if (index < workout.exerciseItems.length - 1) {
                  exerciseSummaryText += ' '
                }
              })
            }
            exerciseSummaryText += ` <span class="analysis__theme-value">${workout.caloriesBurned}卡路里</span>&nbsp;<span class="analysis__star-spin">★</span>&nbsp;`
          })
          exerciseSummaryText += '<br>'
        })
      }
    } else {
      exerciseSummaryText = `${getDateRangeText()}暂无运动记录`
    }

    let sleepSummaryText = ''
    if (sleepSummary.totalRecords > 0) {
      let qualityStatsText = ''
      if (sleepSummary.qualityCount && Object.keys(sleepSummary.qualityCount).length > 0) {
        const qualityEntries = Object.entries(sleepSummary.qualityCount)
          .sort((a, b) => b[1] - a[1])
        qualityStatsText = qualityEntries.map(([quality, count]) =>
          `<span class="analysis__theme-value">${quality}</span><span class="analysis__theme-value">${count}次</span>`
        ).join('<span class="analysis__separator">，</span>')
      }

      const avgDuration = typeof sleepSummary.avgDuration === 'number' ? sleepSummary.avgDuration.toFixed(1) : sleepSummary.avgDuration || '0.0'
      sleepSummaryText = `${getDateRangeText()}共记录<span class="analysis__theme-value">${sleepSummary.totalRecords}</span>次睡眠，平均时长<span class="analysis__theme-value">${avgDuration}小时</span>`
      if (qualityStatsText) {
        sleepSummaryText += `，${qualityStatsText}`
      }

      if (sleepSummary.dailyRecords && sleepSummary.dailyRecords.length > 0) {
        sleepSummaryText += '<br>'
        sleepSummary.dailyRecords.forEach(day => {
          sleepSummaryText += `<span class="analysis__date-label">${day.date}</span>`
          if (day.sleeps && day.sleeps.length > 0) {
            day.sleeps.forEach((sleep, index) => {
              const sleepTime = sleep.sleepTime ? sleep.sleepTime.substring(11, 16) : ''
              const wakeTime = sleep.wakeTime ? sleep.wakeTime.substring(11, 16) : ''
              const quality = sleep.sleepQuality || '未记录'
              const duration = sleep.duration ? `${sleep.duration}小时` : ''
              sleepSummaryText += ` <span class="analysis__metric">${sleepTime}-${wakeTime}</span>`
              if (duration) {
                sleepSummaryText += `<span class="analysis__separator">(${duration})</span>`
              }
              sleepSummaryText += `<span class="analysis__theme-value">${quality}</span>`
              if (index < day.sleeps.length - 1) {
                sleepSummaryText += '<span class="analysis__separator">、</span>'
              }
            })
          }
          sleepSummaryText += '&nbsp;<span class="analysis__star-spin">★</span>&nbsp;<br>'
        })
      }
    } else {
      sleepSummaryText = `${getDateRangeText()}暂无睡眠记录`
    }

    summaryData.value = {
      food: foodSummaryText,
      exercise: exerciseSummaryText,
      sleep: sleepSummaryText,
      mood: moodSummaryText,
      weight: weightSummaryText
    }

    // 提取营养对比图表数据
    nutritionChartData.value = []
    if (foodSummary && foodSummary.dailyRecords) {
      nutritionChartLoading.value = true
      try {
        foodSummary.dailyRecords.forEach(day => {
          let dayCarbs = 0
          let dayProtein = 0
          let dayFat = 0
          if (day.meals) {
            day.meals.forEach(meal => {
              dayCarbs += parseFloat(meal.totalCarbs || meal.carbs || meal.carbohydrates || 0)
              dayProtein += parseFloat(meal.totalProtein || meal.protein || 0)
              dayFat += parseFloat(meal.totalFat || meal.fat || 0)
            })
          }
          if (dayCarbs > 0 || dayProtein > 0 || dayFat > 0) {
            nutritionChartData.value.push({
              date: day.date,
              carbs: parseFloat(dayCarbs.toFixed(1)),
              protein: parseFloat(dayProtein.toFixed(1)),
              fat: parseFloat(dayFat.toFixed(1))
            })
          }
        })
      } finally {
        nutritionChartLoading.value = false
      }
    }
  } catch (error) {
    console.error('Error fetching analysis data:', error)
  }
}

watch(selectedRange, () => {
  fetchAnalysisData()
})

watch(customDate, (newVal, oldVal) => {
  if (newVal && selectedRange.value === 'specific' && newVal !== oldVal) {
    fetchAnalysisData()
  }
})

watch(customDateRange, (newVal, oldVal) => {
  if (newVal.start && newVal.end && selectedRange.value === 'range') {
    if (!oldVal || newVal.start !== oldVal.start || newVal.end !== oldVal.end) {
      fetchAnalysisData()
    }
  }
}, { deep: true })

watch(() => customDateRange.value.start, (newVal) => {
  if (newVal && customDateRange.value.end && selectedRange.value === 'range') {
    fetchAnalysisData()
  }
})

watch(() => customDateRange.value.end, (newVal) => {
  if (newVal && customDateRange.value.start && selectedRange.value === 'range') {
    fetchAnalysisData()
  }
})

const fetchAiAnalysisRecords = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      return
    }
    await healthStore.fetchAiAnalysisRecords(username)
  } catch (error) {
    console.error('获取AI分析报告失败:', error)
  }
}
// 当组件挂载时
onMounted(() => {
  fetchAnalysisData()
  fetchAiAnalysisRecords()
})

// 当组件被激活时（从缓存中恢复）
onActivated(() => {
  // 只在既没有正在生成分析，也没有已有分析内容时才清除数据
  // 这样可以保证：
  // 1. 正在生成的分析不会被中断
  // 2. 已生成的分析报告在页面切换时不会消失
  if (!healthStore.aiAnalysis.isGenerating && !healthStore.aiAnalysis.analysisContent) {
    healthStore.clearAiAnalysis()
  }
  fetchAnalysisData()
  fetchAiAnalysisRecords()
})
</script>
