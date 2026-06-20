<template>
  <div class="record-list">
    <div class="record__section-header">
      <div class="record__section-icon">
        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
          <polyline points="14,2 14,8 20,8"></polyline>
          <line x1="16" y1="13" x2="8" y2="13"></line>
          <line x1="16" y1="17" x2="8" y2="17"></line>
          <polyline points="10,9 9,9 8,9"></polyline>
        </svg>
      </div>
      <div class="record__section-header-content">
        <h3 class="record__section-title">饮食记录</h3>
        <p class="record__section-hint">查看和管理您的饮食记录</p>
      </div>
      <div class="record-list__header-actions">
        <button @click="toggleFilterPanel" class="btn-secondary">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"></polygon>
          </svg>
          筛选
        </button>
        <button @click="toggleAllFavorites" class="btn-secondary" :class="{ 'record-list__favorite-btn--favorited': allRecordsFavorited }">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
          </svg>
          {{ pendingFavorite ? '再次点击确认' : '收藏' }}
        </button>
        <button v-if="filteredRecords.length > 0 && !deleteMode" @click="deleteMode = true" class="btn-danger">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="3,6 5,6 21,6"></polyline>
            <path d="M19,6v14a2,2 0 0,1 -2,2H7a2,2 0 0,1 -2,-2V6m3,0V4a2,2 0 0,1 2,-2h4a2,2 0 0,1 2,2v2"></path>
          </svg>
          批量删除
        </button>
        <div v-if="deleteMode" class="record-list__delete-mode-controls">
          <button @click="toggleSelectAll" class="btn-secondary">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
              <polyline points="22 4 12 14.01 9 11.01"></polyline>
            </svg>
            {{ selectedRecords.length === filteredRecords.length ? '取消全选' : '全选' }}
          </button>
          <button v-if="selectedRecords.length > 0" @click="confirmBatchDelete" class="btn-danger">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="3,6 5,6 21,6"></polyline>
              <path d="M19,6v14a2,2 0 0,1 -2,2H7a2,2 0 0,1 -2,-2V6m3,0V4a2,2 0 0,1 2,-2h4a2,2 0 0,1 2,2v2"></path>
            </svg>
            删除
          </button>
          <button @click="cancelBatchDelete" class="btn-secondary">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
            取消
          </button>
        </div>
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
        <!-- 餐别筛选 -->
        <div class="record-list__filter-group">
          <label class="record-list__filter-group-label">餐别</label>
          <div class="record-list__filter-group-options">
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.mealType.all" @change="handleAllChange('mealType')">
              <span>全部</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.mealType.breakfast" @change="handleOptionChange('mealType')">
              <span>早餐</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.mealType.lunch" @change="handleOptionChange('mealType')">
              <span>午餐</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.mealType.dinner" @change="handleOptionChange('mealType')">
              <span>晚餐</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.mealType.snack" @change="handleOptionChange('mealType')">
              <span>加餐</span>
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
            <div class="record-list__filter-group-option" v-if="filterState.time.specificDate">
              <label>具体日期：</label>
              <CustomDatePicker v-model="filterState.time.specificDateValue" date-only />
            </div>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.time.dateRange" @change="handleOptionChange('time')" :disabled="filterState.time.specificDate">
              <span>日期范围</span>
            </label>
            <div class="record-list__filter-group-option" v-if="filterState.time.dateRange">
              <label>开始日期：</label>
              <CustomDatePicker v-model="filterState.time.startDate" date-only />
            </div>
            <div class="record-list__filter-group-option" v-if="filterState.time.dateRange">
              <label>结束日期：</label>
              <CustomDatePicker v-model="filterState.time.endDate" date-only />
            </div>
          </div>
        </div>
        
        <!-- 卡路里筛选 -->
        <div class="record-list__filter-group">
          <label class="record-list__filter-group-label">卡路里</label>
          <div class="record-list__filter-group-options">
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.calories.all" @change="handleAllChange('calories')">
              <span>全部</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.calories.low" @change="handleOptionChange('calories')">
              <span>低卡路里 (< 300)</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.calories.medium" @change="handleOptionChange('calories')">
              <span>中等卡路里 (300-600)</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.calories.high" @change="handleOptionChange('calories')">
              <span>高卡路里 (> 600)</span>
            </label>
          </div>
        </div>
        
        <!-- 备注筛选 -->
        <div class="record-list__filter-group">
          <label class="record-list__filter-group-label">备注</label>
          <div class="record-list__filter-group-options">
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.notes.all" @change="handleAllChange('notes')">
              <span>全部</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.notes.hasData" @change="handleOptionChange('notes')">
              <span>有备注</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.notes.noData" @change="handleOptionChange('notes')">
              <span>无备注</span>
            </label>
          </div>
        </div>
        
        <!-- 收藏筛选 -->
        <div class="record-list__filter-group">
          <label class="record-list__filter-group-label">收藏</label>
          <div class="record-list__filter-group-options">
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.favorite.all" @change="handleAllChange('favorite')">
              <span>全部</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.favorite.favorited" @change="handleOptionChange('favorite')">
              <span>已收藏</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="checkbox" v-model="filterState.favorite.notFavorited" @change="handleOptionChange('favorite')">
              <span>未收藏</span>
            </label>
          </div>
        </div>
        
        <!-- 排序筛选 -->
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
        
        <!-- 列数选择 -->
        <div class="record-list__filter-group">
          <label class="record-list__filter-group-label">列数</label>
          <div class="record-list__filter-group-options">
            <label class="record-list__filter-group-option">
              <input type="radio" v-model="filterState.layout.columns" value="1">
              <span>1列</span>
            </label>
            <label class="record-list__filter-group-option">
              <input type="radio" v-model="filterState.layout.columns" value="2">
              <span>2列</span>
            </label>
          </div>
        </div>
      </div>
      <div class="record-list__filter-panel-footer">
        <button @click="applyFilters" class="record-list__filter-panel-apply-btn">应用筛选</button>
      </div>
    </div>
    <div class="record__section-content">
      <div v-if="paginatedRecords.length > 0" class="record-list__records-grid" :style="{ 'grid-template-columns': `repeat(${filterState.layout.columns}, 1fr)` }" :class="{ 'record-list__records-grid--delete-mode': deleteMode }">
        <div v-for="record in paginatedRecords" :key="record.id" :class="['record-list__record-card', { 'record-list__record-card--delete-mode': deleteMode }]" @click="showRecordDetails(record)">
          <div class="record-list__record-header">
            <h4>{{ record.mealType }}</h4>
            <div class="record-list__record-header-actions">
              <div v-if="deleteMode" class="record-list__record-checkbox" @click.stop>
                <input type="checkbox" :id="`record-${record.id}`" :checked="selectedRecords.includes(record.id)" @change="toggleRecordSelection(record.id)">
              </div>
              <button @click.stop="toggleFavorite(record)" class="record-list__favorite-btn" :class="{ 'record-list__favorite-btn--favorited': record.favorited }">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
                </svg>
              </button>
              <span class="record-list__record-time">{{ formatDate(record.recordTime) }}</span>
              <span class="record-list__record-calories" v-if="record.calories">{{ record.calories }} kcal</span>
              <span class="ai-badge" v-if="record.notes && record.notes.includes('[AI识图]')">AI识图</span>
            </div>
          </div>
          <div class="record-list__record-body">
            <!-- 营养信息 -->
            <div v-if="record.totalCarbs || record.totalProtein || record.totalFat" class="record-list__nutrition-row">
              <span v-if="record.totalCarbs" class="record-list__nutrition-tag record-list__nutrition-carbs">碳水 {{ record.totalCarbs }}g</span>
              <span v-if="record.totalProtein" class="record-list__nutrition-tag record-list__nutrition-protein">蛋白 {{ record.totalProtein }}g</span>
              <span v-if="record.totalFat" class="record-list__nutrition-tag record-list__nutrition-fat">脂肪 {{ record.totalFat }}g</span>
            </div>
            <!-- 食物和量 -->
            <div class="record-list__items-list">
              <div v-for="(item, index) in record.foodItems.filter(item => item.name && item.name.trim())" :key="index" class="record-list__item-tag">
                <span class="record-list__item-name">{{ item.name }}</span>
                <span class="record-list__item-amount" v-if="item.amount">({{ item.amount }})</span>
                <span class="record-list__item-calories" v-if="item.calories">{{ item.calories }} kcal</span>
              </div>
            </div>
            
            <!-- 照片 -->
            <div class="record-list__record-photo" v-if="record.photos && parsePhotos(record.photos).length > 0">
              <div class="record-list__photos-grid">
                <img
                  v-for="(photo, index) in parsePhotos(record.photos)"
                  :key="index"
                  v-lazy="photo"
                  alt="食物照片"
                  class="record-list__item-photo"
                  @click.stop="openImageViewer(photo)"
                >
              </div>
            </div>
            
            <!-- 备注 -->
            <p class="record-list__record-notes" v-if="record.notes">{{ record.notes }}</p>
          </div>
          <div class="record-list__record-footer">
            <button @click.stop="editRecord(record)" class="btn-secondary">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
              </svg>
              <span>编辑</span>
            </button>
            <button @click.stop="deleteRecord(record.id)" class="btn-danger">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="3,6 5,6 21,6"></polyline>
                <path d="M19,6v14a2,2 0 0,1 -2,2H7a2,2 0 0,1 -2,-2V6m3,0V4a2,2 0 0,1 2,-2h4a2,2 0 0,1 2,2v2"></path>
              </svg>
              <span>删除</span>
            </button>
          </div>
        </div>
      </div>
      <div v-else class="record-list__no-records">
        <div class="record-list__no-records-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="2" x2="12" y2="6"></line>
            <line x1="12" y1="18" x2="12" y2="22"></line>
            <line x1="4.93" y1="4.93" x2="7.76" y2="7.76"></line>
            <line x1="16.24" y1="16.24" x2="19.07" y2="19.07"></line>
            <line x1="2" y1="12" x2="6" y2="12"></line>
            <line x1="18" y1="12" x2="22" y2="12"></line>
            <line x1="4.93" y1="19.07" x2="7.76" y2="16.24"></line>
            <line x1="16.24" y1="7.76" x2="19.07" y2="4.93"></line>
          </svg>
        </div>
        <p>{{ isFavoriteFilterActive ? '暂无收藏记录' : '暂无记录' }}</p>
      </div>
      
      <!-- 加载更多按钮 -->
      <div v-if="hasMoreRecords" class="record-list__load-more">
        <button @click="loadMoreRecords" class="btn-secondary">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="6 9 12 15 18 9"></polyline>
          </svg>
          加载更多 (已显示 {{ paginatedRecords.length }} / {{ filteredRecords.length }} 条)
        </button>
      </div>
      
      <!-- 总记录数显示 -->
      <div v-if="filteredRecords.length > 0" class="record-list__total-count">
        <span>共 {{ filteredRecords.length }} 条记录</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { parsePhotos, formatDate } from '../../../utils/commonUtils'
