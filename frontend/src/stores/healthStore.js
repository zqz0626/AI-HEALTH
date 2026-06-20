import { defineStore } from 'pinia'
import axios from 'axios'
import healthService from '../services/healthService'

// 从localStorage加载AI分析数据
const loadAiAnalysisFromLocalStorage = () => {
  try {
    const saved = localStorage.getItem('aiAnalysis')
    if (saved) {
      const parsed = JSON.parse(saved)
      // 重置可能残留的错误状态（页面重新加载后这些状态应该都是false）
      return {
        analysisContent: parsed.analysisContent || '',
        healthLevel: parsed.healthLevel || '',
        analysisDate: parsed.analysisDate || '',
        isGenerating: false, // 始终重置为false
        isSaving: false, // 始终重置为false
        error: null,
        cancelToken: null
      }
    }
  } catch (error) {
    console.error('从localStorage加载AI分析数据失败:', error)
  }
  // 默认返回空的AI分析数据
  return {
    analysisContent: '',
    healthLevel: '',
    analysisDate: '',
    isGenerating: false,
    isSaving: false,
    error: null,
    cancelToken: null
  }
}

// 保存AI分析数据到localStorage（只保存持久化数据，不保存瞬时状态）
const saveAiAnalysisToLocalStorage = (aiAnalysis) => {
  try {
    // 只保存需要持久化的数据，不保存瞬时状态
    const dataToSave = {
      analysisContent: aiAnalysis.analysisContent,
      healthLevel: aiAnalysis.healthLevel,
      analysisDate: aiAnalysis.analysisDate
    }
    localStorage.setItem('aiAnalysis', JSON.stringify(dataToSave))
  } catch (error) {
    console.error('保存AI分析数据到localStorage失败:', error)
  }
}

