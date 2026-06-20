import { useUserStore } from '../stores/userStore'
import { useRouter } from 'vue-router'

export function useAuth() {
  const userStore = useUserStore()
  const router = useRouter()

  // 登录
  const login = async (credentials) => {
    try {
      await userStore.login(credentials)
      router.push('/dashboard')
      return true
    } catch (error) {
      console.error('Login failed:', error)
      return false
    }
  }

  // 注册
  const register = async (userData) => {
    try {
      await userStore.register(userData)
      return true
    } catch (error) {
      console.error('Registration failed:', error)
      return false
    }
  }

  // 登出
  const logout = () => {
    userStore.logout()
    router.push('/')
  }

  // 获取用户信息
  const getUserInfo = async () => {
    try {
      return await userStore.getUserInfo()
    } catch (error) {
      console.error('Failed to get user info:', error)
      return null
    }
  }

  // 更新用户信息
  const updateUserInfo = async (userData) => {
    try {
      return await userStore.updateUserInfo(userData)
    } catch (error) {
      console.error('Failed to update user info:', error)
      return null
    }
  }

  // 修改密码
  const changePassword = async (passwordData) => {
    try {
      return await userStore.changePassword(passwordData)
    } catch (error) {
      console.error('Failed to change password:', error)
      return false
    }
  }

  return {
    login,
    register,
    logout,
    getUserInfo,
    updateUserInfo,
    changePassword,
    isLoggedIn: userStore.isLoggedIn,
    user: userStore.user
  }
}