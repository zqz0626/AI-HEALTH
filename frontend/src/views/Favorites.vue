<template>
  <Layout title="我的收藏">
    <div class="record__content">
      <div class="record__container">
        <!-- 消息提示 -->
        <div v-if="showMessage" class="record__message-toast" :class="messageType">
          {{ message }}
        </div>

        <!-- 收藏记录列表 -->
        <div class="record__section">
          <div class="record__section-header">
            <div class="record__section-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
              </svg>
            </div>
            <div class="record__section-header-content">
              <h3 class="record__section-title">我的收藏</h3>
              <p class="record__section-hint">共 {{ filteredRecords.length }} 条收藏记录</p>
            </div>
            <div class="record-list__header-actions">
              <button @click="toggleFilterPanel" class="btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"></polygon>
                </svg>
                筛选
              </button>
            </div>
          </div>

          <!-- 筛选面板 -->
          <div v-if="showFilterPanel" class="record-list__filter-panel">
            <div class="record-list__filter-panel-header">
              <h4>筛选条件</h4>
              <div class="record-list__filter-panel-actions">
                <button @click="clearAllFilters" class="record-list__filter-panel-clear-btn">清除全部</button>
                <button @click="selectAllFilters" class="record-list__filter-panel-select-all-btn">全选</button>
              </div>
            </div>
            <div class="record-list__filter-panel-content">
              <!-- 分类筛选 -->
              <div class="record-list__filter-group">
                <label class="record-list__filter-group-label">分类</label>
                <div class="record-list__filter-group-options">
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.category.all" @change="handleAllChange('category')">
                    <span>全部</span>
                  </label>
                  <label v-for="tab in tabs" :key="tab.value" class="record-list__filter-group-option">
                    <input type="checkbox" :value="tab.value" v-model="filterState.category[tab.value]" @change="handleOptionChange('category')">
                    <span>{{ tab.label }}</span>
                  </label>
                </div>
              </div>
              
              <!-- 时间筛选 -->
              <div class="record-list__filter-group">
                <label class="record-list__filter-group-label">时间</label>
                <div class="record-list__filter-group-options">
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.time.all" @change="handleAllChange('time')" :disabled="filterState.time.specificDate || filterState.time.dateRange">
                    <span>全部</span>
                  </label>
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.time.today" @change="handleOptionChange('time')">
                    <span>今天</span>
                  </label>
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.time.yesterday" @change="handleOptionChange('time')">
                    <span>昨天</span>
                  </label>
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.time.thisWeek" @change="handleOptionChange('time')">
                    <span>本周</span>
                  </label>
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.time.thisMonth" @change="handleOptionChange('time')">
                    <span>本月</span>
                  </label>
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.time.specificDate" @change="handleOptionChange('time')" :disabled="filterState.time.dateRange">
                    <span>具体日期</span>
                  </label>
                  <div v-if="filterState.time.specificDate" class="record-list__filter-group-option record-list__filter-group-option--date">
                    <input type="date" v-model="filterState.time.specificDateValue" class="record-list__filter-date-input">
                  </div>
                  <label class="record-list__filter-group-option">
                    <input type="checkbox" v-model="filterState.time.dateRange" @change="handleOptionChange('time')" :disabled="filterState.time.specificDate">
                    <span>日期范围</span>
                  </label>
                  <div v-if="filterState.time.dateRange" class="record-list__filter-group-option record-list__filter-group-option--daterange">
                    <input type="date" v-model="filterState.time.startDate" class="record-list__filter-date-input" placeholder="开始日期">
                    <span class="record-list__filter-date-separator">~</span>
                    <input type="date" v-model="filterState.time.endDate" class="record-list__filter-date-input" placeholder="结束日期">
                  </div>
                </div>
              </div>
              
              <!-- 排序 -->
              <div class="record-list__filter-group">
                <label class="record-list__filter-group-label">排序</label>
                <div class="record-list__filter-group-options">
                  <label class="record-list__filter-group-option">
                    <input type="radio" v-model="filterState.sort.order" :value="'desc'">
                    <span>时间逆序</span>
                  </label>
                  <label class="record-list__filter-group-option">
                    <input type="radio" v-model="filterState.sort.order" :value="'asc'">
                    <span>时间顺序</span>
                  </label>
                </div>
              </div>
            </div>
            <div class="record-list__filter-panel-footer">
              <button @click="applyFilters" class="record-list__filter-panel-apply-btn">应用筛选</button>
            </div>
          </div>

          <div class="record__section-content">
            <!-- 加载状态 -->
            <div v-if="loading" class="dashboard__loading-container">
              <div class="dashboard__loading-spinner"></div>
              <p>加载收藏中...</p>
            </div>

            <!-- 空状态 -->
            <div v-else-if="filteredRecords.length === 0" class="favorites__empty">
              <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
              </svg>
              <p>暂无收藏</p>
              <span class="favorites__empty-hint">快去收藏你喜欢的健康记录吧！</span>
            </div>

            <!-- 记录列表 -->
            <div v-else class="favorites__list">
              <div
                v-for="record in filteredRecords"
                :key="record._key"
                class="favorites__card"
                @click="goToRecord(record)"
              >
                <!-- 卡片左侧装饰条 -->
                <div class="favorites__card-accent" :class="'favorites__card-accent--' + record._type"></div>
                
                <!-- 卡片图标区域 -->
                <div class="favorites__card-icon-wrapper" :class="'favorites__card-icon-wrapper--' + record._type">
                  <div class="favorites__card-icon">
                    <!-- 饮食图标 -->
                    <svg v-if="record._type === 'food'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M17 8h1a4 4 0 0 1 0 8h-1"></path>
                      <path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V8z"></path>
                      <line x1="6" y1="1" x2="6" y2="4"></line>
                      <line x1="10" y1="1" x2="10" y2="4"></line>
                      <line x1="14" y1="1" x2="14" y2="4"></line>
                    </svg>
                    <!-- 运动图标 -->
                    <svg v-if="record._type === 'exercise'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
                    </svg>
                    <!-- 睡眠图标 -->
                    <svg v-if="record._type === 'sleep'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M17 18a5 5 0 0 0-10 0"></path>
                      <line x1="12" y1="2" x2="12" y2="9"></line>
                      <line x1="4.22" y1="10.22" x2="5.64" y2="11.64"></line>
                      <line x1="1" y1="18" x2="3" y2="18"></line>
                      <line x1="21" y1="18" x2="23" y2="18"></line>
                      <line x1="18.36" y1="11.64" x2="19.78" y2="10.22"></line>
                      <line x1="23" y1="22" x2="1" y2="22"></line>
                      <polyline points="8 6 12 2 16 6"></polyline>
                    </svg>
                    <!-- 体重图标 -->
                    <svg v-if="record._type === 'weight'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <circle cx="12" cy="5" r="3"></circle>
                      <path d="M19 12c-1.5 0-3-1-3-2.5s1.5-2.5 3-2.5 3 1 3 2.5-1.5 2.5-3 2.5z"></path>
                      <path d="M5 12c1.5 0 3-1 3-2.5S6.5 7 5 7 2 8 2 9.5 3.5 12 5 12z"></path>
                      <path d="M12 22c4.4 0 8-3.6 8-8s-3.6-8-8-8-8 3.6-8 8 3.6 8 8 8z"></path>
                    </svg>
                    <!-- 情绪图标 -->
                    <svg v-if="record._type === 'mood'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <circle cx="12" cy="12" r="10"></circle>
                      <path d="M8 14s1.5 2 4 2 4-2 4-2"></path>
                      <line x1="9" y1="9" x2="9.01" y2="9"></line>
                      <line x1="15" y1="9" x2="15.01" y2="9"></line>
                    </svg>
                    <!-- 分析图标 -->
                    <svg v-if="record._type === 'analysis'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <line x1="22" y1="12" x2="18" y2="12"></line>
                      <line x1="6" y1="12" x2="2" y2="12"></line>
                      <rect x="4" y="6" width="16" height="12" rx="2"></rect>
                    </svg>
                  </div>
                </div>
                
                <!-- 卡片内容区域 -->
                <div class="favorites__card-content">
                  <div class="favorites__card-header">
                    <span :class="['favorites__card-badge', 'favorites__card-badge--' + record._type]">
                      {{ getTypeLabel(record._type) }}
                    </span>
                    <span class="favorites__card-date">{{ record._date }}</span>
                  </div>
                  <h4 class="favorites__card-title">{{ record._title }}</h4>
                  <p class="favorites__card-desc">{{ record._desc }}</p>
                </div>
                
                <!-- 卡片操作区域 -->
                <div class="favorites__card-actions">
                  <button
                    class="favorites__card-unfavorite-btn"
                    @click.stop="unfavoriteRecord(record)"
                    title="取消收藏"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
                    </svg>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Layout from '../components/common/Layout.vue'
