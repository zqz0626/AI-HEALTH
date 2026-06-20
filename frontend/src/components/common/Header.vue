<template>
  <header class="header">
    <div class="header__left">
      <div class="header__logo">
        <!-- 根据当前路由显示对应的图标 -->
        <svg v-if="currentRoute === '/dashboard'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M12 22c5.523 0 10-4.477 10-10S17.523 2 12 2 2 6.477 2 12s4.477 10 10 10z"></path>
          <path d="M12 6v6l4 2"></path>
        </svg>
        <svg v-else-if="currentRoute === '/food'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M17 8h1a4 4 0 0 1 0 8h-1"></path>
          <path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V8z"></path>
          <line x1="6" y1="2" x2="6" y2="4"></line>
          <line x1="10" y1="2" x2="10" y2="4"></line>
          <line x1="14" y1="2" x2="14" y2="4"></line>
        </svg>
        <svg v-else-if="currentRoute === '/exercise'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
        </svg>
        <svg v-else-if="currentRoute === '/sleep'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M17 18a5 5 0 0 0-10 0"></path>
          <line x1="12" y1="2" x2="12" y2="9"></line>
          <line x1="4.22" y1="10.22" x2="5.64" y2="11.64"></line>
          <line x1="1" y1="18" x2="3" y2="18"></line>
          <line x1="21" y1="18" x2="23" y2="18"></line>
          <line x1="18.36" y1="11.64" x2="19.78" y2="10.22"></line>
          <line x1="23" y1="22" x2="1" y2="22"></line>
          <polyline points="8 6 12 2 16 6"></polyline>
        </svg>
        <svg v-else-if="currentRoute === '/weight'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="5" r="3"></circle>
          <path d="M19 12c-1.5 0-3-1-3-2.5s1.5-2.5 3-2.5 3 1 3 2.5-1.5 2.5-3 2.5z"></path>
          <path d="M5 12c1.5 0 3-1 3-2.5S6.5 7 5 7 2 8 2 9.5 3.5 12 5 12z"></path>
          <path d="M12 22c4.4 0 8-3.6 8-8s-3.6-8-8-8-8 3.6-8 8 3.6 8 8 8z"></path>
        </svg>
        <svg v-else-if="currentRoute === '/mood'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="10"></circle>
          <path d="M8 14s1.5 2 4 2 4-2 4-2"></path>
          <line x1="9" y1="9" x2="9.01" y2="9"></line>
          <line x1="15" y1="9" x2="15.01" y2="9"></line>
        </svg>
        <svg v-else-if="currentRoute === '/analysis'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <line x1="22" y1="12" x2="18" y2="12"></line>
          <line x1="6" y1="12" x2="2" y2="12"></line>
          <rect x="4" y="6" width="16" height="12" rx="2"></rect>
        </svg>
        <svg v-else-if="currentRoute === '/profile'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
          <circle cx="12" cy="7" r="4"></circle>
        </svg>
        <svg v-else-if="currentRoute === '/favorites'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
        </svg>
        <svg v-else-if="currentRoute === '/notifications'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
          <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
        </svg>
        <svg v-else-if="currentRoute === '/settings'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="3"></circle>
          <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path>
        </svg>
        <svg v-else xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
        </svg>
        <h1>{{ title }}</h1>
      </div>
    </div>
    <div class="header__actions">
      <!-- 通知铃铛图标 -->
      <div class="header__notification-wrapper" ref="notificationRef">
        <button class="header__notification-bell" @click="toggleNotificationPanel">
          <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
            <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
          </svg>
          <span v-if="unreadCount > 0" class="header__notification-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
        </button>

        <!-- 通知下拉面板 -->
        <transition name="notif-fade">
          <div v-if="showNotificationPanel" class="header__notification-panel" @click.stop>
            <div class="header__notification-panel-header">
              <h4>通知</h4>
              <div class="header__notification-panel-actions">
                <button class="header__notification-view-all" @click="goToNotifications">查看全部</button>
              </div>
            </div>
            <div class="header__notification-list">
              <div v-if="recentNotifications.length === 0" class="header__notification-empty">
                <p>暂无通知</p>
              </div>
              <div
                v-for="notif in recentNotifications"
                :key="notif.id"
                :class="['header__notification-item', { 'header__notification-item--unread': !notif.read }]"
                @click="handleNotificationClick(notif)"
              >
                <div class="header__notification-dot" v-if="!notif.read"></div>
                <div class="header__notification-content">
                  <p class="header__notification-title">{{ notif.title || '系统通知' }}</p>
                  <p class="header__notification-body">{{ notif.content || notif.message || notif.body || '' }}</p>
                  <span class="header__notification-time">{{ formatNotifTime(notif.createdAt || notif.time) }}</span>
                </div>
              </div>
            </div>
          </div>
        </transition>
      </div>

      <!-- 用户头像 - 点击跳转到个人资料，悬停显示名片 -->
      <div class="header__user-avatar-wrapper" v-if="username" @click="goToProfile" @mouseenter="showCard = true" @mouseleave="showCard = false">
        <div class="header__user-avatar">
          <img v-if="userAvatar" :src="userAvatar" alt="头像" class="header__avatar-img">
          <span v-else class="header__avatar-text">{{ username.charAt(0).toUpperCase() }}</span>
        </div>
        
        <!-- 名片弹窗 -->
        <transition name="card-fade">
          <div v-show="showCard" class="header__user-card" @click.stop>
            <div class="header__user-card-content">
              <div class="header__user-card-avatar">
                <img v-if="userAvatar" :src="userAvatar" alt="头像">
                <span v-else>{{ username.charAt(0).toUpperCase() }}</span>
              </div>
              <div class="header__user-card-info">
                <h4 class="header__user-card-name">{{ username }}</h4>
                <span v-if="userTitle" class="header__user-card-title">{{ userTitle }}</span>
                <span v-else class="header__user-card-title header__user-card-title--empty">暂无头衔</span>
              </div>
            </div>
            <div class="header__user-card-actions">
              <router-link to="/profile" class="header__user-card-btn">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                  <circle cx="12" cy="7" r="4"></circle>
                </svg>
                个人资料
              </router-link>
              <button @click="logout" class="header__user-card-btn header__user-card-btn--logout">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                  <polyline points="16 17 21 12 16 7"></polyline>
                  <line x1="21" y1="12" x2="9" y2="12"></line>
                </svg>
                退出登录
              </button>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../../services/api'
