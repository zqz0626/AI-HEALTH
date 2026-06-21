<template>
  <Layout title="消息通知">
    <div class="record__content">
      <div class="record__container">
        <!-- 消息提示 -->
        <div v-if="showMessage" class="record__message-toast" :class="messageType">
          {{ message }}
        </div>

        <!-- 消息通知列表 -->
        <div class="record__section">
          <div class="record__section-header">
            <div class="record__section-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
              </svg>
            </div>
            <div class="record__section-header-content">
              <h3 class="record__section-title">消息通知</h3>
              <p class="record__section-hint">共 {{ notifications.length }} 条通知</p>
            </div>
            <div class="record-list__header-actions">
              <div class="notifications__search">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="11" cy="11" r="8"></circle>
                  <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
                </svg>
                <input
                  v-model="searchKeyword"
                  type="text"
                  placeholder="搜索通知标题或内容..."
                  class="notifications__search-input"
                />
                <button
                  v-if="searchKeyword"
                  class="notifications__search-clear"
                  @click="searchKeyword = ''"
                >
                  ×
                </button>
              </div>
              <button
                class="btn-secondary notifications__action-btn"
                @click="markAllAsRead"
                :disabled="!hasUnread || markingAll"
              >
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="20 6 9 17 4 12"></polyline>
                </svg>
                <span>{{ markingAll ? '处理中...' : '全部已读' }}</span>
              </button>
              <button
                class="btn-secondary notifications__action-btn notifications__action-btn--danger"
                @click="deleteAll"
                :disabled="notifications.length === 0 || deletingAll"
              >
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="3 6 5 6 21 6"></polyline>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                </svg>
                <span>{{ deletingAll ? '删除中...' : '一键删除' }}</span>
              </button>
            </div>
          </div>
          <div class="record__section-content">
            <!-- 加载状态 -->
            <div v-if="loading" class="dashboard__loading-container">
              <div class="dashboard__loading-spinner"></div>
              <p>加载通知中...</p>
            </div>

            <!-- 空状态 -->
            <div v-else-if="notifications.length === 0" class="notifications__empty">
              <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
              </svg>
              <p>暂无通知</p>
              <span class="notifications__empty-hint">当有新的健康建议或系统消息时，会在这里显示</span>
            </div>

            <!-- 搜索无结果 -->
            <div v-else-if="searchKeyword.trim() && filteredNotifications.length === 0" class="notifications__empty">
              <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="11" cy="11" r="8"></circle>
                <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
              </svg>
              <p>未找到匹配的通知</p>
              <span class="notifications__empty-hint">换个关键词试试</span>
            </div>

            <!-- 通知列表 -->
            <div v-else-if="notifications.length > 0" class="notifications__list">
              <div
                v-for="notif in filteredNotifications"
                :key="notif.id"
                :class="['notifications__item', { 'notifications__item--unread': !notif.read, 'notifications__item--locked': notif.locked }]"
                @click="handleClick(notif)"
              >
                <div class="notifications__item-icon" :class="'notifications__item-icon--' + (notif.type || 'system')">
                  <svg v-if="notif.type === 'health' || notif.title === '健康建议'" xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
                  </svg>
                  <svg v-else-if="notif.type === 'report' || notif.reportId || notif.title === '分析报告'" xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <line x1="18" y1="20" x2="18" y2="10"></line>
                    <line x1="12" y1="20" x2="12" y2="4"></line>
                    <line x1="6" y1="20" x2="6" y2="14"></line>
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                    <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
                  </svg>
                </div>
                <div class="notifications__item-content">
                  <div class="notifications__item-header">
                    <h4 class="notifications__item-title">
                      {{ notif.title || '系统通知' }}
                      <span v-if="!notif.read" class="notifications__item-badge">未读</span>
                    </h4>
                    <span class="notifications__item-time">{{ formatNotifTime(notif.createdAt || notif.time) }}</span>
                  </div>
                  <p class="notifications__item-body">{{ notif.content || notif.message || notif.body || '' }}</p>
                  <div class="notifications__item-footer">
                    <span v-if="notif.reportId" class="notifications__item-link">查看分析报告 →</span>
                  </div>
                </div>
                <button
                  class="notifications__lock-btn"
                  :class="{ 'notifications__lock-btn--locked': notif.locked, 'notifications__lock-btn--readonly': !notif.read }"
                  @click.stop="notif.read ? toggleLock(notif) : null"
                  :disabled="notif.locking || !notif.read"
                  :title="!notif.read ? '未读通知自动上锁，请先标记已读' : (notif.locked ? '点击解锁' : '点击上锁')"
                >
                  <svg v-if="!notif.locking && notif.locked" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                    <path d="M7 11V7a5 5 0 0 1 9.9-1"></path>
                  </svg>
                  <svg v-else-if="!notif.locking && !notif.locked" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                  </svg>
                  <span v-else class="notifications__lock-spinner"></span>
                </button>
                <button
                  class="notifications__delete-btn"
                  @click.stop="deleteOne(notif)"
                  :disabled="notif.deleting || notif.locked"
                  :title="notif.locked ? '已上锁，无法删除' : '删除通知'"
                >
                  <svg v-if="!notif.deleting" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="3 6 5 6 21 6"></polyline>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                  </svg>
                  <span v-else class="notifications__delete-spinner"></span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 消息详情模态框 -->
    <teleport to="body">
      <div
        v-if="modalVisible"
        class="notifications__modal-overlay"
        @click.self="closeModal"
      >
        <div class="notifications__modal">
          <div class="notifications__modal-header">
            <div class="notifications__modal-icon" :class="'notifications__item-icon--' + (modalNotif.type || 'system')">
              <svg v-if="modalNotif.type === 'health' || modalNotif.title === '健康建议'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
              </svg>
              <svg v-else-if="modalNotif.type === 'report' || modalNotif.reportId || modalNotif.title === '分析报告'" xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="20" x2="18" y2="10"></line>
                <line x1="12" y1="20" x2="12" y2="4"></line>
                <line x1="6" y1="20" x2="6" y2="14"></line>
              </svg>
              <svg v-else xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
              </svg>
            </div>
            <div class="notifications__modal-title-wrap">
              <h3 class="notifications__modal-title">{{ modalNotif.title || '系统通知' }}</h3>
              <span class="notifications__modal-time">{{ formatNotifTime(modalNotif.createdAt || modalNotif.time) }}</span>
            </div>
            <button class="notifications__modal-close" @click="closeModal">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <div class="notifications__modal-body">
            <p>{{ modalNotif.content || modalNotif.message || modalNotif.body || '' }}</p>
          </div>
          <div class="notifications__modal-footer">
                    <button
                      v-if="modalNotif.read"
                      class="notifications__modal-lock"
                      :class="{ 'notifications__modal-lock--locked': modalNotif.locked }"
                      @click="toggleModalLock"
                    >
                      <svg v-if="modalNotif.locked" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                        <path d="M7 11V7a5 5 0 0 1 9.9-1"></path>
                      </svg>
                      <svg v-else xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                        <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                      </svg>
                      {{ modalNotif.locked ? '已上锁，点击解锁' : '未上锁，点击上锁' }}
                    </button>
                    <span v-else class="notifications__modal-lock-hint">
                      <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                        <path d="M7 11V7a5 5 0 0 1 9.9-1"></path>
                      </svg>
                      未读通知已自动上锁
                    </span>
                    <button
                      v-if="modalNotif.reportId"
                      class="btn-primary notifications__modal-primary"
                      @click="goToReport"
                    >
                      查看分析报告
                    </button>
                  </div>
        </div>
      </div>
    </teleport>
  </Layout>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import Layout from '../components/common/Layout.vue'