import healthService from '../services/healthService'

defineOptions({
  name: 'Favorites'
})

const router = useRouter()
const showMessage = ref(false)
const message = ref('')
const messageType = ref('success')
const loading = ref(true)
const activeTab = ref('all')
const showFilterPanel = ref(false)

const tabs = [
  { label: '饮食', value: 'food' },
  { label: '运动', value: 'exercise' },
  { label: '睡眠', value: 'sleep' },
  { label: '体重', value: 'weight' },
  { label: '情绪', value: 'mood' },
  { label: '分析报告', value: 'analysis' }
]

const filterState = ref({
  category: {
    all: true,
    food: true,
    exercise: true,
    sleep: true,
    weight: true,
    mood: true,
    analysis: true
  },
  time: {
    all: true,
    today: true,
    yesterday: true,
    thisWeek: true,
    thisMonth: true,
    specificDate: false,
    specificDateValue: '',
    dateRange: false,
    startDate: '',
    endDate: ''
  },
  sort: {
    order: 'desc'
  }
})

const getTypeLabel = (type) => {
  const map = {
    food: '饮食',
    exercise: '运动',
    sleep: '睡眠',
    weight: '体重',
    mood: '情绪',
    analysis: '分析'
  }
  return map[type] || type
}

const goToRecord = (record) => {
  const routeMap = {
    food: '/food',
    exercise: '/exercise',
    sleep: '/sleep',
    weight: '/weight',
    mood: '/mood',
    analysis: '/analysis'
  }
  const path = routeMap[record._type]
  if (path) {
    router.push(path)
  }
}

