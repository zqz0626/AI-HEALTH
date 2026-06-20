// 统一错误处理工具

/**
 * 处理 API 错误
 * @param {Error} error - 错误对象
 * @param {Function} setErrorMessage - 设置错误消息的函数
 * @param {string} defaultMessage - 默认错误消息
 * @returns {string} 处理后的错误消息
 */
export const handleApiError = (error, setErrorMessage = null, defaultMessage = '操作失败，请稍后重试') => {
  let errorMessage = defaultMessage;
  
  if (error.response) {
    // 服务器返回错误状态码
    switch (error.response.status) {
      case 400:
        if (error.response.data && error.response.data.message) {
          errorMessage = error.response.data.message;
        } else if (error.response.data) {
          errorMessage = JSON.stringify(error.response.data);
        } else {
          errorMessage = '请求参数错误';
        }
        break;
      case 401:
        errorMessage = '未授权，请重新登录';
        // 清除本地存储的 token
        localStorage.removeItem('token');
        localStorage.removeItem('userId');
        localStorage.removeItem('username');
        localStorage.removeItem('email');
        // 跳转到登录页
        window.location.href = '/';
        break;
      case 403:
        errorMessage = '禁止访问';
        break;
      case 404:
        errorMessage = '请求的资源不存在';
        break;
      case 409:
        errorMessage = '资源冲突，可能已存在';
        break;
      case 500:
        errorMessage = '服务器内部错误';
        break;
      default:
        // 尝试从响应中获取错误消息
        if (error.response.data && error.response.data.message) {
          errorMessage = error.response.data.message;
        } else if (error.response.data) {
          errorMessage = JSON.stringify(error.response.data);
        } else if (error.response.statusText) {
          errorMessage = error.response.statusText;
        }
    }
  } else if (error.request) {
    // 请求已发出但没有收到响应
    errorMessage = '网络错误，无法连接到服务器';
  } else {
    // 请求配置出错
    errorMessage = error.message || defaultMessage;
  }
  
  // 如果提供了 setErrorMessage 函数，则设置错误消息
  if (setErrorMessage) {
    setErrorMessage(errorMessage);
  }
  
  // 打印错误日志
  console.error('API 错误:', error);
  
  return errorMessage;
};

/**
 * 处理表单验证错误
 * @param {Object} form - 表单对象
 * @param {Function} setErrorMessage - 设置错误消息的函数
 * @returns {boolean} 是否验证通过
 */
export const handleFormValidation = (form, setErrorMessage) => {
  // 基本验证逻辑
  if (!form.username) {
    setErrorMessage('请输入用户名');
    return false;
  }
  
  if (!form.password) {
    setErrorMessage('请输入密码');
    return false;
  }
  
  if (form.confirmPassword && form.password !== form.confirmPassword) {
    setErrorMessage('两次输入的密码不一致');
    return false;
  }
  
  if (form.email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(form.email)) {
      setErrorMessage('请输入有效的邮箱地址');
      return false;
    }
  }
  
  return true;
};

/**
 * 处理密码验证
 * @param {string} password - 密码
 * @param {Function} setErrorMessage - 设置错误消息的函数
 * @returns {boolean} 是否验证通过
 */
export const validatePassword = (password, setErrorMessage) => {
  if (password.length < 6) {
    setErrorMessage('密码长度至少为6位');
    return false;
  }
  
  const passwordRegex = /^[a-zA-Z0-9@_]+$/;
  if (!passwordRegex.test(password)) {
    setErrorMessage('密码只能包含字母、数字、@和_');
    return false;
  }
  
  return true;
};