import healthService from '../services/healthService'

defineOptions({
  name: 'Notifications'
})

const router = useRouter()

const showMessage = ref(false)
const message = ref('')
const messageType = ref('success')
const loading = ref(true)
const notifications = ref([])
const markingAll = ref(false)
const deletingAll = ref(false)
const searchKeyword = ref('')
const modalVisible = ref(false)
const modalNotif = ref({})

const hasUnread = computed(() => {
  return notifications.value.some(n => !n.read)
})

const filteredNotifications = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) return notifications.value
  return notifications.value.filter(n => {
    const title = (n.title || '').toLowerCase()
    const body = (n.content || n.message || n.body || '').toLowerCase()
    return title.includes(keyword) || body.includes(keyword)
  })
})

const showToast = (msg, type = 'success') => {
  message.value = msg
  messageType.value = type
  showMessage.value = true
  setTimeout(() => {
    showMessage.value = false
  }, 3000)
}

const emitNotificationUpdated = () => {
  window.dispatchEvent(new CustomEvent('notification-updated'))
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
  if (diffDays < 30) return `${diffDays}天前`
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hours = String(date.getHours()).padStart(2, '0')
  const mins = String(date.getMinutes()).padStart(2, '0')
  return `${month}月${day}日 ${hours}:${mins}`
}