import apiPaths from '../../utils/apiPaths'
import healthService from '../../services/healthService'

const props = defineProps({
  title: {
    type: String,
    default: '健康管理'
  }
})

const router = useRouter()
const route = useRoute()
const username = ref('')
const userAvatar = ref('')
const userTitle = ref('')
const showCard = ref(false)

// 通知相关状态
const unreadCount = ref(0)
const showNotificationPanel = ref(false)
const recentNotifications = ref([])
const notificationRef = ref(null)
let unreadInterval = null

const currentRoute = computed(() => {
  return route.path
})

// 通知相关方法
const toggleNotificationPanel = () => {
  showNotificationPanel.value = !showNotificationPanel.value
  if (showNotificationPanel.value) {
    fetchRecentNotifications()
  }
}

const goToNotifications = () => {
  showNotificationPanel.value = false
  router.push('/notifications')
}

const handleNotificationClick = async (notif) => {
  try {
    if (!notif.read) {
      await healthService.notifications.markAsRead(notif.id)
      notif.read = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      window.dispatchEvent(new CustomEvent('notification-updated'))
    }
    showNotificationPanel.value = false
    if (notif.reportId) {
      router.push('/analysis')
    }
  } catch (err) {
    console.error('标记通知已读失败:', err)
  }
}

const formatNotifTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  if (isNaN(date.getTime())) return ''
  const now = new Date()
  const diffMs = now - date
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMs / 3600000)
  const diffDays = Math.floor(diffMs / 86400000)
  if (diffMins < 1) return '刚刚'
  if (diffMins < 60) return `${diffMins}分钟前`
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays < 7) return `${diffDays}天前`
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}月${day}日`
}

const fetchUnreadCount = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) return
    const result = await healthService.notifications.getUnreadCount(username)
    unreadCount.value = result?.count || result?.unreadCount || 0
  } catch (err) {
    // 静默处理
  }
}

const fetchRecentNotifications = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) return
    const result = await healthService.notifications.getNotifications(username, { limit: 5 })
    recentNotifications.value = Array.isArray(result) ? result.slice(0, 5) : []
  } catch (err) {
    recentNotifications.value = []
  }
}

const handleClickOutside = (event) => {
  if (notificationRef.value && !notificationRef.value.contains(event.target)) {
    showNotificationPanel.value = false
  }
}

const logout = () => {
  // 清空所有用户相关的localStorage数据
  clearUserLocalStorage()
  router.push('/')
}

// 清空所有用户相关的localStorage数据
const clearUserLocalStorage = () => {
  // 用户基本信息
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('email')
  localStorage.removeItem('avatar')
  localStorage.removeItem('title')
  
  // AI助手相关
  localStorage.removeItem('aiAssistantCurrentChat')
  localStorage.removeItem('aiAssistantCurrentChatId')
  localStorage.removeItem('aiAssistantChatUser')
  localStorage.removeItem('aiAssistantName')
  localStorage.removeItem('aiAssistantAvatarType')
  localStorage.removeItem('aiAssistantAvatarUrl')
  localStorage.removeItem('aiAssistantPersonality')
  
  // 健康分析相关
  localStorage.removeItem('aiAnalysis')
  localStorage.removeItem('skipDeleteConfirm')
  localStorage.removeItem('skipDeleteConfirmUsername')
  
  // 主题设置保留（不删除）
  // localStorage.removeItem('theme')
}

const goToProfile = () => {
  router.push('/profile')
}

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const storedUsername = localStorage.getItem('username')
    if (!storedUsername) return
    
    // 先从本地存储获取缓存
    const storedAvatar = localStorage.getItem('avatar')
    const storedTitle = localStorage.getItem('title')
    
    if (storedAvatar) {
      userAvatar.value = storedAvatar
    }
    if (storedTitle) {
      userTitle.value = storedTitle
    }
    
    // 从服务器获取最新数据
    const userData = await api.get(apiPaths.user.info, {
      params: { username: storedUsername }
    })
    
    if (userData) {
      // 更新头像
      if (userData.avatar && userData.avatar.photoData) {
        const avatarUrl = 'data:image/jpeg;base64,' + userData.avatar.photoData
        userAvatar.value = avatarUrl
        localStorage.setItem('avatar', avatarUrl)
      }
      
      // 更新头衔
      if (userData.title) {
        userTitle.value = userData.title
        localStorage.setItem('title', userData.title)
      }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

onMounted(() => {
  // 从本地存储获取用户名
  username.value = localStorage.getItem('username') || ''
  fetchUserInfo()
  fetchUnreadCount()
  
  // 监听localStorage变化，实时更新头像（跨标签页）
  window.addEventListener('storage', handleStorageChange)
  
  // 监听自定义事件，实时更新头像（当前页面）
  window.addEventListener('avatar-updated', handleAvatarUpdated)

  // 监听通知更新事件，实时更新未读数量（当前页面）
  window.addEventListener('notification-updated', handleNotificationUpdated)

  // 点击外部关闭通知面板
  document.addEventListener('click', handleClickOutside)
  
  // 定时刷新未读数量（每 5 秒轮询，确保新通知能及时被发现）
  unreadInterval = setInterval(fetchUnreadCount, 5000)
})

// 处理localStorage变化（跨标签页）
const handleStorageChange = (event) => {
  if (event.key === 'avatar' && event.newValue) {
    userAvatar.value = event.newValue
  }
  if (event.key === 'title' && event.newValue) {
    userTitle.value = event.newValue
  }
}

// 处理头像更新事件（当前页面）
const handleAvatarUpdated = (event) => {
  if (event.detail) {
    userAvatar.value = event.detail
  }
}

// 处理通知更新事件（当前页面）
const handleNotificationUpdated = () => {
  fetchUnreadCount()
  if (showNotificationPanel.value) {
    fetchRecentNotifications()
  }
}

// 组件卸载时移除事件监听器
onUnmounted(() => {
  window.removeEventListener('storage', handleStorageChange)
  window.removeEventListener('avatar-updated', handleAvatarUpdated)
  window.removeEventListener('notification-updated', handleNotificationUpdated)
  document.removeEventListener('click', handleClickOutside)
  if (unreadInterval) {
    clearInterval(unreadInterval)
    unreadInterval = null
  }
})
</script>

<style>
/* 样式已在main.css中统一导入 */
</style>

<style scoped>
.header__notification-wrapper {
  position: relative;
  margin-right: 12px;
}

.header__notification-bell {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--text-secondary, #666);
  cursor: pointer;
  transition: all 0.2s ease;
}

.header__notification-bell:hover {
  background: var(--bg-card, #f5f5f5);
  color: var(--theme-color, #6366f1);
}

.header__notification-badge {
  position: absolute;
  top: 2px;
  right: 2px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  font-weight: 600;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.header__notification-panel {
  position: absolute;
  top: 48px;
  right: 0;
  width: 360px;
  max-height: 480px;
  background: var(--bg-card, #fff);
  border: 1px solid var(--border-color, #e0e0e0);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  z-index: 1000;
  overflow: hidden;
}

.header__notification-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color, #e0e0e0);
}

.header__notification-panel-header h4 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary, #333);
  margin: 0;
}

.header__notification-view-all {
  font-size: 13px;
  color: var(--theme-color, #6366f1);
  background: none;
  border: none;
  cursor: pointer;
  font-weight: 500;
}

.header__notification-view-all:hover {
  text-decoration: underline;
}

.header__notification-list {
  max-height: 380px;
  overflow-y: auto;
}

.header__notification-empty {
  padding: 40px 20px;
  text-align: center;
  color: var(--text-muted, #bbb);
}

.header__notification-empty p {
  font-size: 14px;
  margin: 0;
}

.header__notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 20px;
  cursor: pointer;
  transition: background 0.15s ease;
  border-bottom: 1px solid var(--border-color, #f0f0f0);
}

.header__notification-item:hover {
  background: var(--bg-page, #f9fafb);
}

.header__notification-item--unread {
  background: rgba(99, 102, 241, 0.04);
}

.header__notification-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--theme-color, #6366f1);
  margin-top: 6px;
  flex-shrink: 0;
}

.header__notification-content {
  flex: 1;
  min-width: 0;
}

.header__notification-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary, #333);
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.header__notification-body {
  font-size: 13px;
  color: var(--text-secondary, #666);
  margin: 0 0 4px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
  max-height: 3em;
}

.header__notification-time {
  font-size: 11px;
  color: var(--text-muted, #bbb);
}

.notif-fade-enter-active,
.notif-fade-leave-active {
  transition: all 0.2s ease;
}

.notif-fade-enter-from,
.notif-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* 夜间模式 - 通知下拉面板 */
[data-theme="night"] .header__notification-panel {
  background: linear-gradient(135deg, #252525 0%, #1e1e1e 100%);
  border-color: #404040;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
}

[data-theme="night"] .header__notification-panel-header {
  border-bottom-color: #404040;
}

[data-theme="night"] .header__notification-panel-header h4 {
  color: #f0f0f0;
}

[data-theme="night"] .header__notification-view-all {
  color: var(--theme-color);
}

[data-theme="night"] .header__notification-empty {
  color: #888888;
}

[data-theme="night"] .header__notification-item {
  border-bottom-color: #333333;
}

[data-theme="night"] .header__notification-item:hover {
  background: rgba(255, 255, 255, 0.04);
}

[data-theme="night"] .header__notification-item--unread {
  background: rgba(var(--theme-color-rgb), 0.08);
}

[data-theme="night"] .header__notification-title {
  color: #f0f0f0;
}

[data-theme="night"] .header__notification-body {
  color: #b0b0b0;
}

[data-theme="night"] .header__notification-time {
  color: #888888;
}
</style>
