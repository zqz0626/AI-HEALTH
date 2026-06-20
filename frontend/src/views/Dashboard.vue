<template>
  <Layout title="健康仪表盘">
    <div class="dashboard__content">
      <!-- 欢迎横幅 -->
      <div class="dashboard__welcome-banner">
        <div class="welcome-banner__left">
          <div class="welcome-banner__user">
            <div class="dashboard__user-avatar" @click="navigateTo('/profile')" style="cursor: pointer;">
              <img v-if="userAvatar" :src="userAvatar" alt="用户头像" class="dashboard__avatar-img">
              <svg v-else xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                <circle cx="12" cy="7" r="4"></circle>
              </svg>
            </div>
            <div class="dashboard__user-greeting">
              <h2>欢迎回来，{{ userName }}！</h2>
              <p>{{ greetingText }}</p>
            </div>
          </div>
          <div class="dashboard__left-stats-box">
            <div class="dashboard__exercise-stats-row">
              <div class="dashboard__exercise-stat-item">
                <div class="dashboard__exercise-stat-label">连续运动天数</div>
                <div class="dashboard__exercise-stat-value">{{ consecutiveExerciseDays }}</div>
              </div>
              <div class="dashboard__exercise-stat-divider"></div>
              <div class="dashboard__exercise-stat-item">
                <div class="dashboard__exercise-stat-label">总运动天数</div>
                <div class="dashboard__exercise-stat-value">{{ totalExerciseDays }}</div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="welcome-banner__center">
          <div class="dashboard__stats-constellation">
            <!-- 中央大圆圈 - 总记录 -->
            <div class="dashboard__constellation-center">
              <div class="dashboard__center-stat-value">{{ totalRecords }}</div>
              <div class="dashboard__center-stat-label">总记录</div>
            </div>
            <!-- 旋转容器 - 五个小球绕着大球旋转 -->
            <div class="dashboard__constellation-rotator">
              <div class="dashboard__constellation-ball dashboard__constellation-ball--food" data-label="饮食">
                <span class="dashboard__ball-label">饮食</span>
                <span class="dashboard__ball-count">{{ recordStats.food }}</span>
              </div>
              <div class="dashboard__constellation-ball dashboard__constellation-ball--exercise" data-label="运动">
                <span class="dashboard__ball-label">运动</span>
                <span class="dashboard__ball-count">{{ recordStats.exercise }}</span>
              </div>
              <div class="dashboard__constellation-ball dashboard__constellation-ball--sleep" data-label="睡眠">
                <span class="dashboard__ball-label">睡眠</span>
                <span class="dashboard__ball-count">{{ recordStats.sleep }}</span>
              </div>
              <div class="dashboard__constellation-ball dashboard__constellation-ball--mood" data-label="情绪">
                <span class="dashboard__ball-label">情绪</span>
                <span class="dashboard__ball-count">{{ recordStats.mood }}</span>
              </div>
              <div class="dashboard__constellation-ball dashboard__constellation-ball--weight" data-label="体重">
                <span class="dashboard__ball-label">体重</span>
                <span class="dashboard__ball-count">{{ recordStats.weight }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="welcome-banner__info">
          <div class="dashboard__info-card">
            <div class="dashboard__info-header">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                <line x1="16" y1="2" x2="16" y2="6"></line>
                <line x1="8" y1="2" x2="8" y2="6"></line>
                <line x1="3" y1="10" x2="21" y2="10"></line>
              </svg>
              <span>今天是</span>
            </div>
            <div class="dashboard__info-value">{{ currentDate }}</div>
          </div>
          <div class="dashboard__info-card">
            <div class="dashboard__info-header">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
              </svg>
              <span>上次记录</span>
            </div>
            <div class="dashboard__info-value">{{ lastRecordTime || '暂无记录' }}</div>
          </div>
          <div class="dashboard__info-card">
            <div class="dashboard__info-header">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
              <span>今日记录</span>
            </div>
            <div class="dashboard__info-value">{{ todayRecordCount }} 条</div>
          </div>
        </div>
      </div>

      <!-- 快捷操作卡片 -->
      <div class="dashboard__quick-actions">
        <div class="dashboard__quick-actions-grid">
          <div class="dashboard__quick-action-card" @click="navigateTo('/food')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17 8h1a4 4 0 0 1 0 8h-1"></path>
                <path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V8z"></path>
                <line x1="6" y1="2" x2="6" y2="4"></line>
                <line x1="10" y1="2" x2="10" y2="4"></line>
                <line x1="14" y1="2" x2="14" y2="4"></line>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">记录饮食</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/exercise')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">记录运动</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/sleep')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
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
            <span class="dashboard__quick-action-card-text">记录睡眠</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/mood')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10"></circle>
                <path d="M8 14s1.5 2 4 2 4-2 4-2"></path>
                <line x1="9" y1="9" x2="9.01" y2="9"></line>
                <line x1="15" y1="9" x2="15.01" y2="9"></line>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">记录情绪</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/weight')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="5" r="3"></circle>
                <path d="M19 12c-1.5 0-3-1-3-2.5s1.5-2.5 3-2.5 3 1 3 2.5-1.5 2.5-3 2.5z"></path>
                <path d="M5 12c1.5 0 3-1 3-2.5S6.5 7 5 7 2 8 2 9.5 3.5 12 5 12z"></path>
                <path d="M12 22c4.4 0 8-3.6 8-8s-3.6-8-8-8-8 3.6-8 8 3.6 8 8 8z"></path>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">记录体重</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/analysis')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="22" y1="12" x2="18" y2="12"></line>
                <line x1="6" y1="12" x2="2" y2="12"></line>
                <rect x="4" y="6" width="16" height="12" rx="2"></rect>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">健康分析</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/favorites')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">我的收藏</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/notifications')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">消息通知</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/profile')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                <circle cx="12" cy="7" r="4"></circle>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">个人资料</span>
          </div>
          <div class="dashboard__quick-action-card" @click="navigateTo('/settings')">
            <div class="dashboard__quick-action-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"></path>
                <circle cx="12" cy="12" r="3"></circle>
              </svg>
            </div>
            <span class="dashboard__quick-action-card-text">设置</span>
          </div>
        </div>
      </div>

      <!-- 最近记录 -->
      <div class="dashboard__activity">
        <div class="dashboard__activity-card">
          <div class="dashboard__activity-card-header">
            <div class="dashboard__activity-card-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
            </div>
            <h3 class="dashboard__activity-card-title">最近记录</h3>
          </div>
          <div class="dashboard__activity-card-content">
            <div v-if="loading.records" class="dashboard__loading-container">
              <div class="dashboard__loading-spinner"></div>
              <p>加载记录中...</p>
            </div>
            <div v-else-if="error.records" class="dashboard__error-container">
              <p>{{ error.records }}</p>
              <button class="dashboard__retry-btn" @click="fetchAllData">重试</button>
            </div>
            <div v-else class="dashboard__activity-list">
              <div v-for="activity in activities" :key="activity.id" class="dashboard__activity-item">
                <div class="dashboard__activity-icon" :class="'dashboard__activity-icon--' + activity.type" v-html="activity.icon"></div>
                <div class="dashboard__activity-info">
                  <h4 class="dashboard__activity-name">{{ activity.name }}</h4>
                  <p class="dashboard__activity-details">{{ activity.details }}</p>
                </div>
                <span class="dashboard__activity-time">{{ activity.time }}</span>
              </div>
              <div v-if="activities.length === 0" class="dashboard__activity-empty">
                <p>暂无活动记录</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 健康趋势图表 -->
      <div class="dashboard__trends">
        <div class="dashboard__trends-card">
          <div class="dashboard__trends-header">
            <div class="dashboard__trends-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
              </svg>
            </div>
            <h3 class="dashboard__trends-title">近一周健康趋势</h3>
          </div>
          <div class="dashboard__trends-tabs">
            <button
              v-for="tab in trendTabs"
              :key="tab.value"
              :class="['dashboard__trends-tab', { 'dashboard__trends-tab--active': activeTrendTab === tab.value }]"
              @click="activeTrendTab = tab.value"
            >
              {{ tab.label }}
            </button>
          </div>
          <div class="dashboard__trends-chart-container">
            <div v-if="trendLoading" class="dashboard__loading-container">
              <div class="dashboard__loading-spinner"></div>
              <p>加载图表数据...</p>
            </div>
            <div v-else-if="trendData.length === 0" class="dashboard__activity-empty">
              <p>暂无{{ activeTrendTab === 'weight' ? '体重' : activeTrendTab === 'sleep' ? '睡眠' : '卡路里' }}数据</p>
            </div>
            <HealthCharts
              v-else
              :chartData="trendData"
              :chartType="activeTrendTab"
              :height="'320px'"
            />
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { useRouter } from 'vue-router'
import Layout from '../components/common/Layout.vue'
import HealthCharts from '../components/common/HealthCharts.vue'
import { ref, onMounted, watch } from 'vue'
import { useUserStore } from '../stores/userStore'
import healthService from '../services/healthService'

