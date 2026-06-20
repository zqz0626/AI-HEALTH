<template>
  <div class="login__container">
    <div class="login__theme-toggle-container">
      <ThemeToggle />
    </div>
    <div class="login__interactive-light-effects">
      <!-- 互动光影效果 -->
      <div class="login__light-circle login__light-circle--1"></div>
      <div class="login__light-circle login__light-circle--2"></div>
      <div class="login__light-circle login__light-circle--3"></div>
      <div class="login__light-circle login__light-circle--4"></div>
      <div class="login__light-circle login__light-circle--5"></div>
      <div class="login__light-circle login__light-circle--6"></div>
      <div class="login__light-circle login__light-circle--7"></div>
      <div class="login__light-circle login__light-circle--8"></div>
    </div>
    <div class="login__form">
      <!-- 登录/注册/忘记密码头部 -->
      <div class="form__header">
        <h2>{{ isLogin ? (isForgotPassword ? '忘记密码' : '登录') : '注册' }}</h2>
      </div>
      <!-- 错误信息显示 -->
      <div v-if="errorMessage" class="form__error">
        {{ errorMessage }}
      </div>
      
      <!-- 登录表单 -->
      <form v-if="isLogin && !isForgotPassword" @submit.prevent="handleSubmit" class="form__content">
        <div class="form__group">
          <label for="username" class="form__label">用户名</label>
          <div class="form__input-container">
            <span class="form__input-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                <circle cx="12" cy="7" r="4"></circle>
              </svg>
            </span>
            <input type="text" id="username" v-model="form.username" required class="form__input" placeholder="请输入用户名">
          </div>
        </div>
        <div class="form__group">
          <label for="password" class="form__label">密码</label>
          <div class="form__input-container">
            <span class="form__input-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
              </svg>
            </span>
            <input :type="showPassword ? 'text' : 'password'" id="password" v-model="form.password" required class="form__input" placeholder="请输入密码">
            <span class="form__input-icon form__input-icon--right" @click="showPassword = !showPassword">
              <svg v-if="!showPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                <circle cx="12" cy="12" r="4"></circle>
                <circle cx="12" cy="12" r="2"></circle>
                <line x1="18" y1="6" x2="6" y2="18"></line>
              </svg>
              <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                <circle cx="12" cy="12" r="4"></circle>
                <circle cx="12" cy="12" r="2"></circle>
              </svg>
            </span>
          </div>
        </div>
        <div class="form__group">
          <label for="captcha" class="form__label">验证码</label>
          <div class="form__captcha-container">
            <div class="form__input-container form__captcha-input">
              <span class="form__input-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                  <polyline points="14,2 14,8 20,8"></polyline>
                  <line x1="16" y1="13" x2="8" y2="13"></line>
                  <line x1="16" y1="17" x2="8" y2="17"></line>
                  <polyline points="10,9 9,9 8,9"></polyline>
                </svg>
              </span>
              <input type="text" id="captcha" v-model="form.captcha" required class="form__input" placeholder="请输入验证码">
            </div>
            <div class="form__captcha-image" @click="refreshCaptcha">
              <img :src="captchaUrl" alt="验证码" class="form__captcha-img">
            </div>
          </div>
        </div>
        <button type="submit" class="btn--submit">登录</button>
      </form>
      
      <!-- 注册表单 -->
      <form v-else-if="!isLogin && !isForgotPassword" @submit.prevent="handleSubmit" class="form__content">
        <div class="form__group">
          <label for="username" class="form__label">用户名</label>
          <div class="form__input-container">
            <span class="form__input-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                <circle cx="12" cy="7" r="4"></circle>
              </svg>
            </span>
            <input type="text" id="username" v-model="form.username" required class="form__input" placeholder="请输入用户名">
          </div>
        </div>
        <div class="form__group">
          <label for="password" class="form__label">密码</label>
          <div class="form__input-container">
            <span class="form__input-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
              </svg>
            </span>
            <input :type="showPassword ? 'text' : 'password'" id="password" v-model="form.password" required class="form__input" placeholder="请输入密码">
            <span class="form__input-icon form__input-icon--right" @click="showPassword = !showPassword">
              <svg v-if="!showPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                <circle cx="12" cy="12" r="4"></circle>
                <circle cx="12" cy="12" r="2"></circle>
                <line x1="18" y1="6" x2="6" y2="18"></line>
              </svg>
              <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                <circle cx="12" cy="12" r="4"></circle>
                <circle cx="12" cy="12" r="2"></circle>
              </svg>
            </span>
          </div>
        </div>
        <div class="form__group">
          <label for="confirmPassword" class="form__label">确认密码</label>
          <div class="form__input-container">
            <span class="form__input-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
              </svg>
            </span>
            <input :type="showConfirmPassword ? 'text' : 'password'" id="confirmPassword" v-model="form.confirmPassword" required class="form__input" placeholder="请再次输入密码">
            <span class="form__input-icon form__input-icon--right" @click="showConfirmPassword = !showConfirmPassword">
              <svg v-if="!showConfirmPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                <circle cx="12" cy="12" r="4"></circle>
                <circle cx="12" cy="12" r="2"></circle>
                <line x1="18" y1="6" x2="6" y2="18"></line>
              </svg>
              <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                <circle cx="12" cy="12" r="4"></circle>
                <circle cx="12" cy="12" r="2"></circle>
              </svg>
            </span>
          </div>
        </div>
        <div class="form__group">
          <label for="email" class="form__label">邮箱 (选填)</label>
          <div class="form__input-container">
            <span class="form__input-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
                <polyline points="22,6 12,13 2,6"></polyline>
              </svg>
            </span>
            <input type="email" id="email" v-model="form.email" class="form__input" placeholder="请输入邮箱">
          </div>
        </div>
        <div class="form__group">
          <label for="captcha" class="form__label">验证码</label>
          <div class="form__captcha-container">
            <div class="form__input-container form__captcha-input">
              <span class="form__input-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                  <polyline points="14,2 14,8 20,8"></polyline>
                  <line x1="16" y1="13" x2="8" y2="13"></line>
                  <line x1="16" y1="17" x2="8" y2="17"></line>
                  <polyline points="10,9 9,9 8,9"></polyline>
                </svg>
              </span>
              <input type="text" id="captcha" v-model="form.captcha" required class="form__input" placeholder="请输入验证码">
            </div>
            <div class="form__captcha-image" @click="refreshCaptcha">
              <img :src="captchaUrl" alt="验证码" class="form__captcha-img">
            </div>
          </div>
        </div>
        <button type="submit" class="btn--submit">注册</button>
      </form>
      
      <!-- 忘记密码表单 -->
      <div v-else-if="isForgotPassword" class="form__content">
        <!-- 步骤1：输入用户名 -->
        <div v-if="forgotPasswordStep === 1" class="login__forgot-password-step">
          <div class="form__group">
            <label class="form__label">用户名</label>
            <div class="form__input-container">
              <span class="form__input-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                  <circle cx="12" cy="7" r="4"></circle>
                </svg>
              </span>
              <input type="text" v-model="forgotPasswordForm.username" class="form__input" placeholder="请输入用户名">
            </div>
          </div>
          <div class="form__actions">
            <button @click="getSecurityQuestion" class="btn--submit" :disabled="!forgotPasswordForm.username">
              下一步
            </button>
          </div>
        </div>
        
        <!-- 步骤2：回答密保问题 -->
        <div v-if="forgotPasswordStep === 2" class="login__forgot-password-step">
          <div class="form__group">
            <label class="form__label">密保问题</label>
            <div class="form__question-text">
              {{ securityQuestion }}
            </div>
          </div>
          <div class="form__group">
            <label class="form__label">答案</label>
            <div class="form__input-container">
              <span class="form__input-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
                </svg>
              </span>
              <input type="text" v-model="forgotPasswordForm.securityAnswer" class="form__input" placeholder="请输入答案">
            </div>
          </div>
          <div class="form__group">
            <label class="form__label">新密码</label>
            <div class="form__input-container">
              <span class="form__input-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                </svg>
              </span>
              <input :type="showNewPassword ? 'text' : 'password'" v-model="forgotPasswordForm.newPassword" class="form__input" placeholder="请输入新密码">
              <span class="form__input-icon form__input-icon--right" @click="showNewPassword = !showNewPassword">
                <svg v-if="!showNewPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                  <circle cx="12" cy="12" r="4"></circle>
                  <circle cx="12" cy="12" r="2"></circle>
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                </svg>
                <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                  <circle cx="12" cy="12" r="4"></circle>
                  <circle cx="12" cy="12" r="2"></circle>
                </svg>
              </span>
            </div>
          </div>
          <div class="form__group">
            <label class="form__label">确认新密码</label>
            <div class="form__input-container">
              <span class="form__input-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                </svg>
              </span>
              <input :type="showConfirmNewPassword ? 'text' : 'password'" v-model="forgotPasswordForm.confirmNewPassword" class="form__input" placeholder="请再次输入新密码">
              <span class="form__input-icon form__input-icon--right" @click="showConfirmNewPassword = !showConfirmNewPassword">
                <svg v-if="!showConfirmNewPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                  <circle cx="12" cy="12" r="4"></circle>
                  <circle cx="12" cy="12" r="2"></circle>
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                </svg>
                <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                  <circle cx="12" cy="12" r="4"></circle>
                  <circle cx="12" cy="12" r="2"></circle>
                </svg>
              </span>
            </div>
          </div>
          <div class="form__actions">
            <button @click="resetPassword" class="btn--submit" :disabled="!forgotPasswordForm.securityAnswer || !forgotPasswordForm.newPassword || !forgotPasswordForm.confirmNewPassword">
              重置密码
            </button>
          </div>
        </div>
      </div>
      
      <!-- 表单底部 -->
      <div v-if="!isForgotPassword" class="form__footer">
        <p class="form__toggle-text">
          {{ isLogin ? '没有账号？' : '已有账号？' }}
          <button @click="isLogin = !isLogin; isForgotPassword = false" class="form__toggle-btn">{{ isLogin ? '立即注册' : '立即登录' }}</button>
        </p>
        <p v-if="isLogin" class="form__toggle-text">
          忘记密码？
          <button @click="isForgotPassword = true; isLogin = true" class="form__toggle-btn">立即找回</button>
        </p>
      </div>
      
      <!-- 忘记密码表单底部 -->
      <div v-else class="form__footer">
        <p class="form__toggle-text">
          想起密码了？
          <button @click="isForgotPassword = false; isLogin = true" class="form__toggle-btn">返回登录</button>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTheme } from '../../composables/useTheme'