import { saveFilterPreferences, getFilterPreferences } from '../../../utils/userApi'
import CustomDatePicker from '../../common/CustomDatePicker.vue'
import healthService from '../../../services/healthService'

// Props
const props = defineProps({
  records: {
    type: Array,
    default: () => []
  }
})

// Emits
const emit = defineEmits(['showDetails', 'edit', 'delete', 'toggleFavorite', 'openImageViewer', 'show-message'])

// 消息提示
const showToast = (msg, type = 'success') => {
  emit('show-message', msg, type)
}

// 状态
const showFilterPanel = ref(false)
const filterState = ref({
  mealType: {
    all: true,
    breakfast: true,
    lunch: true,
    dinner: true,
    snack: true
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
  calories: {
    all: true,
    low: true,
    medium: true,
    high: true
  },
  notes: {
    all: true,
    hasData: true,
    noData: true
  },
  favorite: {
    all: true,
    favorited: true,
    notFavorited: true
  },
  sort: {
    order: 'desc' // 'asc' for ascending, 'desc' for descending
  },
  layout: {
    columns: '2' // 2 columns by default
  }
})

// 选中的记录ID
const selectedRecords = ref([])
// 批量删除状态
const deleteMode = ref(false)

// 分页相关状态
const displayLimit = ref(20)
const DISPLAY_INCREMENT = 20

// 分页后的记录
const paginatedRecords = computed(() => {
  return filteredRecords.value.slice(0, displayLimit.value)
})

// 是否还有更多记录
const hasMoreRecords = computed(() => {
  return filteredRecords.value.length > displayLimit.value
})

// 加载更多记录
const loadMoreRecords = () => {
  displayLimit.value += DISPLAY_INCREMENT
}

// 重置分页
const resetPagination = () => {
  displayLimit.value = DISPLAY_INCREMENT
}

// 计算属性
// 检查是否激活了收藏筛选
const isFavoriteFilterActive = computed(() => {
  return !filterState.value.favorite.all && 
         filterState.value.favorite.favorited && 
         !filterState.value.favorite.notFavorited
})

// 检查是否所有记录都已收藏
const allRecordsFavorited = computed(() => {
  return props.records.length > 0 && props.records.every(record => record.favorited)
})

// 筛选后的记录
const filteredRecords = computed(() => {
  let filtered = [...props.records]
  
  // 餐别筛选
  if (!filterState.value.mealType.all) {
    const selectedMealTypes = []
    if (filterState.value.mealType.breakfast) selectedMealTypes.push('早餐')
    if (filterState.value.mealType.lunch) selectedMealTypes.push('午餐')
    if (filterState.value.mealType.dinner) selectedMealTypes.push('晚餐')
    if (filterState.value.mealType.snack) selectedMealTypes.push('加餐')
    
    if (selectedMealTypes.length > 0) {
      filtered = filtered.filter(record => selectedMealTypes.includes(record.mealType))
    } else {
      // 如果餐别筛选没有选择任何选项，返回空数组
      return []
    }
  }
  
  // 时间筛选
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
        if (!record.recordTime) return false
        return getDateStr(record.recordTime) === todayStr
      })
    }
    
    if (filterState.value.time.yesterday) {
      timeFilters.push(record => {
        if (!record.recordTime) return false
        return getDateStr(record.recordTime) === yesterdayStr
      })
    }
    
    if (filterState.value.time.thisWeek) {
      timeFilters.push(record => {
        if (!record.recordTime) return false
        return getDateStr(record.recordTime) >= weekStartStr
      })
    }
    
    if (filterState.value.time.thisMonth) {
      timeFilters.push(record => {
        if (!record.recordTime) return false
        return getDateStr(record.recordTime) >= monthStartStr
      })
    }
    
    if (filterState.value.time.specificDate && filterState.value.time.specificDateValue) {
      const targetStr = getDateStr(filterState.value.time.specificDateValue)
      timeFilters.push(record => {
        if (!record.recordTime) return false
        return getDateStr(record.recordTime) === targetStr
      })
    }
    
    if (filterState.value.time.dateRange && filterState.value.time.startDate && filterState.value.time.endDate) {
      const startStr = getDateStr(filterState.value.time.startDate)
      const endStr = getDateStr(filterState.value.time.endDate)
      timeFilters.push(record => {
        if (!record.recordTime) return false
        const recordStr = getDateStr(record.recordTime)
        return recordStr >= startStr && recordStr <= endStr
      })
    }
    
    if (timeFilters.length > 0) {
      filtered = filtered.filter(record => {
        return timeFilters.some(filter => filter(record))
      })
    } else {
      // 如果时间筛选没有选择任何选项，返回空数组
      return []
    }
  }
  
  // 卡路里筛选
  if (!filterState.value.calories.all) {
    const calorieFilters = []
    
    if (filterState.value.calories.low) {
      calorieFilters.push(record => {
        if (!record.calories) return false
        return record.calories < 300
      })
    }
    
    if (filterState.value.calories.medium) {
      calorieFilters.push(record => {
        if (!record.calories) return false
        return record.calories >= 300 && record.calories <= 600
      })
    }
    
    if (filterState.value.calories.high) {
      calorieFilters.push(record => {
        if (!record.calories) return false
        return record.calories > 600
      })
    }
    
    if (calorieFilters.length > 0) {
      filtered = filtered.filter(record => {
        return calorieFilters.some(filter => filter(record))
      })
    } else {
      // 如果卡路里筛选没有选择任何选项，返回空数组
      return []
    }
  }
  
  // 备注筛选
  if (!filterState.value.notes.all) {
    if (filterState.value.notes.hasData) {
      filtered = filtered.filter(record => record.notes && record.notes.trim() !== '')
    } else if (filterState.value.notes.noData) {
      filtered = filtered.filter(record => !record.notes || record.notes.trim() === '')
    } else {
      // 如果备注筛选没有选择任何选项，返回空数组
      return []
    }
  }
  
  // 收藏筛选
  if (!filterState.value.favorite.all) {
    const selectedFavorites = []
    if (filterState.value.favorite.favorited) selectedFavorites.push(true)
    if (filterState.value.favorite.notFavorited) selectedFavorites.push(false)
    
    if (selectedFavorites.length > 0) {
      filtered = filtered.filter(record => {
        // 处理record.favorited为undefined的情况，视为未收藏
        const isFavorited = record.favorited || false
        return selectedFavorites.includes(isFavorited)
      })
    } else {
      // 如果收藏筛选没有选择任何选项，返回空数组
      return []
    }
  }
  
  // 排序
  filtered.sort((a, b) => {
    const dateA = new Date(a.recordTime)
    const dateB = new Date(b.recordTime)
    if (filterState.value.sort.order === 'asc') {
      return dateA - dateB
    } else {
      return dateB - dateA
    }
  })
  
  return filtered
})

