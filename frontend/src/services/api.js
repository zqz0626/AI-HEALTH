import axios from 'axios'

// 清空所有用户相关的localStorage数据
const clearUserLocalStorage = () => {
  // 用户基本信息
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('email')
  localStorage.removeItem('avatar')
  localStorage.removeItem('title')

  // AI助手相关
  localStorage.removeItem('aiAssistantCurrentChat')
  localStorage.removeItem('aiAssistantCurrentChatId')
  localStorage.removeItem('aiAssistantChatUser')
  localStorage.removeItem('aiAssistantName')
  localStorage.removeItem('aiAssistantAvatarType')
  localStorage.removeItem('aiAssistantAvatarUrl')
  localStorage.removeItem('aiAssistantPersonality')

  // 健康分析相关
  localStorage.removeItem('aiAnalysis')
  localStorage.removeItem('skipDeleteConfirm')
  localStorage.removeItem('skipDeleteConfirmUsername')

  // 主题设置保留（不删除）
  // localStorage.removeItem('theme')
}

// 创建 axios 实例
const api = axios.create({
  baseURL: 'http://localhost:8080', // 后端 API 基础路径
  timeout: 120000, // 请求超时时间设置为120秒，给AI处理足够时间
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 从 localStorage 获取 token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    } else {
      // 对于AI小助手相关接口，允许无token访问
      const aiAssistantPaths = ['/api/v1/ai-assistant/status', '/api/v1/ai-assistant/chat', '/api/v1/ai-assistant/history']
      const isAiAssistantPath = aiAssistantPaths.some(path => config.url.includes(path))

      if (!isAiAssistantPath) {
        // 如果不是AI小助手相关路径且没有token，清空数据并跳转到登录页
        clearUserLocalStorage()
        window.location.href = '/'
      }
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      // 服务器返回错误状态码
      switch (error.response.status) {
        case 401:
          // 未授权，清空数据并跳转到登录页
          clearUserLocalStorage()
          window.location.href = '/'
          break
        case 403:
          // 禁止访问，清空数据并跳转到登录页
          clearUserLocalStorage()
          window.location.href = '/'
          break
        case 404:
          // 资源不存在
          break
        case 500:
          // 服务器错误
          break
        default:
          // 请求失败
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      // 检查是否是超时错误
      if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
        // 请求超时，不退出登录，只提示用户
        console.warn('请求超时，请稍后重试')
      } else {
        // 真正的网络断开或服务器无响应，清空数据并跳转到登录页
        clearUserLocalStorage()
        window.location.href = '/'
      }
    } else {
      // 请求配置出错
    }
    return Promise.reject(error)
  }
)

export default api