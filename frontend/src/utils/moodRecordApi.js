// 情绪记录API
import api from '../services/api';
import apiPaths from './apiPaths';
import { handleApiError } from './errorHandler';
import { base64ToBlob, handleFormPhotos, cleanId } from './commonUtils';

// 创建情绪记录
export const createMoodRecord = async (record) => {
  try {
    const formData = new FormData();
    formData.append('mood', record.mood);
    formData.append('recordTime', record.recordTime);
    formData.append('notes', record.notes);
    formData.append('username', record.username);
    
    // 处理照片
    handleFormPhotos(formData, record.photos);
    
    return await api.post(apiPaths.mood.records, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  } catch (error) {
    handleApiError(error, null, '创建情绪记录失败');
    throw error;
  }
};

// 获取用户的情绪记录
export const getMoodRecordsByUserId = async (username) => {
  try {
    return await api.get(apiPaths.mood.records, {
      params: { username }
    });
  } catch (error) {
    handleApiError(error, null, '获取情绪记录失败');
    throw error;
  }
};

// 更新情绪记录
export const updateMoodRecord = async (id, record) => {
  try {
    // 确保id是数字类型
    const numericId = cleanId(id);
    
    // 创建 FormData 对象
    const formData = new FormData();
    formData.append('id', numericId);
    formData.append('mood', record.mood);
    formData.append('recordTime', record.recordTime);
    formData.append('notes', record.notes || '');
    formData.append('username', record.username);
    
    // 处理图片
    handleFormPhotos(formData, record.photos);
    
    return await api.put(apiPaths.mood.records, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  } catch (error) {
    handleApiError(error, null, '更新情绪记录失败');
    throw error;
  }
};

// 删除情绪记录
export const deleteMoodRecord = async (id) => {
  try {
    // 确保id是数字类型
    const numericId = cleanId(id);
    await api.delete(`${apiPaths.mood.records}/${numericId}`);
    return true;
  } catch (error) {
    handleApiError(error, null, '删除情绪记录失败');
    throw error;
  }
};

// 批量删除情绪记录
export const batchDeleteMoodRecords = async (ids) => {
  try {
    // 确保所有id都是数字类型
    const numericIds = ids.map(id => cleanId(id));
    await api.delete(apiPaths.mood.batchDelete, {
      data: numericIds
    });
    return true;
  } catch (error) {
    handleApiError(error, null, '批量删除情绪记录失败');
    throw error;
  }
};

// 切换收藏状态
export const toggleFavoriteStatus = async (id, favorited) => {
  try {
    // 确保id是数字类型
    const numericId = cleanId(id);
    return await api.post(apiPaths.mood.favorite(numericId), { favorited });
  } catch (error) {
    handleApiError(error, null, '更新收藏状态失败');
    throw error;
  }
};