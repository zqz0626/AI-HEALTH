import api from './api'
import apiPaths from '../utils/apiPaths'

const userService = {
  // 登录
  login: async (credentials) => {
    return api.post(apiPaths.user.login, credentials)
  },
  
  // 注册
  register: async (userData) => {
    return api.post(apiPaths.user.register, userData)
  },
  
  // 获取用户信息
  getUserInfo: async (username) => {
    return api.get(`${apiPaths.user.info}?username=${username}`)
  },
  
  // 更新用户信息
  updateUserInfo: async (userId, userData) => {
    // 后端使用 @RequestParam 接收参数，需要以 form-urlencoded 格式发送
    const params = new URLSearchParams()
    for (const key in userData) {
      if (userData.hasOwnProperty(key)) {
        const value = userData[key]
        // 避免将数字 0 错误地转为空字符串，同时跳过 undefined 值
        if (value !== null && value !== undefined) {
          params.append(key, value)
        }
      }
    }
    return api.put(apiPaths.user.update, params, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
  },
  
  // 修改密码
  changePassword: async (userId, passwordData) => {
    return api.post(apiPaths.user.changePassword, passwordData)
  },
  
  // 获取验证码
  getCaptcha: async () => {
    return api.get(apiPaths.captcha)
  }
}

export default userService