// 方法
// 切换筛选面板显示/隐藏
const toggleFilterPanel = () => {
  showFilterPanel.value = !showFilterPanel.value
}

// 清除所有筛选条件
const clearAllFilters = () => {
  filterState.value = {
    mealType: {
      all: false,
      breakfast: false,
      lunch: false,
      dinner: false,
      snack: false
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
    calories: {
      all: false,
      low: false,
      medium: false,
      high: false
    },
    notes: {
      all: false,
      hasData: false,
      noData: false
    },
    favorite: {
      all: false,
      favorited: false,
      notFavorited: false
    },
    sort: {
      order: 'desc' // 'asc' for ascending, 'desc' for descending
    },
    layout: {
      columns: '2' // 2 columns by default
    }
  }
}

// 全选所有筛选条件
const selectAllFilters = () => {
  filterState.value = {
    mealType: {
      all: true,
      breakfast: true,
      lunch: true,
      dinner: true,
      snack: true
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
    calories: {
      all: true,
      low: true,
      medium: true,
      high: true
    },
    notes: {
      all: true,
      hasData: true,
      noData: true
    },
    favorite: {
      all: true,
      favorited: true,
      notFavorited: true
    },
    sort: {
      order: 'desc' // 'asc' for ascending, 'desc' for descending
    },
    layout: {
      columns: '2' // 2 columns by default
    }
  }
}

// 应用筛选
const applyFilters = () => {
  // 显式保存筛选条件
  saveFilterState()
  showFilterPanel.value = false
}

// 处理"全部"选项的变化
const handleAllChange = (filterType) => {
  if (filterState.value[filterType].all) {
    // 当选择"全部"时，选择所有其他选项
    Object.keys(filterState.value[filterType]).forEach(key => {
      if (key !== 'all') {
        // 对于时间筛选，排除具体日期和日期范围选项
        if (filterType === 'time' && (key === 'specificDate' || key === 'dateRange' || key === 'specificDateValue' || key === 'startDate' || key === 'endDate')) {
          // 不选择这些选项
        } else {
          filterState.value[filterType][key] = true
        }
      }
    })
  } else {
    // 当取消选择"全部"时，取消选择所有其他选项
    Object.keys(filterState.value[filterType]).forEach(key => {
      if (key !== 'all') {
        filterState.value[filterType][key] = false
      }
    })
  }
}

// 处理其他选项的变化
const handleOptionChange = (filterType) => {
  // 特殊处理时间筛选，当选择具体日期或日期范围时，取消选择其他时间选项
  if (filterType === 'time') {
    if (filterState.value.time.specificDate) {
      // 当选择具体日期时，取消选择日期范围和其他时间选项
      filterState.value.time.dateRange = false
      Object.keys(filterState.value.time).forEach(key => {
        if (key !== 'all' && key !== 'specificDate' && key !== 'specificDateValue') {
          filterState.value.time[key] = false
        }
      })
    } else if (filterState.value.time.dateRange) {
      // 当选择日期范围时，取消选择具体日期和其他时间选项
      filterState.value.time.specificDate = false
      Object.keys(filterState.value.time).forEach(key => {
        if (key !== 'all' && key !== 'dateRange' && key !== 'startDate' && key !== 'endDate') {
          filterState.value.time[key] = false
        }
      })
    } else if (!filterState.value.time.specificDate && !filterState.value.time.dateRange) {
      // 当取消选择具体日期和日期范围时，保持其他时间选项的状态
    }
  }
  
  // 检查是否所有其他选项都被选中
  let allOtherSelected = true
  Object.keys(filterState.value[filterType]).forEach(key => {
    // 对于时间筛选，排除具体日期和日期范围选项
    if (filterType === 'time' && (key === 'specificDate' || key === 'dateRange' || key === 'specificDateValue' || key === 'startDate' || key === 'endDate')) {
      // 不检查这些选项
    } else if (key !== 'all' && !filterState.value[filterType][key]) {
      allOtherSelected = false
    }
  })
  
  if (allOtherSelected) {
    // 如果所有其他选项都被选中，自动选择"全部"
    filterState.value[filterType].all = true
  } else {
    // 如果有任何一个其他选项未被选中，取消选择"全部"
    filterState.value[filterType].all = false
  }
}

// 切换记录的选择状态
const toggleRecordSelection = (recordId) => {
  const index = selectedRecords.value.indexOf(recordId)
  if (index === -1) {
    selectedRecords.value.push(recordId)
  } else {
    selectedRecords.value.splice(index, 1)
  }
}

// 全选/取消全选所有记录
const toggleSelectAll = () => {
  if (selectedRecords.value.length === filteredRecords.value.length) {
    selectedRecords.value = []
  } else {
    selectedRecords.value = filteredRecords.value.map(record => record.id)
  }
}

// 确认批量删除
const confirmBatchDelete = () => {
  if (selectedRecords.value.length > 0) {
    emit('delete', selectedRecords.value)
    // 自动退出批量删除状态
    cancelBatchDelete()
  }
}

// 取消批量删除
const cancelBatchDelete = () => {
  // 清空选中状态
  selectedRecords.value = []
  // 退出删除模式
  deleteMode.value = false
}

// 显示记录详情
const showRecordDetails = (record) => {
  emit('showDetails', record)
}

// 编辑记录
const editRecord = (record) => {
  emit('edit', record)
}

// 删除记录
const deleteRecord = (id) => {
  // 清空选中记录数组，确保只删除当前记录
  selectedRecords.value = [id]
  emit('delete', [id])
}

// 切换收藏状态
const toggleFavorite = (record) => {
  emit('toggleFavorite', record)
}

// 打开图片查看器
const openImageViewer = (imageUrl) => {
  emit('openImageViewer', imageUrl)
}

// 切换所有记录的收藏状态（双击确认，0.5s内有效）
const pendingFavorite = ref(false)
let lastFavoriteClickTime = 0

const toggleAllFavorites = async () => {
  const now = Date.now()
  
  if (!pendingFavorite.value || now - lastFavoriteClickTime > 500) {
    pendingFavorite.value = true
    lastFavoriteClickTime = now
    const allFavorited = filteredRecords.value.every(record => record.favorited)
    showToast(allFavorited ? '再次点击确认取消全部收藏' : '再次点击确认全部收藏')
    setTimeout(() => { pendingFavorite.value = false }, 500)
    return
  }
  
  pendingFavorite.value = false
  try {
    const allFavorited = filteredRecords.value.every(record => record.favorited)
    const newFavoriteState = !allFavorited
    
    // 先更新本地状态，提供即时反馈
    filteredRecords.value.forEach(record => {
      record.favorited = newFavoriteState
    })
    
    // 为每条记录调用API更新收藏状态
    const updatePromises = filteredRecords.value.map(record => {
      return healthService.food.toggleFavorite(record.id, newFavoriteState)
    })
    
    await Promise.all(updatePromises)
    showToast(newFavoriteState ? '已全部添加收藏' : '已全部取消收藏')
  } catch (error) {
    console.error('更新所有收藏状态失败:', error)
    showToast('操作失败，请稍后重试', 'error')
  }
}

// 保存筛选条件到后端
const saveFilterState = async () => {
  try {
    const username = localStorage.getItem('username')
    if (username) {
      const savedData = await getFilterPreferences(username)
      let filterData = {}
      if (savedData) {
        // 直接使用返回的对象，不需要JSON.parse
        filterData = savedData
      }
      filterData.foodRecord = filterState.value
      await saveFilterPreferences(username, JSON.stringify(filterData))
    } else {
      // User not logged in, cannot save filter preferences
    }
  } catch (error) {
    // 可以在这里添加用户友好的错误提示
  }
}

// 从后端加载筛选条件
const loadFilterState = async () => {
  try {
    const username = localStorage.getItem('username')
    if (username) {
      const savedData = await getFilterPreferences(username)
      if (savedData) {
        try {
          // 直接使用返回的对象，不需要JSON.parse
          if (savedData.foodRecord && typeof savedData.foodRecord === 'object') {
            // 确保日期字段是字符串类型
            const foodRecord = savedData.foodRecord
            if (foodRecord.time) {
              foodRecord.time.specificDateValue = typeof foodRecord.time.specificDateValue === 'string' ? foodRecord.time.specificDateValue : ''
              foodRecord.time.startDate = typeof foodRecord.time.startDate === 'string' ? foodRecord.time.startDate : ''
              foodRecord.time.endDate = typeof foodRecord.time.endDate === 'string' ? foodRecord.time.endDate : ''
            }
            filterState.value = foodRecord
          }
        } catch (parseError) {
          // 解析失败时使用默认筛选条件
        }
      }
    } else {
      // User not logged in, cannot load filter preferences
    }
  } catch (error) {
    // 加载失败时使用默认筛选条件
  }
}

// 监听筛选条件变化并保存
watch(
  () => filterState.value,
  () => {
    saveFilterState()
    resetPagination()
  },
  { deep: true }
)

// 组件挂载时加载筛选条件
onMounted(() => {
  loadFilterState()
})
</script>