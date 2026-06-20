// 运动记录API工具
import api from '../services/api'
import apiPaths from './apiPaths'
import { handleApiError } from './errorHandler'
import { base64ToBlob, parsePhotos, formatDate, handleFormPhotos, cleanId } from './commonUtils'

/**
 * 获取运动记录
 * @param {string} username - 用户名
 * @param {number} year - 年份（可选）
 * @param {number} month - 月份（可选）
 * @returns {Promise<Array>} 运动记录列表
 */
export const fetchExerciseRecords = async (username, year = null, month = null) => {
  try {
    const params = { username }
    // 只有当指定了年月时才添加年月参数
    if (year && month) {
      params.year = year
      params.month = month
    }

    return await api.get(apiPaths.exercise.records, { params })
  } catch (error) {
    handleApiError(error, null, '获取运动记录失败')
    throw error
  }
}

/**
 * 添加运动记录
 * @param {Object} record - 运动记录数据
 * @returns {Promise<Object>} 保存后的运动记录
 */
export const addExerciseRecord = async (record) => {
  try {
    // 创建 FormData 对象
    const formData = new FormData()
    formData.append('recordName', record.recordName)
    // 处理日期时间格式，移除秒数部分
    const recordTimeWithoutSeconds = record.recordTime.substring(0, 16)
    formData.append('recordTime', recordTimeWithoutSeconds)
    formData.append('caloriesBurned', record.caloriesBurned || '')
    formData.append('notes', record.notes || '')
    formData.append('username', record.username)
    formData.append('exerciseItems', JSON.stringify(record.exerciseItems))
    
    // 处理图片
    handleFormPhotos(formData, record.photos || [])
    
    // 将 enableAi 加入 formData
    const enableAi = record.enableAi !== undefined ? record.enableAi : true
    formData.append('enableAi', enableAi)
    
    return await api.post(apiPaths.exercise.records, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  } catch (error) {
    handleApiError(error, null, '添加运动记录失败')
    throw error
  }
}

/**
 * 更新运动记录
 * @param {number} id - 记录ID
 * @param {Object} record - 运动记录数据
 * @returns {Promise<Object>} 更新后的运动记录
 */
export const updateExerciseRecord = async (id, record) => {
  try {
    // 确保id是数字类型
    const numericId = cleanId(id)

    // 创建 FormData 对象
    const formData = new FormData()
    formData.append('recordName', record.recordName)
    // 处理日期时间格式，移除秒数部分
    const recordTimeWithoutSeconds = record.recordTime.substring(0, 16)
    formData.append('recordTime', recordTimeWithoutSeconds)
    formData.append('caloriesBurned', record.caloriesBurned || '')
    formData.append('notes', record.notes || '')
    formData.append('exerciseItems', JSON.stringify(record.exerciseItems))

    // 处理图片
    handleFormPhotos(formData, record.photos || [])

    // 将 enableAi 加入 formData
    const enableAi = record.enableAi !== undefined ? record.enableAi : true
    formData.append('enableAi', enableAi)

    const response = await api.put(`${apiPaths.exercise.records}/${numericId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    return response
  } catch (error) {
    handleApiError(error, null, '更新运动记录失败')
    throw error
  }
}

/**
 * 批量删除运动记录
 * @param {Array<number>} ids - 记录ID数组
 * @returns {Promise<void>}
 */
export const batchDeleteExerciseRecords = async (ids) => {
  try {
    await api.delete(apiPaths.exercise.batchDelete, {
      data: ids
    })
  } catch (error) {
    handleApiError(error, null, '批量删除运动记录失败')
    throw error
  }
}

/**
 * 删除运动记录
 * @param {number} id - 记录ID
 * @returns {Promise<void>}
 */
export const deleteExerciseRecord = async (id) => {
  try {
    await api.delete(`${apiPaths.exercise.records}/${id}`)
  } catch (error) {
    handleApiError(error, null, '删除运动记录失败')
    throw error
  }
}

/**
 * 切换收藏状态
 * @param {number} id - 记录ID
 * @param {boolean} favorited - 是否收藏
 * @returns {Promise<void>}
 */
export const toggleFavoriteStatus = async (id, favorited) => {
  try {
    await api.post(apiPaths.exercise.favorite(id), { favorited })
  } catch (error) {
    handleApiError(error, null, '更新收藏状态失败')
    throw error
  }
}
