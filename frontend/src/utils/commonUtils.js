// 通用工具函数

/**
 * 格式化日期
 * @param {string|Date} dateString - 日期字符串或Date对象
 * @returns {string} 格式化后的日期字符串
 */
export const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}`;
};

/**
 * 将 Base64 字符串转换为 Blob 对象
 * @param {string} base64 - Base64 字符串
 * @param {string} mimeType - MIME 类型
 * @returns {Blob} Blob 对象
 */
export const base64ToBlob = (base64, mimeType) => {
  const byteCharacters = atob(base64);
  const byteNumbers = new Array(byteCharacters.length);
  for (let i = 0; i < byteCharacters.length; i++) {
    byteNumbers[i] = byteCharacters.charCodeAt(i);
  }
  const byteArray = new Uint8Array(byteNumbers);
  return new Blob([byteArray], { type: mimeType });
};

/**
 * 解析照片数据
 * @param {string|Array} photos - 照片数据
 * @returns {Array} 解析后的照片路径数组
 */
export const parsePhotos = (photos) => {
  if (!photos) return [];
  try {
    // 如果是数组，直接处理
    if (Array.isArray(photos)) {
      // 检查数组元素是否是字符串
      if (photos.length > 0 && typeof photos[0] === 'string') {
        // 直接返回数组，每个元素都是 Base64 编码的字符串
        return photos.map(photo => photo.startsWith('data:image/') ? photo : 'data:image/jpeg;base64,' + photo);
      } else {
        // 处理 Photo 对象列表
        return photos.map(photo => {
          if (photo.photoData) {
            // 如果 photoData 是字符串，直接使用
            if (typeof photo.photoData === 'string') {
              return photo.photoData.startsWith('data:image/') ? photo.photoData : 'data:image/jpeg;base64,' + photo.photoData;
            }
            // 如果 photoData 是对象（可能是 byte 数组），转换为 Base64 字符串
            else if (typeof photo.photoData === 'object' && photo.photoData.length) {
              // 转换为 Base64 字符串
              let base64String = '';
              for (let i = 0; i < photo.photoData.length; i++) {
                base64String += String.fromCharCode(photo.photoData[i]);
              }
              return 'data:image/jpeg;base64,' + base64String;
            }
          }
          return '';
        }).filter(Boolean);
      }
    } else if (typeof photos === 'string') {
      // 如果是字符串，尝试解析为 JSON
      try {
        const parsed = JSON.parse(photos);
        if (Array.isArray(parsed)) {
          return parsePhotos(parsed);
        }
      } catch (e) {
        // 如果不是 JSON，直接返回
        return [photos];
      }
    }
    return [];
  } catch (e) {
    console.error('Error parsing photos:', e);
    return [];
  }
};

/**
 * 处理表单数据中的图片
 * @param {FormData} formData - 表单数据对象
 * @param {Array} photos - 照片数组
 */
export const handleFormPhotos = (formData, photos) => {
  // 发送所有当前的图片（包括新上传的和原有的）
  for (let i = 0; i < photos.length; i++) {
    const photo = photos[i];
    if (photo.file) {
      // 新上传的图片
      formData.append('photos', photo.file);
    } else if (photo.preview) {
      // 原有的图片，需要重新编码发送
      const base64Data = photo.preview.replace(/^data:image\/[^;]+;base64,/, '');
      const blob = base64ToBlob(base64Data, 'image/jpeg');
      formData.append('photos', blob, `existing_photo_${i}.jpg`);
    }
  }
  
  // 没有图片时不发送 photos 参数，后端 required=false 会处理
};

/**
 * 清理 ID，确保是数字类型
 * @param {string|number} id - 原始 ID
 * @returns {number} 清理后的数字 ID
 */
export const cleanId = (id) => {
  const cleanIdStr = id.toString().replace(/[^0-9]/g, '');
  return parseInt(cleanIdStr);
};