const router = useRouter()
const userStore = useUserStore()

// 最近记录
const activities = ref([])

// 加载状态
const loading = ref({
  records: true
})

// 错误状态
const error = ref({
  records: ''
})

// 当前日期
const currentDate = ref('')

// 用户信息
const userName = ref('用户')
const userAvatar = ref('')
const greetingText = ref('今天也要保持健康的生活方式哦')
const consecutiveExerciseDays = ref(0)
const totalExerciseDays = ref(0)
const totalRecords = ref(0)
const lastRecordTime = ref('')
const todayRecordCount = ref(0)

// 各类型记录统计
const recordStats = ref({
  food: 0,
  exercise: 0,
  sleep: 0,
  mood: 0,
  weight: 0
})

// 格式化当前日期
const formatDate = () => {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const weekday = weekdays[date.getDay()]
  currentDate.value = `${year}年${month}月${day}日 ${weekday}`
}

// 图标 SVG 字符串
const iconMap = {
  food: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <path d="M17 8h1a4 4 0 0 1 0 8h-1"></path>
      <path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V8z"></path>
      <line x1="6" y1="2" x2="6" y2="4"></line>
      <line x1="10" y1="2" x2="10" y2="4"></line>
      <line x1="14" y1="2" x2="14" y2="4"></line>
    </svg>`,
  exercise: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
    </svg>`,
  sleep: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <path d="M17 18a5 5 0 0 0-10 0"></path>
      <line x1="12" y1="2" x2="12" y2="9"></line>
      <line x1="4.22" y1="10.22" x2="5.64" y2="11.64"></line>
      <line x1="1" y1="18" x2="3" y2="18"></line>
      <line x1="21" y1="18" x2="23" y2="18"></line>
      <line x1="18.36" y1="11.64" x2="19.78" y2="10.22"></line>
      <line x1="23" y1="22" x2="1" y2="22"></line>
      <polyline points="8 6 12 2 16 6"></polyline>
    </svg>`,
  weight: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <circle cx="12" cy="5" r="3"></circle>
      <path d="M19 12c-1.5 0-3-1-3-2.5s1.5-2.5 3-2.5 3 1 3 2.5-1.5 2.5-3 2.5z"></path>
      <path d="M5 12c1.5 0 3-1 3-2.5S6.5 7 5 7 2 8 2 9.5 3.5 12 5 12z"></path>
      <path d="M12 22c4.4 0 8-3.6 8-8s-3.6-8-8-8-8 3.6-8 8 3.6 8 8 8z"></path>
    </svg>`,
  mood: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <circle cx="12" cy="12" r="10"></circle>
      <path d="M8 14s1.5 2 4 2 4-2 4-2"></path>
      <line x1="9" y1="9" x2="9.01" y2="9"></line>
      <line x1="15" y1="9" x2="15.01" y2="9"></line>
    </svg>`,
  analysis: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <line x1="22" y1="12" x2="18" y2="12"></line>
      <line x1="6" y1="12" x2="2" y2="12"></line>
      <rect x="4" y="6" width="16" height="12" rx="2"></rect>
    </svg>`
}