import { useHealthStore } from '../../stores/healthStore'
import apiPaths from '../../utils/apiPaths'
import healthService from '../../services/healthService'
import { handleApiError, handleFormValidation, validatePassword } from '../../utils/errorHandler'

const { isDarkTheme } = useTheme()
import ThemeToggle from './ThemeToggle.vue'

const router = useRouter()
const healthStore = useHealthStore()
const isLogin = ref(true)
const isForgotPassword = ref(false)
const form = ref({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  captcha: ''
})
const captchaUrl = ref('')
const captchaToken = ref('')
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const errorMessage = ref('')

// 忘记密码相关
const forgotPasswordStep = ref(1)
const securityQuestion = ref('')
const showNewPassword = ref(false)
const showConfirmNewPassword = ref(false)
const forgotPasswordForm = ref({
  username: '',
  securityAnswer: '',
  newPassword: '',
  confirmNewPassword: ''
})

// 设置错误消息并自动消失
const setErrorMessage = (message) => {
  errorMessage.value = message
  // 1秒后自动清除错误消息
  setTimeout(() => {
    errorMessage.value = ''
  }, 1000)
}

// 判断是否为新用户（从未填写过资料、今天刚注册）
const checkIsNewUser = (user) => {
  // 如果注册日期不是今天，说明是老用户
  if (user.registrationDate) {
    const regDate = new Date(user.registrationDate)
    const today = new Date()
    // 比较日期（忽略时间）
    const regDay = new Date(regDate.getFullYear(), regDate.getMonth(), regDate.getDate())
    const todayDay = new Date(today.getFullYear(), today.getMonth(), today.getDate())
    if (regDay < todayDay) {
      return false // 注册日期在今天之前 → 老用户
    }
  }
  
  // 如果用户已填写基本资料（身高、体重、性别任一不为空），说明不是全新用户
  if (user.height || user.weight || user.gender || user.bodyFatPercentage || user.lifestyle || user.city || user.birthDate) {
    return false
  }
  
  // 真正的新用户：今天注册且未填写任何资料
  return true
}