const allFavoriteRecords = ref([])

const getTabCount = (tabValue) => {
  if (tabValue === 'all') return allFavoriteRecords.value.length
  return allFavoriteRecords.value.filter(r => r._type === tabValue).length
}

const getRecordDate = (record) => {
  const dateStr = record.recordTime || record.recordDate || record.wakeTime || record.sleepTime || record.createdAt || record.analysisDate || ''
  if (!dateStr) return new Date(0)
  return new Date(dateStr)
}

const sortOrder = computed(() => filterState.value.sort.order)

const filteredRecords = computed(() => {
  let records = [...allFavoriteRecords.value]
  
  if (!filterState.value.category.all) {
    const activeCategories = []
    tabs.forEach(tab => {
      if (filterState.value.category[tab.value]) {
        activeCategories.push(tab.value)
      }
    })
    if (activeCategories.length === 0) return []
    records = records.filter(r => activeCategories.includes(r._type))
  }
  
  if (!filterState.value.time.all) {
    // 日期比较辅助函数：提取本地时间的 YYYY-MM-DD
    const getDateStr = (dateInput) => {
      const d = new Date(dateInput)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
    
    const now = new Date()
    const todayStr = getDateStr(now)
    
    const yesterday = new Date(now)
    yesterday.setDate(yesterday.getDate() - 1)
    const yesterdayStr = getDateStr(yesterday)
    
    const dayOfWeek = now.getDay() || 7
    const monday = new Date(now)
    monday.setDate(now.getDate() - dayOfWeek + 1)
    const weekStartStr = getDateStr(monday)
    
    const monthStartStr = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-01`
    
    const timeFilters = []
    
    if (filterState.value.time.today) {
      timeFilters.push(record => {
        const recordDate = getRecordDate(record)
        return getDateStr(recordDate) === todayStr
      })
    }
    
    if (filterState.value.time.yesterday) {
      timeFilters.push(record => {
        const recordDate = getRecordDate(record)
        return getDateStr(recordDate) === yesterdayStr
      })
    }
    
    if (filterState.value.time.thisWeek) {
      timeFilters.push(record => {
        const recordDate = getRecordDate(record)
        return getDateStr(recordDate) >= weekStartStr
      })
    }
    
    if (filterState.value.time.thisMonth) {
      timeFilters.push(record => {
        const recordDate = getRecordDate(record)
        return getDateStr(recordDate) >= monthStartStr
      })
    }
    
    if (filterState.value.time.specificDate && filterState.value.time.specificDateValue) {
      const targetStr = getDateStr(filterState.value.time.specificDateValue)
      timeFilters.push(record => {
        const recordDate = getRecordDate(record)
        return getDateStr(recordDate) === targetStr
      })
    }
    
    if (filterState.value.time.dateRange && filterState.value.time.startDate && filterState.value.time.endDate) {
      const startStr = getDateStr(filterState.value.time.startDate)
      const endStr = getDateStr(filterState.value.time.endDate)
      timeFilters.push(record => {
        const recordDate = getRecordDate(record)
        const recordStr = getDateStr(recordDate)
        return recordStr >= startStr && recordStr <= endStr
      })
    }
    
    if (timeFilters.length > 0) {
      records = records.filter(record => timeFilters.some(filter => filter(record)))
    } else {
      return []
    }
  }
  
  records.sort((a, b) => {
    const dateA = getRecordDate(a).getTime()
    const dateB = getRecordDate(b).getTime()
    return filterState.value.sort.order === 'asc' ? dateA - dateB : dateB - dateA
  })
  
  return records
})

const toggleFilterPanel = () => {
  showFilterPanel.value = !showFilterPanel.value
}

const clearAllFilters = () => {
  filterState.value = {
    category: {
      all: false,
      all: false,
      food: false,
      exercise: false,
      sleep: false,
      weight: false,
      mood: false,
      analysis: false
    },
    time: {
      all: false,
      today: false,
      yesterday: false,
      thisWeek: false,
      thisMonth: false,
      specificDate: false,
      specificDateValue: '',
      dateRange: false,
      startDate: '',
      endDate: ''
    },
    sort: {
      order: 'desc'
    }
  }
}

const selectAllFilters = () => {
  filterState.value = {
    category: {
      all: true,
      all: true,
      food: true,
      exercise: true,
      sleep: true,
      weight: true,
      mood: true,
      analysis: true
    },
    time: {
      all: true,
      today: true,
      yesterday: true,
      thisWeek: true,
      thisMonth: true,
      specificDate: false,
      specificDateValue: '',
      dateRange: false,
      startDate: '',
      endDate: ''
    },
    sort: {
      order: 'desc'
    }
  }
}

const applyFilters = () => {
  showFilterPanel.value = false
}

const handleAllChange = (filterType) => {
  if (filterState.value[filterType].all) {
    Object.keys(filterState.value[filterType]).forEach(key => {
      if (key !== 'all') {
        if (filterType === 'time' && (key === 'specificDate' || key === 'dateRange' || key === 'specificDateValue' || key === 'startDate' || key === 'endDate')) {
        } else {
          filterState.value[filterType][key] = true
        }
      }
    })
  } else {
    Object.keys(filterState.value[filterType]).forEach(key => {
      if (key !== 'all') {
        filterState.value[filterType][key] = false
      }
    })
  }
}

const handleOptionChange = (filterType) => {
  if (filterType === 'time') {
    if (filterState.value.time.specificDate) {
      filterState.value.time.dateRange = false
      Object.keys(filterState.value.time).forEach(key => {
        if (key !== 'all' && key !== 'specificDate' && key !== 'specificDateValue') {
          filterState.value.time[key] = false
        }
      })
    } else if (filterState.value.time.dateRange) {
      filterState.value.time.specificDate = false
      Object.keys(filterState.value.time).forEach(key => {
        if (key !== 'all' && key !== 'dateRange' && key !== 'startDate' && key !== 'endDate') {
          filterState.value.time[key] = false
        }
      })
    }
  }
  
  let allOtherSelected = true
  Object.keys(filterState.value[filterType]).forEach(key => {
    if (filterType === 'time' && (key === 'specificDate' || key === 'dateRange' || key === 'specificDateValue' || key === 'startDate' || key === 'endDate')) {
    } else if (key !== 'all' && !filterState.value[filterType][key]) {
      allOtherSelected = false
    }
  })
  
  filterState.value[filterType].all = allOtherSelected
}

const showToast = (msg, type = 'success') => {
  message.value = msg
  messageType.value = type
  showMessage.value = true
  setTimeout(() => {
    showMessage.value = false
  }, 3000)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return ''
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}月${day}日`
}

const collectFavorites = (records, type) => {
  const result = []
  if (!Array.isArray(records)) return result

  records.forEach(record => {
    const isFavorited = record.favorite === true || record.favorited === true
    if (!isFavorited) return

    let title = ''
    let desc = ''
    let date = ''

    if (type === 'food') {
      title = record.mealType || '饮食记录'
      desc = record.calories ? `${record.calories} 大卡` : ''
      if (record.foodItems && record.foodItems.length > 0) {
        const names = record.foodItems.map(f => f.name).filter(Boolean)
        if (names.length > 0) desc = names.join('、') + (desc ? ' | ' + desc : '')
      }
      date = record.recordTime || record.recordDate || ''
    } else if (type === 'exercise') {
      title = record.workoutName || record.recordName || '运动记录'
      desc = record.caloriesBurned ? `消耗 ${record.caloriesBurned} 大卡` : ''
      date = record.recordTime || record.recordDate || ''
    } else if (type === 'sleep') {
      title = '睡眠记录'
      const duration = record.duration || record.sleepDuration
      const quality = record.sleepQuality || record.quality
      desc = [duration ? `${duration}小时` : '', quality ? `质量: ${quality}` : ''].filter(Boolean).join(' | ')
      date = record.wakeTime || record.sleepTime || ''
    } else if (type === 'weight') {
      title = '体重记录'
      desc = record.weight ? `${record.weight} kg` : ''
      date = record.recordDate || ''
    } else if (type === 'mood') {
      title = '情绪记录'
      desc = record.mood || ''
      date = record.recordTime || record.recordDate || ''
    } else if (type === 'analysis') {
      title = '健康分析报告'
      desc = record.healthLevel || ''
      date = record.createdAt || record.analysisDate || ''
    }

    result.push({
      ...record,
      _key: `${type}-${record.id}`,
      _type: type,
      _title: title,
      _desc: desc,
      _date: formatDate(date)
    })
  })

  return result
}

const fetchFavorites = async () => {
  loading.value = true
  try {
    const username = localStorage.getItem('username')
    if (!username) return

    const [foodRecords, exerciseRecords, sleepRecords, weightRecords, moodRecords, analysisRecords] = await Promise.all([
      healthService.food.getRecords(username, { page: 0, size: 200 }).catch(() => []),
      healthService.exercise.getRecords(username, { page: 0, size: 200 }).catch(() => []),
      healthService.sleep.getRecords(username, { page: 0, size: 200 }).catch(() => []),
      healthService.weight.getRecords(username, { page: 0, size: 200 }).catch(() => []),
      healthService.mood.getRecords(username, { page: 0, size: 200 }).catch(() => []),
      healthService.aiAnalysis.getRecords(username).catch(() => [])
    ])

    allFavoriteRecords.value = [
      ...collectFavorites(foodRecords, 'food'),
      ...collectFavorites(exerciseRecords, 'exercise'),
      ...collectFavorites(sleepRecords, 'sleep'),
      ...collectFavorites(weightRecords, 'weight'),
      ...collectFavorites(moodRecords, 'mood'),
      ...collectFavorites(analysisRecords, 'analysis')
    ]
  } catch (err) {
    console.error('获取收藏记录失败:', err)
  } finally {
    loading.value = false
  }
}

const unfavoriteRecord = async (record) => {
  try {
    const type = record._type
    const id = record.id
    let service

    switch (type) {
      case 'food':
        service = healthService.food
        break
      case 'exercise':
        service = healthService.exercise
        break
      case 'sleep':
        service = healthService.sleep
        break
      case 'weight':
        service = healthService.weight
        break
      case 'mood':
        service = healthService.mood
        break
      case 'analysis':
        service = healthService.aiAnalysis
        break
      default:
        return
    }

    await service.toggleFavorite(id, false)
    allFavoriteRecords.value = allFavoriteRecords.value.filter(r => r._key !== record._key)
    showToast('已取消收藏')
  } catch (err) {
    console.error('取消收藏失败:', err)
    showToast('操作失败，请稍后重试', 'error')
  }
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.record-list__filter-panel {
  background-color: var(--bg-primary);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-lg);
  margin-bottom: 24px;
  padding: 20px;
  box-shadow: var(--shadow-sm);
  animation: fadeIn 0.3s ease-out;
}

.record-list__filter-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.record-list__filter-panel-header h4 {
  margin: 0;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}

.record-list__filter-panel-actions {
  display: flex;
  gap: 10px;
}

.record-list__filter-panel-clear-btn,
.record-list__filter-panel-select-all-btn {
  padding: 10px 24px;
  border: none;
  border-radius: var(--border-radius-lg);
  background: linear-gradient(135deg, var(--theme-color), var(--theme-dark));
  color: white;
  cursor: pointer;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-sm);
}

.record-list__filter-panel-clear-btn:hover,
.record-list__filter-panel-select-all-btn:hover {
  background: linear-gradient(135deg, var(--theme-dark), var(--theme-color));
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.record-list__filter-panel-content {
  margin-bottom: 20px;
}

.record-list__filter-group {
  margin-bottom: 20px;
  padding: 16px;
  background-color: var(--bg-tertiary);
  border-radius: var(--border-radius-md);
  border-left: 3px solid var(--theme-color);
}

.record-list__filter-group:last-child {
  margin-bottom: 0;
}

.record-list__filter-group-label {
  display: block;
  margin-bottom: 12px;
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  font-size: var(--font-size-sm);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.record-list__filter-group-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.record-list__filter-group-option {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  padding: 6px 12px;
  border-radius: var(--border-radius-md);
  transition: var(--transition);
}

.record-list__filter-group-option:hover {
  background-color: var(--background-secondary);
  color: var(--text-primary);
}

.record-list__filter-group-option input[type="checkbox"],
.record-list__filter-group-option input[type="radio"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.record-list__filter-group-option--date,
.record-list__filter-group-option--daterange {
  width: 100%;
  gap: 8px;
}

.record-list__filter-date-input {
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-md);
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  background: var(--bg-card);
  cursor: pointer;
  transition: var(--transition);
}

.record-list__filter-date-input:hover {
  border-color: var(--theme-color);
}

.record-list__filter-date-input:focus {
  outline: none;
  border-color: var(--theme-color);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.record-list__filter-date-separator {
  color: var(--text-muted);
}

.record-list__filter-panel-footer {
  display: flex;
  justify-content: flex-end;
}

.record-list__filter-panel-apply-btn {
  padding: 10px 24px;
  border: none;
  border-radius: var(--border-radius-lg);
  background: linear-gradient(135deg, var(--theme-color), var(--theme-dark));
  color: white;
  cursor: pointer;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-sm);
}

.record-list__filter-panel-apply-btn:hover {
  background: linear-gradient(135deg, var(--theme-dark), var(--theme-color));
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.record__section-content {
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.record__section-content > .dashboard__loading-container {
  flex: 1;
}

.favorites__empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: var(--text-secondary, #999);
}

.favorites__empty svg {
  margin-bottom: 16px;
  color: var(--border-color, #ddd);
}

.favorites__empty p {
  font-size: 16px;
  margin-bottom: 8px;
}

.favorites__empty-hint {
  font-size: 13px;
  color: var(--text-muted, #bbb);
}

.favorites__list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

/* 卡片基础样式 */
.favorites__card {
  position: relative;
  display: flex;
  align-items: stretch;
  background: var(--bg-card, #fff);
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
}

.favorites__card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
}

/* 卡片左侧装饰条 */
.favorites__card-accent {
  width: 4px;
  flex-shrink: 0;
}

.favorites__card-accent--food {
  background: linear-gradient(180deg, #f59e0b, #fbbf24);
}

.favorites__card-accent--exercise {
  background: linear-gradient(180deg, #10b981, #34d399);
}

.favorites__card-accent--sleep {
  background: linear-gradient(180deg, #6366f1, #818cf8);
}

.favorites__card-accent--weight {
  background: linear-gradient(180deg, #ec4899, #f472b6);
}

.favorites__card-accent--mood {
  background: linear-gradient(180deg, #8b5cf6, #a78bfa);
}

.favorites__card-accent--analysis {
  background: linear-gradient(180deg, #06b6d4, #22d3ee);
}

/* 卡片图标区域 */
.favorites__card-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  flex-shrink: 0;
  padding: 20px 12px;
}

.favorites__card-icon-wrapper--food {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(251, 191, 36, 0.05));
}

.favorites__card-icon-wrapper--exercise {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1), rgba(52, 211, 153, 0.05));
}

.favorites__card-icon-wrapper--sleep {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.1), rgba(129, 140, 248, 0.05));
}

.favorites__card-icon-wrapper--weight {
  background: linear-gradient(135deg, rgba(236, 72, 153, 0.1), rgba(244, 114, 182, 0.05));
}

.favorites__card-icon-wrapper--mood {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.1), rgba(167, 139, 250, 0.05));
}

.favorites__card-icon-wrapper--analysis {
  background: linear-gradient(135deg, rgba(6, 182, 212, 0.1), rgba(34, 211, 238, 0.05));
}

.favorites__card-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--bg-card, #fff);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.favorites__card-icon-wrapper--food .favorites__card-icon svg { color: #f59e0b; }
.favorites__card-icon-wrapper--exercise .favorites__card-icon svg { color: #10b981; }
.favorites__card-icon-wrapper--sleep .favorites__card-icon svg { color: #6366f1; }
.favorites__card-icon-wrapper--weight .favorites__card-icon svg { color: #ec4899; }
.favorites__card-icon-wrapper--mood .favorites__card-icon svg { color: #8b5cf6; }
.favorites__card-icon-wrapper--analysis .favorites__card-icon svg { color: #06b6d4; }

/* 卡片内容区域 */
.favorites__card-content {
  flex: 1;
  min-width: 0;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
}

.favorites__card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.favorites__card-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.favorites__card-badge--food {
  background: linear-gradient(135deg, #f59e0b, #fbbf24);
  color: #fff;
}

.favorites__card-badge--exercise {
  background: linear-gradient(135deg, #10b981, #34d399);
  color: #fff;
}

.favorites__card-badge--sleep {
  background: linear-gradient(135deg, #6366f1, #818cf8);
  color: #fff;
}

.favorites__card-badge--weight {
  background: linear-gradient(135deg, #ec4899, #f472b6);
  color: #fff;
}

.favorites__card-badge--mood {
  background: linear-gradient(135deg, #8b5cf6, #a78bfa);
  color: #fff;
}

.favorites__card-badge--analysis {
  background: linear-gradient(135deg, #06b6d4, #22d3ee);
  color: #fff;
}

.favorites__card-date {
  font-size: 13px;
  color: var(--text-muted, #9ca3af);
  font-weight: 500;
}

.favorites__card-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary, #1f2937);
  margin: 0 0 6px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.favorites__card-desc {
  font-size: 14px;
  color: var(--text-secondary, #6b7280);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
}

/* 卡片操作区域 */
.favorites__card-actions {
  display: flex;
  align-items: center;
  padding: 16px 16px;
  flex-shrink: 0;
}

.favorites__card-unfavorite-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border: none;
  border-radius: 12px;
  background: transparent;
  color: #ef4444;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.favorites__card-unfavorite-btn:hover {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.05));
  transform: scale(1.1);
}

.favorites__card-unfavorite-btn:active {
  transform: scale(0.95);
}

/* 响应式布局 */
@media (max-width: 768px) {
  .favorites__list {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .favorites__card {
    flex-direction: column;
  }
  
  .favorites__card-accent {
    width: 100%;
    height: 4px;
  }
  
  .favorites__card-icon-wrapper {
    width: 100%;
    padding: 24px;
  }
  
  .favorites__card-content {
    padding: 16px 20px 20px;
  }
  
  .favorites__card-actions {
    justify-content: flex-end;
    padding: 0 20px 20px;
  }
}

/* 动画效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.favorites__card {
  animation: fadeInUp 0.4s ease-out backwards;
}

.favorites__list .favorites__card:nth-child(1) { animation-delay: 0.05s; }
.favorites__list .favorites__card:nth-child(2) { animation-delay: 0.1s; }
.favorites__list .favorites__card:nth-child(3) { animation-delay: 0.15s; }
.favorites__list .favorites__card:nth-child(4) { animation-delay: 0.2s; }
.favorites__list .favorites__card:nth-child(5) { animation-delay: 0.25s; }
.favorites__list .favorites__card:nth-child(6) { animation-delay: 0.3s; }
.favorites__list .favorites__card:nth-child(n+7) { animation-delay: 0.35s; }
</style>