const fetchNotifications = async () => {
  loading.value = true
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      notifications.value = []
      return
    }
    const result = await healthService.notifications.getNotifications(username)
    const list = Array.isArray(result) ? result : []
    notifications.value = list.map(n => ({
      ...n,
      read: n.read ?? n.isRead ?? false,
      locked: n.locked ?? false
    }))
    emitNotificationUpdated()
  } catch (err) {
    console.error('获取通知失败:', err)
    notifications.value = []
  } finally {
    loading.value = false
  }
}

const handleClick = async (notif) => {
  if (!notif.read) {
    try {
      await healthService.notifications.markAsRead(notif.id)
      notif.read = true
      notif.locked = false // 已读后自动解锁
      emitNotificationUpdated()
    } catch (err) {
      console.error('标记通知已读失败:', err)
    }
  }
  modalNotif.value = notif
  modalVisible.value = true
}

const closeModal = () => {
  modalVisible.value = false
  modalNotif.value = {}
}

const toggleModalLock = async () => {
  await toggleLock(modalNotif.value)
}

const goToReport = () => {
  closeModal()
  router.push('/analysis')
}

const markAllAsRead = async () => {
  markingAll.value = true
  try {
    const username = localStorage.getItem('username')
    if (!username) return
    const targetIds = filteredNotifications.value.filter(n => !n.read).map(n => n.id)
    if (targetIds.length === 0) {
      showToast('没有未读通知')
      return
    }
    // 逐条标记已读
    await Promise.all(targetIds.map(id =>
      healthService.notifications.markAsRead(id)
    ))
    // 更新本地状态
    notifications.value.forEach(n => {
      if (targetIds.includes(n.id)) {
        n.read = true
        n.locked = false
      }
    })
    showToast(`已标记 ${targetIds.length} 条通知为已读`)
    emitNotificationUpdated()
  } catch (err) {
    console.error('标记已读失败:', err)
    showToast('操作失败，请稍后重试', 'error')
  } finally {
    markingAll.value = false
  }
}

const toggleLock = async (notif) => {
  notif.locking = true
  try {
    const username = localStorage.getItem('username')
    if (!username) return
    const newLocked = !notif.locked
    await healthService.notifications.toggleLock(notif.id, username, newLocked)
    notif.locked = newLocked
    showToast(newLocked ? '通知已上锁' : '通知已解锁')
  } catch (err) {
    console.error('切换锁定状态失败:', err)
    showToast('操作失败，请稍后重试', 'error')
  } finally {
    notif.locking = false
  }
}

const deleteOne = async (notif) => {
  if (notif.locked) {
    showToast('通知已上锁，请先解锁后再删除', 'error')
    return
  }
  notif.deleting = true
  try {
    const username = localStorage.getItem('username')
    if (!username) return
    const result = await healthService.notifications.deleteNotification(notif.id, username)
    if (result && result.code === 'LOCKED') {
      showToast('通知已上锁，请先解锁后再删除', 'error')
      return
    }
    notifications.value = notifications.value.filter(n => n.id !== notif.id)
    showToast('通知已删除')
    emitNotificationUpdated()
  } catch (err) {
    console.error('删除通知失败:', err)
    showToast('删除失败，请稍后重试', 'error')
  } finally {
    notif.deleting = false
  }
}