// 加载AI助手设置
const loadAiAssistantSettings = async (username) => {
  try {
    const response = await healthService.aiAssistantSettings.get(username)
    if (response) {
      // 保存AI助手设置到localStorage
      localStorage.setItem('aiAssistantName', response.name || 'AI小助手')
      localStorage.setItem('aiAssistantAvatarType', response.avatarType || 'icon')
      localStorage.setItem('aiAssistantPersonality', response.personality || '温柔')

      // 处理头像数据
      if (response.avatarData) {
        const contentType = response.avatarContentType || 'image/jpeg'
        const avatarUrl = `data:${contentType};base64,${response.avatarData}`
        localStorage.setItem('aiAssistantAvatarUrl', avatarUrl)
      } else {
        localStorage.setItem('aiAssistantAvatarUrl', '')
      }

      console.debug('AI助手设置加载成功:', response.name)
    }
  } catch (error) {
    // 加载失败时使用默认值
    console.debug('AI助手设置加载失败，使用默认值:', error)
    localStorage.setItem('aiAssistantName', 'AI小助手')
    localStorage.setItem('aiAssistantAvatarType', 'icon')
    localStorage.setItem('aiAssistantAvatarUrl', '')
    localStorage.setItem('aiAssistantPersonality', '温柔')
  }
}