export const useHealthStore = defineStore('health', {
  state: () => ({
    // 饮食记录
    foodRecords: [],
    foodLoading: false,
    foodError: null,
    
    // 运动记录
    exerciseRecords: [],
    exerciseLoading: false,
    exerciseError: null,
    
    // 睡眠记录
    sleepRecords: [],
    sleepLoading: false,
    sleepError: null,
    
    // 体重记录
    weightRecords: [],
    weightLoading: false,
    weightError: null,
    
    // 情绪记录
    moodRecords: [],
    moodLoading: false,
    moodError: null,
    
    // AI分析相关
    aiAnalysis: loadAiAnalysisFromLocalStorage(),
    
    // AI分析记录
    aiAnalysisRecords: [],
    aiAnalysisRecordsLoading: false,
    
    // 统计数据
    healthStats: {
      todayFoodCount: 0,
      todayExerciseTime: 0,
      yesterdaySleepHours: 0,
      latestWeight: 0
    }
  }),
  
  getters: {
    // 饮食记录相关
    getFoodRecords: (state) => state.foodRecords,
    
    // 运动记录相关
    getExerciseRecords: (state) => state.exerciseRecords,
    
    // 睡眠记录相关
    getSleepRecords: (state) => state.sleepRecords,
    
    // 体重记录相关
    getWeightRecords: (state) => state.weightRecords,
    
    // 情绪记录相关
    getMoodRecords: (state) => state.moodRecords,
    
    // AI分析相关
    getAiAnalysis: (state) => state.aiAnalysis,
    getAiAnalysisRecords: (state) => state.aiAnalysisRecords,
    
    // 统计数据
    getHealthStats: (state) => state.healthStats
  },
  
  actions: {
    // 饮食记录
    async fetchFoodRecords(userId, params) {
      this.foodLoading = true
      this.foodError = null
      try {
        const records = await healthService.food.getRecords(userId, params)
        this.foodRecords = records
        return records
      } catch (error) {
        this.foodError = error.message || '获取饮食记录失败'
        throw error
      } finally {
        this.foodLoading = false
      }
    },
    
    async createFoodRecord(record) {
      this.foodLoading = true
      this.foodError = null
      try {
        const newRecord = await healthService.food.createRecord(record)
        this.foodRecords.unshift(newRecord)
        return newRecord
      } catch (error) {
        this.foodError = error.message || '创建饮食记录失败'
        throw error
      } finally {
        this.foodLoading = false
      }
    },
    
    async updateFoodRecord(recordId, record) {
      this.foodLoading = true
      this.foodError = null
      try {
        const updatedRecord = await healthService.food.updateRecord(recordId, record)
        const index = this.foodRecords.findIndex(r => r.id === recordId)
        if (index !== -1) {
          this.foodRecords[index] = updatedRecord
        }
        return updatedRecord
      } catch (error) {
        this.foodError = error.message || '更新饮食记录失败'
        throw error
      } finally {
        this.foodLoading = false
      }
    },
    
    async deleteFoodRecord(recordId) {
      this.foodLoading = true
      this.foodError = null
      try {
        await healthService.food.deleteRecord(recordId)
        this.foodRecords = this.foodRecords.filter(r => r.id !== recordId)
      } catch (error) {
        this.foodError = error.message || '删除饮食记录失败'
        throw error
      } finally {
        this.foodLoading = false
      }
    },
    
    // 运动记录
    async fetchExerciseRecords(userId, params) {
      this.exerciseLoading = true
      this.exerciseError = null
      try {
        const records = await healthService.exercise.getRecords(userId, params)
        this.exerciseRecords = records
        return records
      } catch (error) {
        this.exerciseError = error.message || '获取运动记录失败'
        throw error
      } finally {
        this.exerciseLoading = false
      }
    },
    
    async createExerciseRecord(record) {
      this.exerciseLoading = true
      this.exerciseError = null
      try {
        const newRecord = await healthService.exercise.createRecord(record)
        this.exerciseRecords.unshift(newRecord)
        return newRecord
      } catch (error) {
        this.exerciseError = error.message || '创建运动记录失败'
        throw error
      } finally {
        this.exerciseLoading = false
      }
    },
    
    async updateExerciseRecord(recordId, record) {
      this.exerciseLoading = true
      this.exerciseError = null
      try {
        const updatedRecord = await healthService.exercise.updateRecord(recordId, record)
        const index = this.exerciseRecords.findIndex(r => r.id === recordId)
        if (index !== -1) {
          this.exerciseRecords[index] = updatedRecord
        }
        return updatedRecord
      } catch (error) {
        this.exerciseError = error.message || '更新运动记录失败'
        throw error
      } finally {
        this.exerciseLoading = false
      }
    },
    
    async deleteExerciseRecord(recordId) {
      this.exerciseLoading = true
      this.exerciseError = null
      try {
        await healthService.exercise.deleteRecord(recordId)
        this.exerciseRecords = this.exerciseRecords.filter(r => r.id !== recordId)
      } catch (error) {
        this.exerciseError = error.message || '删除运动记录失败'
        throw error
      } finally {
        this.exerciseLoading = false
      }
    },
    
    // 睡眠记录
    async fetchSleepRecords(userId, params) {
      this.sleepLoading = true
      this.sleepError = null
      try {
        const records = await healthService.sleep.getRecords(userId, params)
        this.sleepRecords = records
        return records
      } catch (error) {
        this.sleepError = error.message || '获取睡眠记录失败'
        throw error
      } finally {
        this.sleepLoading = false
      }
    },
    
    async createSleepRecord(record) {
      this.sleepLoading = true
      this.sleepError = null
      try {
        const newRecord = await healthService.sleep.createRecord(record)
        this.sleepRecords.unshift(newRecord)
        return newRecord
      } catch (error) {
        this.sleepError = error.message || '创建睡眠记录失败'
        throw error
      } finally {
        this.sleepLoading = false
      }
    },
    
    async updateSleepRecord(recordId, record) {
      this.sleepLoading = true
      this.sleepError = null
      try {
        const updatedRecord = await healthService.sleep.updateRecord(recordId, record)
        const index = this.sleepRecords.findIndex(r => r.id === recordId)
        if (index !== -1) {
          this.sleepRecords[index] = updatedRecord
        }
        return updatedRecord
      } catch (error) {
        this.sleepError = error.message || '更新睡眠记录失败'
        throw error
      } finally {
        this.sleepLoading = false
      }
    },
    
    async deleteSleepRecord(recordId) {
      this.sleepLoading = true
      this.sleepError = null
      try {
        await healthService.sleep.deleteRecord(recordId)
        this.sleepRecords = this.sleepRecords.filter(r => r.id !== recordId)
      } catch (error) {
        this.sleepError = error.message || '删除睡眠记录失败'
        throw error
      } finally {
        this.sleepLoading = false
      }
    },
    
    // 体重记录
    async fetchWeightRecords(userId, params) {
      this.weightLoading = true
      this.weightError = null
      try {
        const records = await healthService.weight.getRecords(userId, params)
        this.weightRecords = records
        return records
      } catch (error) {
        this.weightError = error.message || '获取体重记录失败'
        throw error
      } finally {
        this.weightLoading = false
      }
    },
    
    async createWeightRecord(record) {
      this.weightLoading = true
      this.weightError = null
      try {
        const newRecord = await healthService.weight.createRecord(record)
        this.weightRecords.unshift(newRecord)
        return newRecord
      } catch (error) {
        this.weightError = error.message || '创建体重记录失败'
        throw error
      } finally {
        this.weightLoading = false
      }
    },
    
    async updateWeightRecord(recordId, record) {
      this.weightLoading = true
      this.weightError = null
      try {
        const updatedRecord = await healthService.weight.updateRecord(recordId, record)
        const index = this.weightRecords.findIndex(r => r.id === recordId)
        if (index !== -1) {
          this.weightRecords[index] = updatedRecord
        }
        return updatedRecord
      } catch (error) {
        this.weightError = error.message || '更新体重记录失败'
        throw error
      } finally {
        this.weightLoading = false
      }
    },
    
    async deleteWeightRecord(recordId) {
      this.weightLoading = true
      this.weightError = null
      try {
        await healthService.weight.deleteRecord(recordId)
        this.weightRecords = this.weightRecords.filter(r => r.id !== recordId)
      } catch (error) {
        this.weightError = error.message || '删除体重记录失败'
        throw error
      } finally {
        this.weightLoading = false
      }
    },
    
    async batchDeleteWeightRecords(recordIds) {
      this.weightLoading = true
      this.weightError = null
      try {
        await healthService.weight.batchDelete(recordIds)
        this.weightRecords = this.weightRecords.filter(r => !recordIds.includes(r.id))
      } catch (error) {
        this.weightError = error.message || '批量删除体重记录失败'
        throw error
      } finally {
        this.weightLoading = false
      }
    },
    
    // 情绪记录
    async fetchMoodRecords(userId, params) {
      this.moodLoading = true
      this.moodError = null
      try {
        const records = await healthService.mood.getRecords(userId, params)
        this.moodRecords = records
        return records
      } catch (error) {
        this.moodError = error.message || '获取情绪记录失败'
        throw error
      } finally {
        this.moodLoading = false
      }
    },
    
    async createMoodRecord(record) {
      this.moodLoading = true
      this.moodError = null
      try {
        const newRecord = await healthService.mood.createRecord(record)
        this.moodRecords.unshift(newRecord)
        return newRecord
      } catch (error) {
        this.moodError = error.message || '创建情绪记录失败'
        throw error
      } finally {
        this.moodLoading = false
      }
    },
    
    async updateMoodRecord(recordId, record) {
      this.moodLoading = true
      this.moodError = null
      try {
        const updatedRecord = await healthService.mood.updateRecord(recordId, record)
        const index = this.moodRecords.findIndex(r => r.id === recordId)
        if (index !== -1) {
          this.moodRecords[index] = updatedRecord
        }
        return updatedRecord
      } catch (error) {
        this.moodError = error.message || '更新情绪记录失败'
        throw error
      } finally {
        this.moodLoading = false
      }
    },
    
    async deleteMoodRecord(recordId) {
      this.moodLoading = true
      this.moodError = null
      try {
        await healthService.mood.deleteRecord(recordId)
        this.moodRecords = this.moodRecords.filter(r => r.id !== recordId)
      } catch (error) {
        this.moodError = error.message || '删除情绪记录失败'
        throw error
      } finally {
        this.moodLoading = false
      }
    },
    
    // 更新健康统计数据
    updateHealthStats(stats) {
      this.healthStats = {
        ...this.healthStats,
        ...stats
      }
    },
    
    // AI分析相关
    async generateAiAnalysis(username, startDate, endDate) {
      this.aiAnalysis.isGenerating = true
      this.aiAnalysis.error = null
      
      // 创建取消令牌
      const source = axios.CancelToken.source()
      this.aiAnalysis.cancelToken = source
      
      saveAiAnalysisToLocalStorage(this.aiAnalysis)
      try {
        const analysis = await healthService.aiAnalysis.generateAnalysis(username, startDate, endDate, source)
        this.aiAnalysis.analysisContent = analysis.analysis
        this.aiAnalysis.healthLevel = analysis.healthLevel || ''
        
        // 设置分析日期
        const formatDateShort = (dateStr) => {
          return dateStr.substring(0, 10)
        }
        // 检查是否是同一天
        const startDateStr = formatDateShort(startDate)
        const endDateStr = formatDateShort(endDate)
        if (startDateStr === endDateStr) {
          this.aiAnalysis.analysisDate = startDateStr
        } else {
          this.aiAnalysis.analysisDate = `${startDateStr} ~ ${endDateStr}`
        }
        
        saveAiAnalysisToLocalStorage(this.aiAnalysis)

        // 分析生成成功后自动保存并发送通知（不影响后续手动保存）
        try {
          await this.saveAiAnalysis(username, startDate, endDate, {
            analysis: this.aiAnalysis.analysisContent,
            healthLevel: this.aiAnalysis.healthLevel,
            analysisDate: this.aiAnalysis.analysisDate
          })
        } catch (saveError) {
          console.error('[healthStore] 分析生成后自动保存失败:', saveError)
        }

        return analysis
      } catch (error) {
        if (axios.isCancel(error)) {
          this.aiAnalysis.error = null // 不设置错误状态
        } else {
          console.error('[healthStore] 分析生成失败:', error)
          this.aiAnalysis.error = error.message || '生成AI分析失败'
        }
        saveAiAnalysisToLocalStorage(this.aiAnalysis)
        if (!axios.isCancel(error)) {
          throw error
        }
      } finally {
        this.aiAnalysis.isGenerating = false
        this.aiAnalysis.cancelToken = null
        saveAiAnalysisToLocalStorage(this.aiAnalysis)
      }
    },
    
    // 取消AI分析生成
    cancelAiAnalysis() {
      if (this.aiAnalysis.cancelToken) {
        this.aiAnalysis.cancelToken.cancel('用户取消了分析生成')
        this.aiAnalysis.isGenerating = false
        this.aiAnalysis.cancelToken = null
        this.aiAnalysis.error = null // 不设置错误状态
        saveAiAnalysisToLocalStorage(this.aiAnalysis)
        return true
      }
      return false
    },
    
    async saveAiAnalysis(username, startDate, endDate, analysisData) {
      this.aiAnalysis.isSaving = true
      this.aiAnalysis.error = null
      saveAiAnalysisToLocalStorage(this.aiAnalysis)
      try {
        // 移除或替换可能导致数据库插入错误的特殊字符
        const sanitizedAnalysis = analysisData.analysis
          .replace(/[\uD800-\uDBFF][\uDC00-\uDFFF]/g, '') // 移除表情符号
          .replace(/[\x00-\x09\x0B\x0C\x0E-\x1F\x7F]/g, '') // 移除控制字符，保留换行符(\n)和回车符(\r)
          .substring(0, 65535) // 限制长度，避免超过数据库字段限制
        
        const saveData = {
          analysis: sanitizedAnalysis,
          healthLevel: analysisData.healthLevel,
          analysisDate: analysisData.analysisDate // 分析日期
        }
        
        await healthService.aiAnalysis.saveAnalysis(username, startDate, endDate, saveData)
        // 保存成功后刷新分析记录
        await this.fetchAiAnalysisRecords(username)
        // 触发通知更新事件，顶部导航栏未读数实时刷新
        if (typeof window !== 'undefined') {
          window.dispatchEvent(new CustomEvent('notification-updated'))
        }
      } catch (error) {
        console.error('[healthStore] 保存分析失败:', error)
        this.aiAnalysis.error = error.message || '保存分析失败'
        saveAiAnalysisToLocalStorage(this.aiAnalysis)
        throw error
      } finally {
        this.aiAnalysis.isSaving = false
        saveAiAnalysisToLocalStorage(this.aiAnalysis)
      }
    },
    
    async fetchAiAnalysisRecords(username) {
      this.aiAnalysisRecordsLoading = true
      try {
        const records = await healthService.aiAnalysis.getRecords(username)
        this.aiAnalysisRecords = records || []
        return records
      } catch (error) {
        console.error('获取AI分析报告失败:', error)
        this.aiAnalysisRecords = []
        throw error
      } finally {
        this.aiAnalysisRecordsLoading = false
      }
    },
    
    clearAiAnalysis() {
      // 如果正在生成或保存分析，不要清除状态
      if (this.aiAnalysis.isGenerating || this.aiAnalysis.isSaving) {
        return
      }
      this.aiAnalysis = {
        analysisContent: '',
        healthLevel: '',
        analysisDate: '',
        isGenerating: false,
        isSaving: false,
        error: null,
        cancelToken: null
      }
      saveAiAnalysisToLocalStorage(this.aiAnalysis)
    },
    
    async toggleAiAnalysisFavorite(recordId, favorited) {
      try {
        await healthService.aiAnalysis.toggleFavorite(recordId, favorited)
        // 更新本地记录
        const record = this.aiAnalysisRecords.find(r => r.id === recordId)
        if (record) {
          record.favorited = favorited
        }
      } catch (error) {
        console.error('更新收藏状态失败:', error)
        throw error
      }
    },
    
    async deleteAiAnalysisRecords(recordIds) {
      try {
        await healthService.aiAnalysis.batchDelete(recordIds)
        // 从本地记录中移除
        this.aiAnalysisRecords = this.aiAnalysisRecords.filter(record => !recordIds.includes(record.id))
      } catch (error) {
        console.error('删除记录失败:', error)
        throw error
      }
    },
    
    async updateAiAnalysisRecord(recordId, record) {
      try {
        const updatedRecord = await healthService.aiAnalysis.updateRecord(recordId, record)
        // 更新本地记录
        const index = this.aiAnalysisRecords.findIndex(r => r.id === recordId)
        if (index !== -1) {
          this.aiAnalysisRecords[index] = updatedRecord
        }
        return updatedRecord
      } catch (error) {
        console.error('更新记录失败:', error)
        throw error
      }
    }
  }
})