// 格式化时间显示
const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diffMs = now - date
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMs / 3600000)
  const diffDays = Math.floor(diffMs / 86400000)

  if (diffMins < 1) return '刚刚'
  if (diffMins < 60) return `${diffMins}分钟前`
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays === 1) return '昨天'
  if (diffDays < 7) return `${diffDays}天前`
  
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hours = String(date.getHours()).padStart(2, '0')
  const mins = String(date.getMinutes()).padStart(2, '0')
  return `${month}月${day}日 ${hours}:${mins}`
}

// 获取最新记录
const getLatestRecord = (records, dateField) => {
  if (!Array.isArray(records) || records.length === 0) return null
  
  // 按时间倒序排序
  const sortedRecords = records.sort((a, b) => {
    const dateA = a[dateField] ? new Date(a[dateField]).getTime() : 0
    const dateB = b[dateField] ? new Date(b[dateField]).getTime() : 0
    return dateB - dateA
  })
  
  return sortedRecords[0]
}

// 处理睡眠记录日期
const getSleepRecordDate = (wakeTime) => {
  if (!wakeTime) return null
  const wakeDate = new Date(wakeTime)
  const sleepDate = new Date(wakeDate)
  sleepDate.setDate(sleepDate.getDate() - 1)
  return sleepDate
}