const deleteAll = async () => {
  const scopeLabel = searchKeyword.value.trim() ? '当前筛选结果中' : ''
  const deletable = filteredNotifications.value.filter(n => !n.locked)
  const lockedInScope = filteredNotifications.value.filter(n => n.locked)
  if (deletable.length === 0) {
    const msg = lockedInScope.length > 0
      ? `${scopeLabel}所有通知均已上锁，无法删除`
      : `${scopeLabel}没有可删除的通知`
    showToast(msg, 'error')
    return
  }
  deletingAll.value = true
  try {
    const username = localStorage.getItem('username')
    if (!username) return
    const targetIds = deletable.map(n => n.id)
    // 逐条删除
    await Promise.all(targetIds.map(id =>
      healthService.notifications.deleteNotification(id, username)
    ))
    // 更新本地状态
    notifications.value = notifications.value.filter(n => !targetIds.includes(n.id))
    const skipped = lockedInScope.length
    let msg = `已删除${deletable.length} 条通知`
    if (skipped > 0) msg += `，${skipped} 条上锁通知已保留`
    showToast(msg)
    emitNotificationUpdated()
  } catch (err) {
    console.error('删除通知失败:', err)
    showToast('操作失败，请稍后重试', 'error')
  } finally {
    deletingAll.value = false
  }
}

const handleKeydown = (e) => {
  if (e.key === 'Escape' && modalVisible.value) {
    closeModal()
  }
}

onMounted(() => {
  fetchNotifications()
  document.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
})
</script>