// 清空所有用户相关的localStorage数据
const clearUserLocalStorage = () => {
  // 用户基本信息
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('email')

  // AI助手对话相关（保留设置，只清除对话状态）
  localStorage.removeItem('aiAssistantCurrentChat')
  localStorage.removeItem('aiAssistantCurrentChatId')
  localStorage.removeItem('aiAssistantChatUser')
  // 注意：不删除 aiAssistantName, aiAssistantAvatarType, aiAssistantAvatarUrl, aiAssistantPersonality
  // 这些设置会在登录后重新加载

  // 健康分析相关
  localStorage.removeItem('aiAnalysis')
  localStorage.removeItem('skipDeleteConfirm')
  localStorage.removeItem('skipDeleteConfirmUsername')

  // 主题设置保留（不删除）
  // localStorage.removeItem('theme')
}

// 生成图片验证码
const refreshCaptcha = async () => {
  try {
    // 使用随机参数避免缓存
    const timestamp = new Date().getTime()
    const response = await fetch(`http://localhost:8080${apiPaths.captcha}?timestamp=${timestamp}`, {
      method: 'GET',
      credentials: 'include'
    })
    
    if (response.ok) {
      const result = await response.json()
      if (result.success && result.data && result.data.captcha) {
        captchaUrl.value = result.data.captcha
        captchaToken.value = result.data.token || ''
      } else {
        console.error('Failed to get captcha:', result.message)
        setErrorMessage('获取验证码失败')
      }
    } else {
      console.error('Failed to get captcha:', response.status)
      setErrorMessage('获取验证码失败')
    }
  } catch (error) {
    console.error('Error getting captcha:', error)
    setErrorMessage('获取验证码失败')
  }
}

// 鼠标移动互动效果
const handleMouseMove = (e) => {
  const lightEffects = document.querySelector('.interactive-light-effects')
  if (!lightEffects) return
  
  const lights = lightEffects.querySelectorAll('.light-circle')
  const mouseX = e.clientX / window.innerWidth
  const mouseY = e.clientY / window.innerHeight
  
  lights.forEach((light, index) => {
    // 增加移动幅度，使互动更明显
    const speed = (index + 1) * 0.1
    const x = (mouseX - 0.5) * speed * 100
    const y = (mouseY - 0.5) * speed * 100
    
    // 添加缩放效果，增强互动感
    const scale = 1 + Math.abs((mouseX - 0.5) * 0.2)
    
    light.style.transform = `translate(${x}px, ${y}px) scale(${scale})`
    
    // 添加透明度变化效果
    const opacity = 0.2 + Math.abs((mouseX - 0.5) * 0.3)
    light.style.opacity = opacity
  })
}

// 初始化验证码和鼠标事件
onMounted(() => {
  // 初始化主题模式
  // 主题已经在 main.js 中初始化
  
  refreshCaptcha()
  window.addEventListener('mousemove', handleMouseMove)
})

// 清理事件监听器
onUnmounted(() => {
  window.removeEventListener('mousemove', handleMouseMove)
})

// 获取密保问题
const getSecurityQuestion = async () => {
  try {
    const response = await fetch(`http://localhost:8080${apiPaths.user.securityQuestion}?username=${encodeURIComponent(forgotPasswordForm.value.username)}`, {
      method: 'GET',
      credentials: 'include'
    })

    if (response.ok) {
      const result = await response.json()
      if (result.hasSecurityQuestion) {
        securityQuestion.value = result.securityQuestion
        forgotPasswordStep.value = 2
      } else {
        // 用户未设置密保，提示并退回注册页面
        setErrorMessage('当前用户没有设置密保，无法修改密码')
        setTimeout(() => {
          // 重置忘记密码状态，退回注册页面
          isForgotPassword.value = false
          forgotPasswordStep.value = 1
          isLogin.value = false  // 切换到注册模式
          forgotPasswordForm.value = {
            username: '',
            securityAnswer: '',
            newPassword: '',
            confirmNewPassword: ''
          }
          securityQuestion.value = ''
        }, 2000)
      }
    } else {
      const errorText = await response.text()
      setErrorMessage(errorText || '获取密保问题失败')
    }
  } catch (error) {
    handleApiError(error, setErrorMessage, '获取密保问题失败')
  }
}