// 计算连续天数
const calculateStreak = (records, dateField) => {
  if (!Array.isArray(records) || records.length === 0) return 0
  
  // 提取所有日期（去重）
  const dateSet = new Set()
  records.forEach(r => {
    if (r[dateField]) {
      try {
        const date = new Date(r[dateField])
        if (!isNaN(date.getTime())) {
          // 使用本地日期字符串作为key
          const year = date.getFullYear()
          const month = String(date.getMonth() + 1).padStart(2, '0')
          const day = String(date.getDate()).padStart(2, '0')
          const dateKey = `${year}-${month}-${day}`
          dateSet.add(dateKey)
        }
      } catch (e) {
        console.warn('无效的记录日期:', r[dateField])
      }
    }
  })
  
  const dates = Array.from(dateSet).sort((a, b) => b.localeCompare(a))

  let streak = 0
  
  if (dates.length > 0) {
    const today = new Date()
    const todayKey = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
    
    const yesterday = new Date(today)
    yesterday.setDate(yesterday.getDate() - 1)
    const yesterdayKey = `${yesterday.getFullYear()}-${String(yesterday.getMonth() + 1).padStart(2, '0')}-${String(yesterday.getDate()).padStart(2, '0')}`
    
    // 检查最近的记录是否是今天或昨天
    if (dates[0] === todayKey || dates[0] === yesterdayKey) {
      streak = 1
      
      // 检查之前的日期是否连续
      for (let i = 1; i < dates.length; i++) {
        const currentDate = new Date(dates[i - 1])
        const prevDate = new Date(dates[i])
        
        // 计算相差天数
        const diffTime = currentDate - prevDate
        const diffDays = Math.round(diffTime / (1000 * 60 * 60 * 24))
        
        if (diffDays === 1) {
          streak++
        } else {
          break
        }
      }
    }
  }
  
  return streak
}

// 计算总运动天数（去重日期）
const calculateTotalExerciseDays = (records, dateField) => {
  if (!Array.isArray(records) || records.length === 0) return 0
  
  // 提取所有日期（去重）
  const dateSet = new Set()
  records.forEach(r => {
    if (r[dateField]) {
      try {
        const date = new Date(r[dateField])
        if (!isNaN(date.getTime())) {
          // 使用本地日期字符串作为key
          const year = date.getFullYear()
          const month = String(date.getMonth() + 1).padStart(2, '0')
          const day = String(date.getDate()).padStart(2, '0')
          const dateKey = `${year}-${month}-${day}`
          dateSet.add(dateKey)
        }
      } catch (e) {
        console.warn('无效的记录日期:', r[dateField])
      }
    }
  })
  
  return dateSet.size
}

// 计算今日记录数
const calculateTodayRecords = (allRecords) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return allRecords.filter(r => {
    if (!r.recordDate) return false
    const recordDate = new Date(r.recordDate)
    if (isNaN(recordDate.getTime())) return false
    const recordDay = new Date(recordDate)
    recordDay.setHours(0, 0, 0, 0)
    return recordDay.getTime() === today.getTime()
  }).length
}

