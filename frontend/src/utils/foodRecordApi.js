/**
 * 饮食记录相关的API调用
 */

import api from '../services/api'
import apiPaths from './apiPaths'
import { handleApiError } from './errorHandler'
import { formatDate, base64ToBlob, parsePhotos, handleFormPhotos } from './commonUtils'



/**
 * 获取饮食记录列表
 * @param {string} username - 用户名
 * @param {string} date - 日期（可选）
 * @returns {Promise<Array>} 饮食记录列表
 */
export const fetchFoodRecords = async (username, date = null) => {
  try {
    const params = { username }
    if (date) {
      params.date = date
    }
    
    return await api.get(apiPaths.food.records, { params })
  } catch (error) {
    handleApiError(error, null, '获取饮食记录失败')
    throw error
  }
}

/**
 * 添加饮食记录
 * @param {Object} record - 饮食记录数据
 * @returns {Promise<Object>} 保存后的饮食记录
 */
export const addFoodRecord = async (record) => {
  try {
    // 创建 FormData 对象
    const formData = new FormData()
    formData.append('mealType', record.mealType)
    // 处理日期时间格式，移除秒数部分
    const recordTimeWithoutSeconds = record.recordTime.substring(0, 16)
    formData.append('recordTime', recordTimeWithoutSeconds)
    formData.append('calories', record.calories || '')
    if (record.totalCarbs !== '' && record.totalCarbs !== null && record.totalCarbs !== undefined) {
      formData.append('totalCarbs', String(record.totalCarbs))
    }
    if (record.totalProtein !== '' && record.totalProtein !== null && record.totalProtein !== undefined) {
      formData.append('totalProtein', String(record.totalProtein))
    }
    if (record.totalFat !== '' && record.totalFat !== null && record.totalFat !== undefined) {
      formData.append('totalFat', String(record.totalFat))
    }
    formData.append('notes', record.notes || '')
    formData.append('username', record.username)
    formData.append('foodItems', JSON.stringify(record.foodItems))
    // 添加多张图片
    for (let i = 0; i < record.photos.length; i++) {
      const photo = record.photos[i]
      if (photo.file) {
        // 新上传的图片
        formData.append('photos', photo.file)
      } else if (photo.preview) {
        // 原有的图片，需要重新编码发送
        const base64Data = photo.preview.replace(/^data:image\/[^;]+;base64,/, '')
        const blob = base64ToBlob(base64Data, 'image/jpeg')
        formData.append('photos', blob, `existing_photo_${i}.jpg`)
      }
    }
    
    // 将 enableAi 加入 formData
    const enableAi = record.enableAi !== undefined ? record.enableAi : true
    formData.append('enableAi', enableAi)
    
    const response = await api.post(apiPaths.food.records, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    return response
  } catch (error) {
    handleApiError(error, null, '添加饮食记录失败')
    throw error
  }
}

/**
 * 更新饮食记录
 * @param {number} id - 记录ID
 * @param {Object} record - 饮食记录数据
 * @returns {Promise<Object>} 更新后的饮食记录
 */
export const updateFoodRecord = async (id, record) => {
  try {
    // 创建 FormData 对象
    const formData = new FormData()
    formData.append('mealType', record.mealType)
    // 处理日期时间格式，移除秒数部分
    const recordTimeWithoutSeconds = record.recordTime.substring(0, 16)
    formData.append('recordTime', recordTimeWithoutSeconds)
    formData.append('calories', record.calories || '')
    if (record.totalCarbs !== '' && record.totalCarbs !== null && record.totalCarbs !== undefined) {
      formData.append('totalCarbs', String(record.totalCarbs))
    }
    if (record.totalProtein !== '' && record.totalProtein !== null && record.totalProtein !== undefined) {
      formData.append('totalProtein', String(record.totalProtein))
    }
    if (record.totalFat !== '' && record.totalFat !== null && record.totalFat !== undefined) {
      formData.append('totalFat', String(record.totalFat))
    }
    formData.append('notes', record.notes || '')
    formData.append('foodItems', JSON.stringify(record.foodItems))
    
    // 发送所有当前的图片（包括新上传的和原有的）
    for (let i = 0; i < record.photos.length; i++) {
      const photo = record.photos[i]
      if (photo.file) {
        // 新上传的图片
        formData.append('photos', photo.file)
      } else if (photo.preview) {
        // 原有的图片，需要重新编码发送
        const base64Data = photo.preview.replace(/^data:image\/[^;]+;base64,/, '')
        const blob = base64ToBlob(base64Data, 'image/jpeg')
        formData.append('photos', blob, `existing_photo_${i}.jpg`)
      }
    }
    
    // 将 enableAi 加入 formData
    const enableAi = record.enableAi !== undefined ? record.enableAi : true
    formData.append('enableAi', enableAi)
    
    return await api.put(`${apiPaths.food.records}/${id}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  } catch (error) {
    handleApiError(error, null, '更新饮食记录失败')
    throw error
  }
}

/**
 * 删除饮食记录
 * @param {number} id - 记录ID
 * @returns {Promise<boolean>} 删除是否成功
 */
export const deleteFoodRecord = async (id) => {
  try {
    await api.delete(`${apiPaths.food.records}/${id}`)
    return true
  } catch (error) {
    handleApiError(error, null, '删除饮食记录失败')
    throw error
  }
}

/**
 * 批量删除饮食记录
 * @param {Array<number>} ids - 记录ID数组
 * @returns {Promise<boolean>} 删除是否成功
 */
export const batchDeleteFoodRecords = async (ids) => {
  try {
    const deletePromises = ids.map(id => deleteFoodRecord(id))
    const results = await Promise.all(deletePromises)
    return results.every(result => result)
  } catch (error) {
    throw error
  }
}

/**
 * 切换饮食记录的收藏状态
 * @param {number} id - 记录ID
 * @param {boolean} favorited - 是否收藏
 * @returns {Promise<boolean>} 操作是否成功
 */
export const toggleFavoriteStatus = async (id, favorited) => {
  try {
    await api.post(apiPaths.food.favorite(id), { favorited })
    return true
  } catch (error) {
    handleApiError(error, null, '更新收藏状态失败')
    throw error
  }
}

// 导出从commonUtils.js导入的工具函数
export { formatDate, parsePhotos }