<style scoped>
.record__section-content {
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.notifications__empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: var(--text-secondary, #999);
}

.notifications__empty svg {
  margin-bottom: 16px;
  color: var(--border-color, #ddd);
}

.notifications__empty p {
  font-size: 16px;
  margin-bottom: 8px;
}

.notifications__empty-hint {
  font-size: 13px;
  color: var(--text-muted, #bbb);
}

.notifications__search {
  position: relative;
  display: flex;
  align-items: center;
  width: 260px;
  margin-right: 12px;
}

.notifications__search svg {
  position: absolute;
  left: 12px;
  color: var(--text-muted, #9ca3af);
  pointer-events: none;
}

.notifications__search-input {
  width: 100%;
  height: 36px;
  padding: 0 32px;
  border: 1px solid var(--border-color, #e5e7eb);
  border-radius: 8px;
  font-size: 13px;
  color: var(--text-primary, #333);
  background: var(--bg-card, #fff);
  transition: all 0.2s ease;
}

.notifications__search-input:focus {
  outline: none;
  border-color: var(--theme-color, #6366f1);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.08);
}

.notifications__search-input::placeholder {
  color: var(--text-muted, #bbb);
}

.notifications__search-clear {
  position: absolute;
  right: 8px;
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 50%;
  background: var(--border-color, #e5e7eb);
  color: var(--text-secondary, #666);
  font-size: 14px;
  line-height: 1;
  cursor: pointer;
  transition: all 0.2s ease;
}

.notifications__search-clear:hover {
  background: #d1d5db;
  color: #374151;
}

.notifications__action-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
}

.notifications__action-btn--danger {
  color: #ef4444;
}

.notifications__action-btn--danger:hover:not(:disabled) {
  background: rgba(239, 68, 68, 0.08);
}

.notifications__list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notifications__item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px 18px;
  background: var(--bg-card, #fff);
  border: 1px solid var(--border-color, #e8e8e8);
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.03);
}

.notifications__item:hover {
  background: var(--bg-page, #fafafa);
  border-color: var(--theme-color, #6366f1);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.08);
  transform: translateY(-1px);
}

.notifications__item--unread {
  background: rgba(99, 102, 241, 0.04);
  border-color: rgba(99, 102, 241, 0.2);
}

.notifications__item--unread .notifications__item-title {
  color: var(--text-primary, #1f2937);
}

.notifications__item--locked {
  border-left: 3px solid #f59e0b;
}

[data-theme="night"] .notifications__item {
  background: linear-gradient(135deg, #252525 0%, #1e1e1e 100%);
  border-color: #404040;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.25);
}

[data-theme="night"] .notifications__item:hover {
  background: linear-gradient(135deg, #2a2a2a 0%, #222222 100%);
  border-color: rgba(var(--theme-color-rgb), 0.5);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
}

[data-theme="night"] .notifications__item--unread {
  background: linear-gradient(135deg, rgba(var(--theme-color-rgb), 0.12) 0%, #252525 100%);
  border-color: rgba(var(--theme-color-rgb), 0.3);
}

[data-theme="night"] .notifications__item--unread .notifications__item-title {
  color: #f0f0f0;
}

[data-theme="night"] .notifications__item-title {
  color: #e0e0e0;
}

[data-theme="night"] .notifications__item-time {
  color: #888888;
}

.notifications__item-icon {
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: #fff;
}

.notifications__item-icon--system {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
}

.notifications__item-icon--health {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
}

.notifications__item-icon--report {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
}

.notifications__item-content {
  flex: 1;
  min-width: 0;
}

.notifications__item-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 6px;
}

.notifications__item-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary, #333);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.notifications__item-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  padding: 3px 9px;
  border-radius: 20px;
  background: linear-gradient(135deg, rgba(var(--theme-color-rgb), 0.15), rgba(var(--theme-color-rgb), 0.08));
  color: var(--theme-color, #6366f1);
  font-weight: 600;
  border: 1px solid rgba(var(--theme-color-rgb), 0.2);
  box-shadow: 0 1px 3px rgba(var(--theme-color-rgb), 0.1);
  vertical-align: middle;
}

.notifications__item-badge::before {
  content: '';
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--theme-color, #6366f1);
  box-shadow: 0 0 4px var(--theme-color, #6366f1);
}

[data-theme="night"] .notifications__item-badge {
  background: linear-gradient(135deg, rgba(var(--theme-color-rgb), 0.18), rgba(var(--theme-color-rgb), 0.08));
  color: rgba(255, 255, 255, 0.92);
  border-color: rgba(var(--theme-color-rgb), 0.35);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.2), inset 0 1px 0 rgba(255, 255, 255, 0.08);
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

[data-theme="night"] .notifications__item-badge::before {
  background: var(--theme-color);
  box-shadow: 0 0 5px var(--theme-color);
}

.notifications__item-time {
  font-size: 12px;
  color: var(--text-muted, #9ca3af);
  flex-shrink: 0;
  margin-top: 2px;
}

.notifications__item-body {
  font-size: 14px;
  color: var(--text-secondary, #666);
  margin: 0 0 8px 0;
  line-height: 1.55;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.notifications__item-footer {
  display: flex;
  align-items: center;
  gap: 12px;
}

.notifications__item-link {
  font-size: 12px;
  color: var(--theme-color, #6366f1);
  font-weight: 500;
}

.notifications__modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
}

.notifications__modal {
  width: 100%;
  max-width: 520px;
  background: var(--bg-card, #fff);
  border-radius: 20px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.25);
  overflow: hidden;
  animation: notifications-modal-in 0.28s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes notifications-modal-in {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.notifications__modal-header {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 22px 22px 16px;
  background: linear-gradient(135deg, rgba(var(--theme-color-rgb), 0.06) 0%, transparent 100%);
  border-bottom: 1px solid var(--border-color, #e8e8e8);
}

.notifications__modal-icon {
  flex-shrink: 0;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  color: #fff;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.notifications__modal-title-wrap {
  flex: 1;
  min-width: 0;
}

.notifications__modal-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary, #1f2937);
  margin: 0 0 5px;
}

.notifications__modal-time {
  font-size: 12px;
  color: var(--text-muted, #9ca3af);
  display: flex;
  align-items: center;
  gap: 6px;
}

.notifications__modal-time::before {
  content: '';
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--text-muted, #9ca3af);
}

.notifications__modal-close {
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: rgba(0, 0, 0, 0.04);
  color: var(--text-muted, #9ca3af);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.notifications__modal-close:hover {
  background: rgba(0, 0, 0, 0.08);
  color: var(--text-primary, #1f2937);
  transform: rotate(90deg);
}

.notifications__modal-body {
  padding: 22px;
  max-height: 50vh;
  overflow-y: auto;
}

.notifications__modal-body p {
  font-size: 15px;
  line-height: 1.85;
  color: var(--text-secondary, #4b5563);
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.notifications__modal-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 14px 22px 22px;
  border-top: 1px solid var(--border-color, #e8e8e8);
}

.notifications__modal-lock {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 10px;
  border: 1px solid var(--border-color, #e8e8e8);
  background: var(--bg-page, #f9fafb);
  color: var(--text-secondary, #4b5563);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.notifications__modal-lock:hover {
  border-color: var(--theme-color, #6366f1);
  color: var(--theme-color, #6366f1);
  background: rgba(var(--theme-color-rgb), 0.06);
}

.notifications__modal-lock--locked {
  color: #f59e0b;
  border-color: rgba(245, 158, 11, 0.4);
  background: rgba(245, 158, 11, 0.08);
}

.notifications__modal-lock--locked:hover {
  color: #f59e0b;
  border-color: #f59e0b;
  background: rgba(245, 158, 11, 0.12);
}

.notifications__modal-primary {
  padding: 10px 20px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
}

.notifications__modal-lock-hint {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 10px;
  background: rgba(245, 158, 11, 0.08);
  color: #f59e0b;
  font-size: 13px;
  font-weight: 500;
}

[data-theme="night"] .notifications__modal-lock-hint {
  background: rgba(245, 158, 11, 0.1);
  color: #fbbf24;
}

[data-theme="night"] .notifications__modal {
  background: linear-gradient(135deg, #252525 0%, #1e1e1e 100%);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.5);
  border: 1px solid #404040;
}

[data-theme="night"] .notifications__modal-header {
  background: linear-gradient(135deg, rgba(var(--theme-color-rgb), 0.1) 0%, transparent 100%);
  border-bottom-color: #404040;
}

[data-theme="night"] .notifications__modal-title {
  color: #f0f0f0;
}

[data-theme="night"] .notifications__modal-time {
  color: #888888;
}

[data-theme="night"] .notifications__modal-time::before {
  background: #888888;
}

[data-theme="night"] .notifications__modal-close {
  background: rgba(255, 255, 255, 0.06);
  color: #888888;
}

[data-theme="night"] .notifications__modal-close:hover {
  background: rgba(255, 255, 255, 0.12);
  color: #f0f0f0;
}

[data-theme="night"] .notifications__modal-body p {
  color: #c0c0c0;
}

[data-theme="night"] .notifications__modal-footer {
  border-top-color: #404040;
}

[data-theme="night"] .notifications__modal-lock {
  background: #252525;
  border-color: #404040;
  color: #b0b0b0;
}

[data-theme="night"] .notifications__modal-lock:hover {
  background: rgba(var(--theme-color-rgb), 0.12);
  border-color: rgba(var(--theme-color-rgb), 0.5);
  color: var(--theme-color);
}

[data-theme="night"] .notifications__modal-lock--locked {
  background: rgba(245, 158, 11, 0.1);
  border-color: rgba(245, 158, 11, 0.4);
  color: #fbbf24;
}

[data-theme="night"] .notifications__modal-lock--locked:hover {
  background: rgba(245, 158, 11, 0.15);
  border-color: #fbbf24;
}

.notifications__lock-btn,
.notifications__delete-btn {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: transparent;
  color: var(--text-muted, #9ca3af);
  border-radius: 8px;
  cursor: pointer;
  opacity: 0;
  transition: all 0.2s ease;
}

.notifications__item:hover .notifications__lock-btn,
.notifications__item:hover .notifications__delete-btn {
  opacity: 1;
}

.notifications__lock-btn:hover {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.notifications__lock-btn--locked {
  opacity: 1;
  color: #f59e0b;
}

.notifications__lock-btn--locked:hover {
  background: rgba(245, 158, 11, 0.15);
  color: #d97706;
}

.notifications__lock-btn--readonly {
  cursor: not-allowed;
  opacity: 0.8;
}

.notifications__lock-btn--readonly:hover {
  background: transparent;
  color: var(--text-muted, #9ca3af);
}

.notifications__lock-btn--readonly.notifications__lock-btn--locked {
  color: #f59e0b;
  opacity: 1;
}

.notifications__delete-btn:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.notifications__delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.notifications__lock-spinner {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(245, 158, 11, 0.2);
  border-top-color: #f59e0b;
  border-radius: 50%;
  animation: notifications-spin 0.8s linear infinite;
}

.notifications__delete-spinner {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(239, 68, 68, 0.2);
  border-top-color: #ef4444;
  border-radius: 50%;
  animation: notifications-spin 0.8s linear infinite;
}

@keyframes notifications-spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 640px) {
  .notifications__lock-btn,
  .notifications__delete-btn {
    opacity: 1;
  }

  .notifications__lock-btn--locked {
    opacity: 1;
  }

  .notifications__item {
    padding: 14px;
  }
}
</style>
