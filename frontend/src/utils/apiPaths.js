/**
 * API 路径集中管理
 * 定义所有 API 接口的路径，方便统一管理和维护
 */

const API_BASE = '/api/v1';

const apiPaths = {
  // 用户相关
  user: {
    login: `${API_BASE}/users/login`,
    register: `${API_BASE}/users/register`,
    securityQuestion: `${API_BASE}/users/security-question`,
    resetPassword: `${API_BASE}/users/reset-password`,
    changePassword: `${API_BASE}/users/change-password`,
    info: `${API_BASE}/users/info`,
    update: `${API_BASE}/users/update`,
    updateAvatar: `${API_BASE}/users/update-avatar`,
    updatePhotos: `${API_BASE}/users/update-photos`,
    filterPreferences: `${API_BASE}/users/filter-preferences`,
    delete: `${API_BASE}/users/delete`,
    setSecurityQuestion: `${API_BASE}/users/set-security-question`
  },
  
  // 验证码
  captcha: `${API_BASE}/captcha`,
  
  // 饮食记录
  food: {
    records: `${API_BASE}/food-records`,
    summary: `${API_BASE}/food-record/summary`,
    favorite: (id) => `${API_BASE}/food-records/${id}/favorite`
  },
  
  // 运动记录
  exercise: {
    records: `${API_BASE}/workouts`,
    summary: `${API_BASE}/workout/summary`,
    favorite: (id) => `${API_BASE}/workouts/${id}/favorite`,
    batchDelete: `${API_BASE}/workouts/batch-delete`
  },
  
  // 睡眠记录
  sleep: {
    records: `${API_BASE}/sleep-records`,
    summary: `${API_BASE}/sleep-record/summary`,
    favorite: (id) => `${API_BASE}/sleep-records/${id}/favorite`,
    batchDelete: `${API_BASE}/sleep-records/batch-delete`
  },
  
  // 体重记录
  weight: {
    records: `${API_BASE}/weight-records`,
    summary: `${API_BASE}/weight/summary`,
    favorite: (id) => `${API_BASE}/weight-records/${id}/favorite`,
    batchDelete: `${API_BASE}/weight-records/batch-delete`
  },
  
  // 情绪记录
  mood: {
    records: `${API_BASE}/mood-records`,
    summary: `${API_BASE}/mood/summary`,
    favorite: (id) => `${API_BASE}/mood-records/${id}/favorite`,
    batchDelete: `${API_BASE}/mood-records/batch-delete`
  },

  // AI健康分析
  aiAnalysis: {
    records: `${API_BASE}/ai-analysis`,
    generate: `${API_BASE}/ai-analysis/generate`,
    save: `${API_BASE}/ai-analysis/save`,
    history: `${API_BASE}/ai-analysis/history`,
    favorite: (id) => `${API_BASE}/ai-analysis/${id}/favorite`,
    unfavorited: `${API_BASE}/ai-analysis/unfavorited`,
    favorited: `${API_BASE}/ai-analysis/favorited`,
    record: (id) => `${API_BASE}/ai-analysis/${id}`,
    batchDelete: `${API_BASE}/ai-analysis/batch-delete`
  },
  
  // AI小助手
  aiAssistant: {
    chat: `${API_BASE}/ai-assistant/chat`,
    status: `${API_BASE}/ai-assistant/status`,
    history: `${API_BASE}/ai-assistant/history`
  },

  // AI助手设置
  aiAssistantSettings: `${API_BASE}/users/ai-assistant-settings`,

  // AI助手头像
  aiAssistantAvatar: `${API_BASE}/users/ai-assistant-avatar`,

  // 通知相关
  notifications: {
    list: `${API_BASE}/notifications`,
    unreadCount: `${API_BASE}/notifications/unread-count`,
    markRead: (id) => `${API_BASE}/notifications/${id}/read`,
    markAllRead: `${API_BASE}/notifications/read-all`
  }
};

export default apiPaths;