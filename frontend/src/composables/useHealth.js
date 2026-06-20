import { useHealthStore } from '../stores/healthStore'

export function useHealth() {
  const healthStore = useHealthStore()

  // 饮食记录
  const food = {
    // 获取饮食记录列表
    getRecords: async (userId, params) => {
      try {
        return await healthStore.fetchFoodRecords(userId, params)
      } catch (error) {
        console.error('Failed to get food records:', error)
        return []
      }
    },
    
    // 创建饮食记录
    createRecord: async (record) => {
      try {
        return await healthStore.createFoodRecord(record)
      } catch (error) {
        console.error('Failed to create food record:', error)
        return null
      }
    },
    
    // 更新饮食记录
    updateRecord: async (recordId, record) => {
      try {
        return await healthStore.updateFoodRecord(recordId, record)
      } catch (error) {
        console.error('Failed to update food record:', error)
        return null
      }
    },
    
    // 删除饮食记录
    deleteRecord: async (recordId) => {
      try {
        await healthStore.deleteFoodRecord(recordId)
        return true
      } catch (error) {
        console.error('Failed to delete food record:', error)
        return false
      }
    }
  }

  // 运动记录
  const exercise = {
    // 获取运动记录列表
    getRecords: async (userId, params) => {
      try {
        return await healthStore.fetchExerciseRecords(userId, params)
      } catch (error) {
        console.error('Failed to get exercise records:', error)
        return []
      }
    },
    
    // 创建运动记录
    createRecord: async (record) => {
      try {
        return await healthStore.createExerciseRecord(record)
      } catch (error) {
        console.error('Failed to create exercise record:', error)
        return null
      }
    },
    
    // 更新运动记录
    updateRecord: async (recordId, record) => {
      try {
        return await healthStore.updateExerciseRecord(recordId, record)
      } catch (error) {
        console.error('Failed to update exercise record:', error)
        return null
      }
    },
    
    // 删除运动记录
    deleteRecord: async (recordId) => {
      try {
        await healthStore.deleteExerciseRecord(recordId)
        return true
      } catch (error) {
        console.error('Failed to delete exercise record:', error)
        return false
      }
    }
  }

  // 睡眠记录
  const sleep = {
    // 获取睡眠记录列表
    getRecords: async (userId, params) => {
      try {
        return await healthStore.fetchSleepRecords(userId, params)
      } catch (error) {
        console.error('Failed to get sleep records:', error)
        return []
      }
    },
    
    // 创建睡眠记录
    createRecord: async (record) => {
      try {
        return await healthStore.createSleepRecord(record)
      } catch (error) {
        console.error('Failed to create sleep record:', error)
        return null
      }
    },
    
    // 更新睡眠记录
    updateRecord: async (recordId, record) => {
      try {
        return await healthStore.updateSleepRecord(recordId, record)
      } catch (error) {
        console.error('Failed to update sleep record:', error)
        return null
      }
    },
    
    // 删除睡眠记录
    deleteRecord: async (recordId) => {
      try {
        await healthStore.deleteSleepRecord(recordId)
        return true
      } catch (error) {
        console.error('Failed to delete sleep record:', error)
        return false
      }
    }
  }

  // 体重记录
  const weight = {
    // 获取体重记录列表
    getRecords: async (userId, params) => {
      try {
        return await healthStore.fetchWeightRecords(userId, params)
      } catch (error) {
        console.error('Failed to get weight records:', error)
        return []
      }
    },
    
    // 创建体重记录
    createRecord: async (record) => {
      try {
        return await healthStore.createWeightRecord(record)
      } catch (error) {
        console.error('Failed to create weight record:', error)
        return null
      }
    },
    
    // 更新体重记录
    updateRecord: async (recordId, record) => {
      try {
        return await healthStore.updateWeightRecord(recordId, record)
      } catch (error) {
        console.error('Failed to update weight record:', error)
        return null
      }
    },
    
    // 删除体重记录
    deleteRecord: async (recordId) => {
      try {
        await healthStore.deleteWeightRecord(recordId)
        return true
      } catch (error) {
        console.error('Failed to delete weight record:', error)
        return false
      }
    },
    
    // 批量删除体重记录
    batchDelete: async (recordIds) => {
      try {
        await healthStore.batchDeleteWeightRecords(recordIds)
        return true
      } catch (error) {
        console.error('Failed to batch delete weight records:', error)
        return false
      }
    }
  }

  // 情绪记录
  const mood = {
    // 获取情绪记录列表
    getRecords: async (userId, params) => {
      try {
        return await healthStore.fetchMoodRecords(userId, params)
      } catch (error) {
        console.error('Failed to get mood records:', error)
        return []
      }
    },
    
    // 创建情绪记录
    createRecord: async (record) => {
      try {
        return await healthStore.createMoodRecord(record)
      } catch (error) {
        console.error('Failed to create mood record:', error)
        return null
      }
    },
    
    // 更新情绪记录
    updateRecord: async (recordId, record) => {
      try {
        return await healthStore.updateMoodRecord(recordId, record)
      } catch (error) {
        console.error('Failed to update mood record:', error)
        return null
      }
    },
    
    // 删除情绪记录
    deleteRecord: async (recordId) => {
      try {
        await healthStore.deleteMoodRecord(recordId)
        return true
      } catch (error) {
        console.error('Failed to delete mood record:', error)
        return false
      }
    }
  }

  // 获取健康统计数据
  const getHealthStats = () => {
    return healthStore.getHealthStats
  }

  // 更新健康统计数据
  const updateHealthStats = (stats) => {
    healthStore.updateHealthStats(stats)
  }

  return {
    food,
    exercise,
    sleep,
    weight,
    mood,
    getHealthStats,
    updateHealthStats
  }
}