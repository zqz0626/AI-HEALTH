// 体重记录API
import api from '../services/api';
import apiPaths from './apiPaths';
import { handleApiError } from './errorHandler';
import { cleanId, formatDate } from './commonUtils';

// 创建体重记录
export const createWeightRecord = async (record) => {
  try {
    const formData = new FormData();
    formData.append('weight', record.weight);
    formData.append('recordDate', record.recordDate);
    formData.append('notes', record.notes);
    formData.append('username', record.username);
    
    return await api.post(apiPaths.weight.records, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  } catch (error) {
    handleApiError(error, null, '创建体重记录失败');
    throw error;
  }
};

// 获取用户的体重记录
export const getWeightRecordsByUserId = async (username) => {
  try {
    return await api.get(apiPaths.weight.records, {
      params: { username }
    });
  } catch (error) {
    handleApiError(error, null, '获取体重记录失败');
    throw error;
  }
};

// 更新体重记录
export const updateWeightRecord = async (id, record) => {
  try {
    // 确保id是数字类型
    const numericId = cleanId(id);
    
    const formData = new FormData();
    formData.append('id', numericId);
    formData.append('weight', record.weight);
    formData.append('recordDate', record.recordDate);
    formData.append('notes', record.notes);
    formData.append('username', localStorage.getItem('username'));
    
    return await api.put(apiPaths.weight.records, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  } catch (error) {
    handleApiError(error, null, '更新体重记录失败');
    throw error;
  }
};

// 删除体重记录
export const deleteWeightRecord = async (id) => {
  try {
    // 确保id是数字类型
    const numericId = cleanId(id);
    await api.delete(`${apiPaths.weight.records}/${numericId}`);
    return true;
  } catch (error) {
    handleApiError(error, null, '删除体重记录失败');
    throw error;
  }
};

// 批量删除体重记录
export const batchDeleteWeightRecords = async (ids) => {
  try {
    // 确保所有id都是数字类型
    const numericIds = ids.map(id => cleanId(id));
    await api.delete(apiPaths.weight.batchDelete, {
      data: numericIds
    });
    return true;
  } catch (error) {
    handleApiError(error, null, '批量删除体重记录失败');
    throw error;
  }
};

// 切换收藏状态
export const toggleFavoriteStatus = async (id, favorited) => {
  try {
    // 确保id是数字类型
    const numericId = cleanId(id);
    return await api.post(apiPaths.weight.favorite(numericId), { favorited });
  } catch (error) {
    handleApiError(error, null, '更新收藏状态失败');
    throw error;
  }
};