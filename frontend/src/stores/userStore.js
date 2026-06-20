/**
 * 用户状态管理
 * 负责管理用户的登录状态、用户信息等
 */
import { defineStore } from 'pinia'
import userService from '../services/userService'
import { useHealthStore } from './healthStore'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    token: localStorage.getItem('token') || null,
    userId: localStorage.getItem('userId') || null,
    username: localStorage.getItem('username') || null,
    loading: false,
    error: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userInfo: (state) => state.user
  },

  actions: {
    // 登录
    async login(credentials) {
      this.loading = true
      this.error = null
      try {
        const response = await userService.login(credentials)
        this.token = response.token
        this.userId = response.id
        this.username = response.username
        localStorage.setItem('token', response.token)
        localStorage.setItem('userId', response.id)
        localStorage.setItem('username', response.username)
        
        // 重置健康分析状态，确保每次登录后都是初始状态
        const healthStore = useHealthStore()
        healthStore.clearAiAnalysis()
        
        await this.getUserInfo()
        return response
      } catch (error) {
        this.error = error.message || '登录失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 注册
    async register(userData) {
      this.loading = true
      this.error = null
      try {
        const response = await userService.register(userData)
        return response
      } catch (error) {
        this.error = error.message || '注册失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 获取用户信息
    async getUserInfo() {
      if (!this.username) return

      this.loading = true
      this.error = null
      try {
        const userInfo = await userService.getUserInfo(this.username)
        this.user = userInfo
        return userInfo
      } catch (error) {
        this.error = error.message || '获取用户信息失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 更新用户信息
    async updateUserInfo(userData) {
      if (!this.userId) return
      
      this.loading = true
      this.error = null
      try {
        // 确保 id 包含在请求数据中
        const dataWithId = { id: this.userId, ...userData }
        const updatedUser = await userService.updateUserInfo(this.userId, dataWithId)
        this.user = updatedUser
        return updatedUser
      } catch (error) {
        this.error = error.message || '更新用户信息失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 修改密码
    async changePassword(passwordData) {
      if (!this.userId) return
      
      this.loading = true
      this.error = null
      try {
        const response = await userService.changePassword(this.userId, passwordData)
        return response
      } catch (error) {
        this.error = error.message || '修改密码失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 登出
    logout() {
      this.user = null
      this.token = null
      this.userId = null
      this.username = null
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('username')
    }
  }
})