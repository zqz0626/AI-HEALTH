// 用户相关API
import api from '../services/api';
import apiPaths from './apiPaths';

// 保存筛选偏好
export const saveFilterPreferences = async (username, filterPreferences, signal) => {
  try {
    if (!username || username.trim() === '') {
      return;
    }
    await api.post(apiPaths.user.filterPreferences, new URLSearchParams({
      username,
      filterPreferences
    }), {
      signal,
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    });
  } catch (error) {
    // 如果是请求被取消，不显示错误
    if (error.name === 'AbortError') {
      return;
    }
  }
};

// 获取筛选偏好
export const getFilterPreferences = async (username, signal) => {
  try {
    if (!username || username.trim() === '') {
      return null;
    }
    const data = await api.get(apiPaths.user.filterPreferences, {
      params: { username },
      signal
    });
    return data || null;
  } catch (error) {
    // 如果是请求被取消，不显示错误
    if (error.name === 'AbortError') {
      return null;
    }
    return null;
  }
};

// 获取用户信息
export const getUserInfo = async (username) => {
  try {
    if (!username || username.trim() === '') {
      return null;
    }
    const data = await api.get(apiPaths.user.info, {
      params: { username }
    });
    return data || null;
  } catch (error) {
    return null;
  }
};

// 更新用户信息
export const updateUserInfo = async (userData) => {
  try {
    // 验证必要参数
    if (!userData.id) {
      throw new Error('用户ID不能为空');
    }
    
    // 将参数作为 URL 查询字符串发送，避免 Content-Type 不匹配问题
    // 后端使用 @RequestParam 接收参数，可以从 query string 中读取
    const data = await api.put(apiPaths.user.update, null, { params: userData });
    return data || null;
  } catch (error) {
    // 返回更详细的错误信息，而不是null
    console.error('更新用户信息失败:', error);
    if (error.response && error.response.data) {
      console.error('服务器响应:', error.response.data);
      throw new Error(error.response.data.message || '更新失败');
    }
    throw error;
  }
};

// 更新头像
export const updateAvatar = async (userId, avatarFile) => {
  try {
    const formData = new FormData();
    formData.append('id', userId);
    formData.append('avatar', avatarFile);
    const data = await api.post(apiPaths.user.updateAvatar, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return data || null;
  } catch (error) {
    return null;
  }
};

// 更新个性图片
export const updatePhotos = async (userId, photos) => {
  try {
    const formData = new FormData();
    formData.append('id', userId);
    photos.forEach((photo, index) => {
      formData.append('photos', photo);
    });
    const data = await api.post(apiPaths.user.updatePhotos, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return data || null;
  } catch (error) {
    return null;
  }
};