// 获取上次记录时间
const getLastRecordTime = (allRecords) => {
  if (allRecords.length === 0) return ''
  
  // 收集所有有效的日期
  const validDates = []
  
  allRecords.forEach((record) => {
    let dateStr = null
    
    // 睡眠记录只使用起床时间
    if (record.recordType === 'sleep') {
      dateStr = record.wakeTime
    }
    // 体重记录使用recordDate
    else if (record.recordType === 'weight') {
      dateStr = record.recordDate
    }
    // 其他记录使用recordTime
    else if (record.recordTime) {
      dateStr = record.recordTime
    } else if (record.recordDate) {
      dateStr = record.recordDate
    }
    
    if (dateStr) {
      const date = new Date(dateStr)
      if (!isNaN(date.getTime())) {
        validDates.push(date)
      }
    }
  })
  
  if (validDates.length === 0) return ''
  
  // 按日期降序排序
  validDates.sort((a, b) => b - a)
  
  const lastDate = validDates[0]
  const now = new Date()
  
  // 计算时间差
  const diffMs = now - lastDate
  const diffMins = Math.floor(diffMs / (1000 * 60))
  const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))

  if (diffMins < 1) {
    return '刚刚'
  } else if (diffMins < 60) {
    return `${diffMins}分钟前`
  } else if (diffHours < 24) {
    return `${diffHours}小时前`
  } else if (diffDays < 30) {
    return `${diffDays}天前`
  } else {
    const month = lastDate.getMonth() + 1
    const day = lastDate.getDate()
    return `${month}月${day}日`
  }
}



// 健康趋势图表相关
const trendTabs = [
  { label: '体重', value: 'weight' },
  { label: '睡眠', value: 'sleep' },
  { label: '卡路里', value: 'calorie' }
]
const activeTrendTab = ref('weight')
const trendData = ref([])
const trendLoading = ref(false)

