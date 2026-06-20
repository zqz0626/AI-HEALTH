import api from './api'
import apiPaths from '../utils/apiPaths'

const healthService = {
  // 饮食记录
  food: {
    // 获取饮食记录列表
    getRecords: async (username, params) => {
      return api.get(`${apiPaths.food.records}?username=${username}`, { params })
    },

    // 创建饮食记录
    createRecord: async (record) => {
      return api.post(apiPaths.food.records, record)
    },

    // 更新饮食记录
    updateRecord: async (recordId, record) => {
      return api.put(`${apiPaths.food.records}/${recordId}`, record)
    },

    // 删除饮食记录
    deleteRecord: async (recordId) => {
      return api.delete(`${apiPaths.food.records}/${recordId}`)
    },

    // 标记为收藏
    toggleFavorite: async (recordId, favorited) => {
      return api.post(apiPaths.food.favorite(recordId), { favorited })
    },

    // 获取饮食记录总结
    getSummary: async (username, startDate, endDate) => {
      return api.get(apiPaths.food.summary, { params: { username, startDate, endDate } })
    }
  },

  // 运动记录
  exercise: {
    // 获取运动记录列表
    getRecords: async (username, params) => {
      return api.get(`${apiPaths.exercise.records}?username=${username}`, { params })
    },

    // 创建运动记录
    createRecord: async (record) => {
      return api.post(apiPaths.exercise.records, record)
    },

    // 更新运动记录
    updateRecord: async (recordId, record) => {
      return api.put(`${apiPaths.exercise.records}/${recordId}`, record)
    },

    // 删除运动记录
    deleteRecord: async (recordId) => {
      return api.delete(`${apiPaths.exercise.records}/${recordId}`)
    },

    // 获取运动记录总结
    getSummary: async (username, startDate, endDate) => {
      return api.get(apiPaths.exercise.summary, { params: { username, startDate, endDate } })
    },

    // 标记为收藏
    toggleFavorite: async (recordId, favorited) => {
      return api.post(apiPaths.exercise.favorite(recordId), { favorited })
    }
  },

  // 睡眠记录
  sleep: {
    // 获取睡眠记录列表
    getRecords: async (username, params) => {
      return api.get(`${apiPaths.sleep.records}?username=${username}`, { params })
    },

    // 创建睡眠记录
    createRecord: async (record) => {
      return api.post(apiPaths.sleep.records, record)
    },

    // 更新睡眠记录
    updateRecord: async (recordId, record) => {
      return api.put(`${apiPaths.sleep.records}/${recordId}`, record)
    },

    // 删除睡眠记录
    deleteRecord: async (recordId) => {
      return api.delete(`${apiPaths.sleep.records}/${recordId}`)
    },

    // 获取睡眠记录总结
    getSummary: async (username, startDate, endDate) => {
      return api.get(apiPaths.sleep.summary, { params: { username, startDate, endDate } })
    },

    // 标记为收藏
    toggleFavorite: async (recordId, favorited) => {
      return api.post(apiPaths.sleep.favorite(recordId), { favorited })
    }
  },

  // 体重记录
  weight: {
    // 获取体重记录列表
    getRecords: async (username, params) => {
      return api.get(`${apiPaths.weight.records}?username=${username}`, { params })
    },

    // 创建体重记录
    createRecord: async (record) => {
      return api.post(apiPaths.weight.records, record)
    },

    // 更新体重记录
    updateRecord: async (recordId, record) => {
      return api.put(`${apiPaths.weight.records}/${recordId}`, record)
    },

    // 删除体重记录
    deleteRecord: async (recordId) => {
      return api.delete(`${apiPaths.weight.records}/${recordId}`)
    },

    // 批量删除体重记录
    batchDelete: async (recordIds) => {
      return api.post(apiPaths.weight.batchDelete, { recordIds })
    },

    // 标记为收藏
    toggleFavorite: async (recordId, favorited) => {
      return api.post(apiPaths.weight.favorite(recordId), { favorited })
    },

    // 获取体重记录总结
    getSummary: async (username, startDate, endDate) => {
      return api.get(apiPaths.weight.summary, { params: { username, startDate, endDate } })
    }
  },

  // 情绪记录
  mood: {
    // 获取情绪记录列表
    getRecords: async (username, params) => {
      return api.get(`${apiPaths.mood.records}?username=${username}`, { params })
    },

    // 创建情绪记录
    createRecord: async (record) => {
      return api.post(apiPaths.mood.records, record)
    },

    // 更新情绪记录
    updateRecord: async (recordId, record) => {
      return api.put(`${apiPaths.mood.records}/${recordId}`, record)
    },

    // 删除情绪记录
    deleteRecord: async (recordId) => {
      return api.delete(`${apiPaths.mood.records}/${recordId}`)
    },

    // 标记为收藏
    toggleFavorite: async (recordId, favorited) => {
      return api.post(apiPaths.mood.favorite(recordId), { favorited })
    },

    // 获取情绪记录总结
    getSummary: async (username, startDate, endDate) => {
      return api.get(apiPaths.mood.summary, { params: { username, startDate, endDate } })
    }
  },

  // AI健康分析
  aiAnalysis: {
    // 生成健康分析报告
    generateAnalysis: async (username, startDate, endDate, cancelToken) => {
      return api.post(apiPaths.aiAnalysis.generate, null, {
        params: { username, startDate, endDate },
        timeout: 120000, // 120秒超时，给AI更多生成时间
        cancelToken: cancelToken?.token
      })
    },
    // 保存分析记录
    saveAnalysis: async (username, startDate, endDate, analysisResult) => {
      return api.post(apiPaths.aiAnalysis.save, analysisResult, {
        params: { username, startDate, endDate }
      })
    },
    // 获取所有分析记录（与记录模块保持一致）
    getRecords: async (username) => {
      const records = await api.get(apiPaths.aiAnalysis.records, {
        params: { username }
      })
      return records
    },
    // 获取分析历史（兼容旧代码）
    getAnalysisHistory: async (username) => {
      return api.get(apiPaths.aiAnalysis.history, {
        params: { username }
      })
    },
    // 切换收藏状态（与记录模块保持一致，使用POST）
    toggleFavorite: async (recordId, favorited) => {
      return api.post(apiPaths.aiAnalysis.favorite(recordId), { favorited })
    },
    // 删除未收藏的记录
    deleteUnfavorited: async (username) => {
      return api.delete(apiPaths.aiAnalysis.unfavorited, {
        params: { username }
      })
    },
    // 获取收藏的分析记录
    getFavoritedRecords: async (username) => {
      const records = await api.get(apiPaths.aiAnalysis.favorited, {
        params: { username }
      })
      return records
    },
    // 删除单个分析记录（与记录模块保持一致）
    deleteRecord: async (recordId) => {
      return api.delete(apiPaths.aiAnalysis.record(recordId))
    },
    // 批量删除分析记录（与记录模块保持一致）
    batchDelete: async (recordIds) => {
      return api.delete(apiPaths.aiAnalysis.batchDelete, {
        data: recordIds
      })
    },
    
    // 更新分析记录
    updateRecord: async (recordId, record) => {
      return api.put(apiPaths.aiAnalysis.record(recordId), record)
    }
  },
  
  // AI小助手
  aiAssistant: {
    // 发送聊天消息（支持图片）
    chat: async (message, username, context, assistantConfig, images = []) => {
      return api.post(apiPaths.aiAssistant.chat, {
        message,
        username,
        context,
        assistantConfig,
        images  // base64 图片数组
      }, {
        timeout: 60000 // 图片识别需要更长时间
      })
    },
    // 获取AI小助手状态
    getStatus: async () => {
      return api.get(apiPaths.aiAssistant.status)
    },
    // 保存对话历史
    saveHistory: async (username, sessionId, title, messages) => {
      return api.post(apiPaths.aiAssistant.history, {
        username,
        sessionId,
        title,
        messages
      })
    },
    // 获取对话历史列表
    getHistoryList: async (username) => {
      return api.get(`${apiPaths.aiAssistant.history}/${encodeURIComponent(username)}`)
    },
    // 获取对话历史详情
    getHistoryDetail: async (username, sessionId) => {
      return api.get(`${apiPaths.aiAssistant.history}/${encodeURIComponent(username)}/${encodeURIComponent(sessionId)}`)
    },
    // 删除对话历史
    deleteHistory: async (username, sessionId) => {
      return api.delete(`${apiPaths.aiAssistant.history}/${encodeURIComponent(username)}/${encodeURIComponent(sessionId)}`)
    },
    // 更新历史记录标题
    updateHistoryTitle: async (username, sessionId, title) => {
      return api.put(`${apiPaths.aiAssistant.history}/${encodeURIComponent(username)}/${encodeURIComponent(sessionId)}/title`, {
        title
      })
    }
  },

  // AI助手设置
  aiAssistantSettings: {
    // 保存AI助手设置
    save: async (username, settings) => {
      return api.post(apiPaths.aiAssistantSettings, {
        username,
        ...settings
      })
    },
    // 获取AI助手设置
    get: async (username) => {
      return api.get(`${apiPaths.aiAssistantSettings}?username=${username}`)
    },
    // 上传AI助手头像
    uploadAvatar: async (username, avatarFile) => {
      const formData = new FormData()
      formData.append('username', username)
      formData.append('avatar', avatarFile)
      return api.post(apiPaths.aiAssistantAvatar, formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
    }
  },

  // 通知相关
  notifications: {
    // 创建通知
    createNotification: async (data) => {
      return api.post(apiPaths.notifications.list, data)
    },
    // 获取通知列表
    getNotifications: async (username, params) => {
      return api.get(apiPaths.notifications.list, {
        params: { username, ...params }
      })
    },
    // 获取未读通知数量
    getUnreadCount: async (username) => {
      return api.get(apiPaths.notifications.unreadCount, {
        params: { username }
      })
    },
    // 标记单条通知为已读
    markAsRead: async (notificationId) => {
      return api.put(apiPaths.notifications.markRead(notificationId))
    },
    // 标记全部通知为已读
    markAllAsRead: async (username) => {
      return api.put(apiPaths.notifications.markAllRead, null, {
        params: { username }
      })
    },
    // 删除单条通知
    deleteNotification: async (notificationId, username) => {
      return api.delete(`${apiPaths.notifications.list}/${notificationId}`, {
        params: { username }
      })
    },
    // 删除全部通知
    deleteAllNotifications: async (username) => {
      return api.delete(`${apiPaths.notifications.list}/all`, {
        params: { username }
      })
    },
    // 切换通知锁定状态
    toggleLock: async (notificationId, username, locked) => {
      return api.put(`${apiPaths.notifications.list}/${notificationId}/lock`, null, {
        params: { username, locked }
      })
    }
  }
}

export default healthService