// 重置密码
const resetPassword = async () => {
  // 验证新密码和确认密码是否一致
  if (forgotPasswordForm.value.newPassword !== forgotPasswordForm.value.confirmNewPassword) {
    setErrorMessage('两次输入的密码不一致')
    return
  }
  
  // 验证密码
  if (!validatePassword(forgotPasswordForm.value.newPassword, setErrorMessage)) {
    return
  }
  
  try {
    const response = await fetch(`http://localhost:8080${apiPaths.user.resetPassword}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({
        username: forgotPasswordForm.value.username,
        securityAnswer: forgotPasswordForm.value.securityAnswer,
        newPassword: forgotPasswordForm.value.newPassword
      })
    })
    
    if (response.ok) {
      setErrorMessage('密码重置成功，请使用新密码登录')
      // 重置表单并返回登录页
      setTimeout(() => {
        isForgotPassword.value = false
        forgotPasswordStep.value = 1
        forgotPasswordForm.value = {
          username: '',
          securityAnswer: '',
          newPassword: '',
          confirmNewPassword: ''
        }
        securityQuestion.value = ''
      }, 1000)
    } else {
      const errorText = await response.text()
      setErrorMessage(errorText || '密码重置失败')
    }
  } catch (error) {
    handleApiError(error, setErrorMessage, '密码重置失败')
  }
}

const handleSubmit = async () => {
  try {
    // 表单验证
    if (!form.value.username) {
      setErrorMessage('请输入用户名')
      return
    }
    
    if (!form.value.password) {
      setErrorMessage('请输入密码')
      return
    }
    
    // 验证密码长度不小于6位（仅注册时）
    if (!isLogin.value && !validatePassword(form.value.password, setErrorMessage)) {
      return
    }

    if (!isLogin.value && !form.value.confirmPassword) {
      setErrorMessage('请输入确认密码')
      return
    }
    
    if (!isLogin.value && form.value.password !== form.value.confirmPassword) {
      setErrorMessage('两次输入的密码不一致，请重新输入')
      return
    }
    
    if (!form.value.captcha) {
      setErrorMessage('请输入验证码')
      return
    }
    
    // 邮箱格式验证（如果填写了邮箱）
    if (form.value.email) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      if (!emailRegex.test(form.value.email)) {
        setErrorMessage('请输入有效的邮箱地址')
        return
      }
    }
    
    const url = `http://localhost:8080${isLogin.value ? apiPaths.user.login : apiPaths.user.register}`
    
    const method = 'POST'
    let body = null
    let headers = {
      'Accept': 'application/json'
    }
    
    // 统一使用application/json格式发送请求
    body = JSON.stringify({
      username: form.value.username,
      password: form.value.password,
      email: form.value.email,
      captcha: form.value.captcha,
      captchaToken: captchaToken.value
    })
    headers['Content-Type'] = 'application/json'
    
    try {
      const response = await fetch(url, {
        method,
        headers,
        body,
        credentials: 'include'
      })
      
      if (response.ok) {
        const user = await response.json()
        // 登录前清空所有用户相关的localStorage数据
        clearUserLocalStorage()

        localStorage.setItem('token', user.token) // 使用后端返回的真实token
        localStorage.setItem('userId', user.id)
        localStorage.setItem('username', user.username)
        localStorage.setItem('email', user.email || '')

        // 判断是否为新用户：检查注册日期和基本资料是否已填写
        const isNewUser = checkIsNewUser(user)
        if (!isNewUser) {
          localStorage.setItem('onboardingCompleted', 'true')
        }

        // 加载AI助手设置（头像和名字）
        await loadAiAssistantSettings(user.username)

        healthStore.clearAiAnalysis()
        router.push('/dashboard')
      } else {
        try {
          const responseText = await response.text()
          try {
            const errorJson = JSON.parse(responseText)
            // 直接使用后端返回的错误信息
            setErrorMessage(errorJson.message || (isLogin.value ? '登录失败，请检查用户名和密码是否正确' : '注册失败，请检查输入信息是否完整'))
          } catch (jsonError) {
            // 直接显示后端返回的错误信息
            setErrorMessage(responseText || (isLogin.value ? '登录失败，请检查用户名和密码是否正确' : '注册失败，请检查输入信息是否完整'))
          }
        } catch (e) {
          setErrorMessage(isLogin.value ? '登录失败，请检查用户名和密码是否正确' : '注册失败，请检查输入信息是否完整')
        }
        refreshCaptcha()
      }
    } catch (error) {
      handleApiError(error, setErrorMessage, isLogin.value ? '登录失败' : '注册失败')
      refreshCaptcha()
    }
  } catch (error) {
    handleApiError(error, setErrorMessage, '操作失败')
    refreshCaptcha()
  }
}
</script>