const fetchTrendData = async () => {
  trendLoading.value = true
  try {
    const username = localStorage.getItem('username')
    if (!username) return

    const now = new Date()
    const endDate = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59, 59)
    const startDate = new Date(now)
    startDate.setDate(startDate.getDate() - 6)
    startDate.setHours(0, 0, 0, 0)

    const formatDateForApi = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day}T${hours}:${minutes}`
    }

    const startStr = formatDateForApi(startDate)
    const endStr = formatDateForApi(endDate)

    if (activeTrendTab.value === 'weight') {
      const weightSummary = await healthService.weight.getSummary(username, startStr, endStr)
      const chartData = []
      if (weightSummary && weightSummary.dailyRecords) {
        weightSummary.dailyRecords.forEach(day => {
          if (day.records && day.records.length > 0) {
            const avgWeight = day.records.reduce((sum, r) => sum + parseFloat(r.weight || 0), 0) / day.records.length
            chartData.push({ date: day.date, weight: parseFloat(avgWeight.toFixed(1)) })
          }
        })
      }
      trendData.value = chartData
    } else if (activeTrendTab.value === 'sleep') {
      const sleepSummary = await healthService.sleep.getSummary(username, startStr, endStr)
      const chartData = []
      const qualityMap = {
        '优秀': 5,
        '良好': 4,
        '一般': 3,
        '较差': 2,
        '差': 1,
        '很差': 0,
        'excellent': 5,
        'good': 4,
        'normal': 3,
        'poor': 2,
        'bad': 1,
        'very_bad': 0
      }
      console.log('睡眠数据:', sleepSummary)
      if (sleepSummary && sleepSummary.dailyRecords && Array.isArray(sleepSummary.dailyRecords)) {
        sleepSummary.dailyRecords.forEach(day => {
          if (day && day.sleeps && Array.isArray(day.sleeps) && day.sleeps.length > 0) {
            day.sleeps.forEach(s => {
              if (s) {
                const qualityStr = s.sleepQuality || s.quality || '一般'
                let qualityNum = 3
                if (qualityMap[qualityStr] !== undefined) {
                  qualityNum = qualityMap[qualityStr]
                } else if (qualityMap[qualityStr.toLowerCase()] !== undefined) {
                  qualityNum = qualityMap[qualityStr.toLowerCase()]
                } else {
                  const parsed = parseInt(qualityStr)
                  if (!isNaN(parsed) && parsed >= 0 && parsed <= 5) {
                    qualityNum = parsed
                  }
                }
                
                const durationStr = s.duration || '0'
                const durationNum = parseFloat(durationStr.replace(/[^\d.]/g, '')) || 0
                
                chartData.push({
                  date: day.date,
                  duration: parseFloat(durationNum.toFixed(1)),
                  quality: qualityNum
                })
              }
            })
          }
        })
      }
      console.log('处理后的图表数据:', chartData)
      trendData.value = chartData
    } else if (activeTrendTab.value === 'calorie') {
      const foodSummary = await healthService.food.getSummary(username, startStr, endStr)
      const exerciseSummary = await healthService.exercise.getSummary(username, startStr, endStr)
      const dateMap = {}

      if (foodSummary && foodSummary.dailyRecords) {
        foodSummary.dailyRecords.forEach(day => {
          if (!dateMap[day.date]) dateMap[day.date] = { date: day.date, caloriesIn: 0, caloriesOut: 0 }
          dateMap[day.date].caloriesIn = parseFloat((day.totalCalories || 0).toFixed(1))
        })
      }
      if (exerciseSummary && exerciseSummary.dailyRecords) {
        exerciseSummary.dailyRecords.forEach(day => {
          if (!dateMap[day.date]) dateMap[day.date] = { date: day.date, caloriesIn: 0, caloriesOut: 0 }
          dateMap[day.date].caloriesOut = parseFloat((day.totalCalories || 0).toFixed(1))
        })
      }

      trendData.value = Object.values(dateMap).sort((a, b) => a.date.localeCompare(b.date))
    }
  } catch (err) {
    console.error('获取趋势数据失败:', err)
    trendData.value = []
  } finally {
    trendLoading.value = false
  }
}

watch(activeTrendTab, () => {
  fetchTrendData()
})

// 获取所有数据（合并fetchRecords和fetchUserStats，减少重复API请求）
const fetchAllData = async () => {
  loading.value.records = true
  error.value.records = ''

  try {
    // 从Pinia store获取用户信息
    if (!userStore.user) {
      await userStore.getUserInfo()
    }

    const userInfo = userStore.user || {}
    userName.value = userInfo.username || userInfo.nickname || '健康达人'
    
    // 处理头像数据 - 后端返回的是 avatar 对象，包含 photoData (Base64)
    if (userInfo.avatar && userInfo.avatar.photoData) {
      // 如果 photoData 已经包含 data:image 前缀，直接使用
      if (userInfo.avatar.photoData.startsWith('data:image')) {
        userAvatar.value = userInfo.avatar.photoData
      } else {
        // 否则添加 Base64 图片前缀
        const contentType = userInfo.avatar.contentType || 'image/jpeg'
        userAvatar.value = `data:${contentType};base64,${userInfo.avatar.photoData}`
      }
    } else {
      userAvatar.value = ''
    }

    // 获取问候语
    const hour = new Date().getHours()
    if (hour < 6) {
      greetingText.value = '夜深了，注意休息哦'
    } else if (hour < 12) {
      greetingText.value = '早上好，开启元气满满的一天'
    } else if (hour < 18) {
      greetingText.value = '下午好，记得适当休息'
    } else {
      greetingText.value = '晚上好，今天过得怎么样'
    }

    // 从后端API获取各类记录数据
    const username = userStore.username
    if (!username) {
      throw new Error('用户未登录')
    }

    // 尝试从缓存获取数据（增量缓存）
    let foodRecords = []
    let exerciseRecords = []
    let sleepRecords = []
    let weightRecords = []
    let moodRecords = []
    let aiAnalysisRecords = []

    const recordTypes = [
      { key: 'food', service: healthService.food, records: foodRecords },
      { key: 'exercise', service: healthService.exercise, records: exerciseRecords },
      { key: 'sleep', service: healthService.sleep, records: sleepRecords },
      { key: 'weight', service: healthService.weight, records: weightRecords },
      { key: 'mood', service: healthService.mood, records: moodRecords }
    ]

    // 每次都获取所有数据，不使用缓存
    const allPromises = [
      ...recordTypes.map(type =>
        type.service.getRecords(username, { page: 0, size: 50 }).catch(() => [])
      ),
      // 获取AI分析记录
      healthService.aiAnalysis.getRecords(username).catch(() => [])
    ]
    const allData = await Promise.all(allPromises)

    recordTypes.forEach((type, index) => {
      const data = allData[index]
      switch (type.key) {
        case 'food':
          foodRecords = data
          break
        case 'exercise':
          exerciseRecords = data
          break
        case 'sleep':
          sleepRecords = data
          break
        case 'weight':
          weightRecords = data
          break
        case 'mood':
          moodRecords = data
          break
      }
    })
    
    // 获取AI分析记录
    aiAnalysisRecords = allData[allData.length - 1] || []

    // === 处理最近记录 ===
    const activityList = []

    // 处理饮食记录 - 只取最新一条
    const latestFoodRecord = getLatestRecord(foodRecords, 'recordTime')
    if (latestFoodRecord && latestFoodRecord.recordTime) {
      activityList.push({
        id: `food-${latestFoodRecord.id}`,
        type: 'food',
        icon: iconMap.food,
        name: '饮食记录',
        details: latestFoodRecord.calories ? `${latestFoodRecord.calories}大卡` : (latestFoodRecord.notes || ''),
        time: formatTime(latestFoodRecord.recordTime),
        rawDate: new Date(latestFoodRecord.recordTime)
      })
    }

    // 处理运动记录 - 只取最新一条
    const latestExerciseRecord = getLatestRecord(exerciseRecords, 'recordTime')
    if (latestExerciseRecord && latestExerciseRecord.recordTime) {
      let details = ''
      if (latestExerciseRecord.caloriesBurned) {
        details = `${latestExerciseRecord.caloriesBurned}大卡`
      }
      activityList.push({
        id: `exercise-${latestExerciseRecord.id}`,
        type: 'exercise',
        icon: iconMap.exercise,
        name: latestExerciseRecord.workoutName || '运动记录',
        details: details,
        time: formatTime(latestExerciseRecord.recordTime),
        rawDate: new Date(latestExerciseRecord.recordTime)
      })
    }

    // 处理睡眠记录 - 只取最新一条（只用起床时间）
    const latestSleepRecord = getLatestRecord(sleepRecords, 'wakeTime')
    if (latestSleepRecord && latestSleepRecord.wakeTime) {
      const sleepDate = getSleepRecordDate(latestSleepRecord.wakeTime)
      if (sleepDate) {
        activityList.push({
          id: `sleep-${latestSleepRecord.id}`,
          type: 'sleep',
          icon: iconMap.sleep,
          name: '睡眠记录',
          details: latestSleepRecord.sleepDuration ? `${latestSleepRecord.sleepDuration}小时` : (latestSleepRecord.duration ? `${latestSleepRecord.duration}小时` : ''),
          time: formatTime(sleepDate.toISOString()),
          rawDate: sleepDate
        })
      }
    }

    // 处理体重记录 - 只取最新一条
    const latestWeightRecord = getLatestRecord(weightRecords, 'recordDate')
    if (latestWeightRecord && latestWeightRecord.recordDate) {
      activityList.push({
        id: `weight-${latestWeightRecord.id}`,
        type: 'weight',
        icon: iconMap.weight,
        name: '体重记录',
        details: latestWeightRecord.weight ? `${latestWeightRecord.weight}kg` : '',
        time: formatTime(latestWeightRecord.recordDate),
        rawDate: new Date(latestWeightRecord.recordDate)
      })
    }

    // 处理情绪记录 - 只取最新一条
    const latestMoodRecord = getLatestRecord(moodRecords, 'recordTime')
    if (latestMoodRecord && latestMoodRecord.recordTime) {
      activityList.push({
        id: `mood-${latestMoodRecord.id}`,
        type: 'mood',
        icon: iconMap.mood,
        name: '情绪记录',
        details: latestMoodRecord.mood || '',
        time: formatTime(latestMoodRecord.recordTime),
        rawDate: new Date(latestMoodRecord.recordTime)
      })
    }

    // 处理分析记录 - 只取最新一条
    const latestAnalysisRecord = getLatestRecord(aiAnalysisRecords, 'createdAt')
    if (latestAnalysisRecord && latestAnalysisRecord.createdAt) {
      activityList.push({
        id: `analysis-${latestAnalysisRecord.id}`,
        type: 'analysis',
        icon: iconMap.analysis,
        name: '分析记录',
        details: latestAnalysisRecord.healthLevel || '健康评价',
        time: formatTime(latestAnalysisRecord.createdAt),
        rawDate: new Date(latestAnalysisRecord.createdAt)
      })
    }

    // 按侧边导航栏顺序排序：饮食记录、运动记录、睡眠记录、情绪记录、体重记录、分析记录
    const sidebarOrder = ['food', 'exercise', 'sleep', 'mood', 'weight', 'analysis']
    activityList.sort((a, b) => {
      return sidebarOrder.indexOf(a.type) - sidebarOrder.indexOf(b.type)
    })
    activities.value = activityList

    // === 处理统计数据 ===
    // 合并所有记录并添加类型标识（体重记录参与总记录和今日记录）
    const allRecords = []
    
    if (Array.isArray(foodRecords)) {
      foodRecords.forEach(r => allRecords.push({ ...r, recordType: 'food', recordDate: r.recordTime }))
    }
    if (Array.isArray(exerciseRecords)) {
      exerciseRecords.forEach(r => allRecords.push({ ...r, recordType: 'exercise', recordDate: r.recordTime }))
    }
    if (Array.isArray(sleepRecords)) {
      sleepRecords.forEach(r => {
        if (r.wakeTime) {
          const sleepDate = getSleepRecordDate(r.wakeTime)
          allRecords.push({ ...r, recordType: 'sleep', recordDate: sleepDate.toISOString() })
        } else {
          allRecords.push({ ...r, recordType: 'sleep', recordDate: r.wakeTime })
        }
      })
    }
    if (Array.isArray(weightRecords)) {
      weightRecords.forEach(r => allRecords.push({ ...r, recordType: 'weight', recordDate: r.recordDate }))
    }
    if (Array.isArray(moodRecords)) {
      moodRecords.forEach(r => allRecords.push({ ...r, recordType: 'mood', recordDate: r.recordTime }))
    }

    totalRecords.value = allRecords.length

    // 计算各类型记录统计
    recordStats.value = {
      food: Array.isArray(foodRecords) ? foodRecords.length : 0,
      exercise: Array.isArray(exerciseRecords) ? exerciseRecords.length : 0,
      sleep: Array.isArray(sleepRecords) ? sleepRecords.length : 0,
      mood: Array.isArray(moodRecords) ? moodRecords.length : 0,
      weight: Array.isArray(weightRecords) ? weightRecords.length : 0
    }

    // 计算总运动天数（去重日期）
    totalExerciseDays.value = calculateTotalExerciseDays(exerciseRecords, 'recordTime')

    // 计算今日记录数
    todayRecordCount.value = calculateTodayRecords(allRecords)

    // 获取上次记录时间（睡眠记录用起床时间，包括体重记录）
    lastRecordTime.value = getLastRecordTime(allRecords)

    // 计算连续运动天数 - 只统计运动记录
    consecutiveExerciseDays.value = calculateStreak(exerciseRecords, 'recordTime')

    loading.value.records = false
  } catch (err) {
    console.error('获取数据失败:', err)
    error.value.records = '获取数据失败，请重试'
    loading.value.records = false
    activities.value = []
    // 发生错误时使用默认值
    userName.value = '健康达人'
    consecutiveExerciseDays.value = 0
    totalRecords.value = 0
    lastRecordTime.value = ''
    todayRecordCount.value = 0
    greetingText.value = '欢迎使用健康管理系统'
  }
}



// 页面加载时获取数据
onMounted(() => {
  formatDate()
  fetchAllData()
  fetchTrendData()
})

const navigateTo = (path) => {
  router.push(path)
}
</script>