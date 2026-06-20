<template>
  <Layout title="设置">
    <div class="settings__content">
      <div class="settings__container">
        <!-- 外观设置 -->
        <div class="settings__section">
          <div class="settings__section-header">
            <div class="settings__section-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="3"></circle>
                <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path>
              </svg>
            </div>
            <div class="settings__section-header-content">
              <h3 class="settings__section-title">外观设置</h3>
              <p class="settings__section-hint">自定义您的应用外观</p>
            </div>
          </div>
          <div class="settings__section-content">
          <div class="settings__setting-item">
            <label class="settings__setting-label">主题颜色</label>
            <div class="settings__theme-color-picker">
              <div 
                v-for="(color, index) in themeColors" 
                :key="index"
                class="settings__color-option-wrapper"
                :style="{ '--color-value': color.value }"
              >
                <div 
                  class="settings__color-option"
                  :class="{ 'settings__color-option--active': currentThemeColor === color.value }"
                  :style="{ backgroundColor: color.value }"
                  @click="selectTheme(color.value)"
                >
                  <div v-if="currentThemeColor === color.value" class="settings__color-check">
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="20 6 9 17 4 12"></polyline>
                    </svg>
                  </div>
                </div>
                <span class="settings__color-name">{{ color.name }}</span>
              </div>
            </div>
          </div>
          <div class="settings__setting-item">
            <label class="settings__setting-label">主题模式</label>
            <div class="settings__theme-mode-selector">
              <div 
                class="settings__mode-option" 
                :class="{ 'settings__mode-option--active': themeMode === 'light' }"
                @click="selectThemeMode('light')"
              >
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="12" cy="12" r="5"></circle>
                  <line x1="12" y1="1" x2="12" y2="3"></line>
                  <line x1="12" y1="21" x2="12" y2="23"></line>
                  <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"></line>
                  <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"></line>
                  <line x1="1" y1="12" x2="3" y2="12"></line>
                  <line x1="21" y1="12" x2="23" y2="12"></line>
                  <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"></line>
                  <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"></line>
                </svg>
                <span>日间模式</span>
              </div>
              <div 
                class="settings__mode-option" 
                :class="{ 'settings__mode-option--active': themeMode === 'night' }"
                @click="selectThemeMode('night')"
              >
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"></path>
                </svg>
                <span>夜间模式</span>
              </div>
            </div>
          </div>
          </div>
        </div>
        
        <!-- 账户管理 -->
        <div class="settings__section">
          <div class="settings__section-header">
            <div class="settings__section-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                <circle cx="9" cy="7" r="4"></circle>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
              </svg>
            </div>
            <div class="settings__section-header-content">
              <h3 class="settings__section-title">账户管理</h3>
              <p class="settings__section-hint">管理您的账户设置</p>
            </div>
          </div>
          <div class="settings__section-content">
            <div v-if="errorMessage" class="settings__error-message">{{ errorMessage }}</div>
            <div v-if="successMessage" class="settings__success-message">{{ successMessage }}</div>
            
            <div class="settings__account-actions">
              <button @click="showChangePasswordModal = true" class="settings__btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                </svg>
                <span>修改密码</span>
              </button>
              <button @click="showSecurityQuestionModal = true" class="settings__btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="12" cy="12" r="10"></circle>
                  <line x1="12" y1="16" x2="12" y2="12"></line>
                  <line x1="12" y1="8" x2="12.01" y2="8"></line>
                </svg>
                <span>密保问题</span>
              </button>
              <button @click="logout" class="settings__btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                  <polyline points="16 17 21 12 16 7"></polyline>
                  <line x1="21" y1="12" x2="9" y2="12"></line>
                </svg>
                <span>退出登录</span>
              </button>
              <button @click="deleteAccount" class="settings__btn-danger">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="3 6 5 6 21 6"></polyline>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                  <line x1="10" y1="11" x2="10" y2="17"></line>
                  <line x1="14" y1="11" x2="14" y2="17"></line>
                </svg>
                <span>注销账号</span>
              </button>
            </div>
            

            

          </div>
        </div>
      </div>
    </div>
    
    <!-- 修改密码模态框 -->
    <div v-if="showChangePasswordModal" class="modal__overlay" @click="closeChangePasswordModal">
      <div class="delete-modal__container" @click.stop>
        <div class="delete-modal__header">
          <h3>修改密码</h3>
        </div>
        <div class="delete-modal__body" style="padding: 16px;">
          <div v-if="modalErrorMessage" class="settings__modal-error-message" style="margin-bottom: 12px;">{{ modalErrorMessage }}</div>
          <div v-if="modalSuccessMessage" class="settings__modal-success-message" style="margin-bottom: 12px;">{{ modalSuccessMessage }}</div>
          <!-- 隐藏字段用于捕获自动填充 -->
          <input type="text" style="display: none;" autocomplete="username">
          <input type="password" style="display: none;" autocomplete="current-password">
          
          <div class="settings__form-grid" style="gap: 8px !important;">
            <div class="settings__form-group" style="margin-bottom: 4px !important;">
              <label for="oldPassword" class="settings__label" style="margin-bottom: 4px !important;">当前密码</label>
              <div class="settings__input-container">
                <input 
                  :type="showOldPassword ? 'text' : 'password'" 
                  id="oldPassword" 
                  v-model="oldPassword" 
                  class="settings__input"
                  placeholder="请输入当前密码"
                  autocomplete="new-password"
                  name="current-password"
                >
                <button type="button" class="settings__input-icon-btn" @click="showOldPassword = !showOldPassword">
                  <svg v-if="!showOldPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                  </svg>
                </button>
              </div>
            </div>
            <div class="settings__form-group" style="margin-bottom: 4px !important;">
              <label for="newPassword" class="settings__label" style="margin-bottom: 4px !important;">新密码</label>
              <div class="settings__input-container">
                <input 
                  :type="showNewPassword ? 'text' : 'password'" 
                  id="newPassword" 
                  v-model="newPassword" 
                  class="settings__input"
                  placeholder="请输入新密码"
                  autocomplete="new-password"
                  name="new-password"
                >
                <button type="button" class="settings__input-icon-btn" @click="showNewPassword = !showNewPassword">
                  <svg v-if="!showNewPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                  </svg>
                </button>
              </div>
            </div>
            <div class="settings__form-group" style="margin-bottom: 4px !important;">
              <label for="confirmNewPassword" class="settings__label" style="margin-bottom: 4px !important;">确认新密码</label>
              <div class="settings__input-container">
                <input 
                  :type="showConfirmPassword ? 'text' : 'password'" 
                  id="confirmNewPassword" 
                  v-model="confirmNewPassword" 
                  class="settings__input"
                  placeholder="请再次输入新密码"
                  autocomplete="new-password"
                  name="confirm-new-password"
                >
                <button type="button" class="settings__input-icon-btn" @click="showConfirmPassword = !showConfirmPassword">
                  <svg v-if="!showConfirmPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                  </svg>
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="delete-modal__footer">
          <button @click="closeChangePasswordModal" class="delete-modal__btn delete-modal__btn--cancel">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
            <span>取消</span>
          </button>
          <button 
            @click="changePassword" 
            class="delete-modal__btn delete-modal__btn--delete"
            :disabled="isLoading"
          >
            <span v-if="isLoading" class="settings__loading-spinner"></span>
            <span v-else>修改密码</span>
          </button>
        </div>
      </div>
    </div>
    
    <!-- 密保问题模态框 -->
    <div v-if="showSecurityQuestionModal" class="modal__overlay" @click="closeSecurityQuestionModal">
      <div class="delete-modal__container" @click.stop>
        <div class="delete-modal__header">
          <h3>密保问题</h3>
        </div>
        <div class="delete-modal__body" style="padding: 16px;">
          <div v-if="modalErrorMessage" class="settings__modal-error-message" style="margin-bottom: 12px;">{{ modalErrorMessage }}</div>
          <div v-if="modalSuccessMessage" class="settings__modal-success-message" style="margin-bottom: 12px;">{{ modalSuccessMessage }}</div>
          
          <div class="settings__form-grid" style="gap: 8px !important;">
            <div class="settings__form-group" style="margin-bottom: 4px !important;">
              <label for="securityPassword" class="settings__label" style="margin-bottom: 4px !important;">当前密码</label>
              <div class="settings__input-container">
                <input 
                  :type="showSecurityPassword ? 'text' : 'password'" 
                  id="securityPassword" 
                  v-model="securityPassword" 
                  class="settings__input"
                  placeholder="请输入当前密码以确认"
                >
                <button type="button" class="settings__input-icon-btn" @click="showSecurityPassword = !showSecurityPassword">
                  <svg v-if="!showSecurityPassword" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"></path>
                    <circle cx="12" cy="12" r="4"></circle>
                  </svg>
                </button>
              </div>
            </div>
            <div class="settings__form-group" style="margin-bottom: 4px !important;">
              <label for="securityQuestion" class="settings__label" style="margin-bottom: 4px !important;">密保问题</label>
              <div class="settings__input-container">
                <input 
                  type="text" 
                  id="securityQuestion" 
                  v-model="securityQuestion" 
                  class="settings__input"
                  placeholder="请输入密保问题"
                >
              </div>
            </div>
            <div class="settings__form-group" style="margin-bottom: 4px !important;">
              <label for="securityAnswer" class="settings__label" style="margin-bottom: 4px !important;">密保答案</label>
              <div class="settings__input-container">
                <input 
                  type="text" 
                  id="securityAnswer" 
                  v-model="securityAnswer" 
                  class="settings__input"
                  placeholder="请输入密保答案"
                >
              </div>
            </div>
          </div>
        </div>
        <div class="delete-modal__footer">
          <button @click="closeSecurityQuestionModal" class="delete-modal__btn delete-modal__btn--cancel">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
            <span>取消</span>
          </button>
          <button 
            @click="setSecurityQuestion" 
            class="delete-modal__btn delete-modal__btn--delete"
            :disabled="isLoading"
          >
            <span v-if="isLoading" class="settings__loading-spinner"></span>
            <span v-else>设置密保问题</span>
          </button>
        </div>
      </div>
    </div>
    
    <!-- 注销账号确认模态框 -->
    <div v-if="showDeleteConfirm" class="modal__overlay" @click="cancelDelete">
      <div class="delete-modal__container" @click.stop>
        <div class="delete-modal__header">
          <h3>确认注销账号</h3>
        </div>
        <div class="delete-modal__body">
          <p style="color: #ff4444; font-weight: bold; margin-bottom: 16px;">注意：注销账号将删除该账号的所有数据，包括食物记录、体重记录、情绪记录、睡眠记录、运动记录、健康分析报告、AI助手设置（头像、名字、性格、对话历史）等所有信息，此操作不可撤销！</p>
          <p>请输入用户名确认注销账号：</p>
          <input type="text" v-model="confirmUsername" class="settings__input" placeholder="请输入用户名">
          <div v-if="deleteError" class="settings__modal-error-message">{{ deleteError }}</div>
        </div>
        <div class="delete-modal__footer">
          <button @click="cancelDelete" class="delete-modal__btn delete-modal__btn--cancel">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
            <span>取消</span>
          </button>
          <button @click="confirmDelete" class="delete-modal__btn delete-modal__btn--delete" :disabled="isLoading">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="3,6 5,6 21,6"></polyline>
              <path d="M19,6v14a2,2 0 0,1 -2,2H7a2,2 0 0,1 -2,-2V6m3,0V4a2,2 0 0,1 2,-2h4a2,2 0 0,1 2,2v2"></path>
            </svg>
            <span v-if="isLoading">处理中...</span>
            <span v-else>确认注销</span>
          </button>
        </div>
      </div>
    </div>
  </Layout>
</template>



<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Layout from '../components/common/Layout.vue'
import { useTheme } from '../composables/useTheme'
import { useHealthStore } from '../stores/healthStore'
import api from '../services/api'
import apiPaths from '../utils/apiPaths'

const { currentTheme, setTheme, currentThemeColor, setThemeColor } = useTheme()

const router = useRouter()
const healthStore = useHealthStore()
const oldPassword = ref('')
const newPassword = ref('')
const confirmNewPassword = ref('')
const theme = ref(currentThemeColor.value)
const themeMode = ref(currentTheme.value)
const showOldPassword = ref(false)
const showNewPassword = ref(false)
const showConfirmPassword = ref(false)
const isLoading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const showDeleteConfirm = ref(false)
const confirmUsername = ref('')
const deleteError = ref('')
const securityQuestion = ref('')
const securityAnswer = ref('')
const securityPassword = ref('')
const showSecurityPassword = ref(false)
const showChangePasswordModal = ref(false)
const showSecurityQuestionModal = ref(false)

// 模态框独立的消息状态
const modalErrorMessage = ref('')
const modalSuccessMessage = ref('')

const setErrorMessage = (message) => {
  errorMessage.value = message
  successMessage.value = ''
  setTimeout(() => { errorMessage.value = '' }, 1000)
}

const setSuccessMessage = (message) => {
  successMessage.value = message
  errorMessage.value = ''
  setTimeout(() => { successMessage.value = '' }, 1000)
}

const setModalErrorMessage = (message) => {
  modalErrorMessage.value = message
  modalSuccessMessage.value = ''
  setTimeout(() => { modalErrorMessage.value = '' }, 1000)
}

const setModalSuccessMessage = (message) => {
  modalSuccessMessage.value = message
  modalErrorMessage.value = ''
  setTimeout(() => { modalSuccessMessage.value = '' }, 1000)
}

const themeColors = [
  { name: '活力橙', value: '#FF7043' },
  { name: '清新蓝', value: '#42A5F5' },
  { name: '健康绿', value: '#4DB6AC' },
  { name: '罗兰紫', value: '#7986CB' },
  { name: '深海蓝', value: '#1976D2' },
  { name: '森林绿', value: '#2E7D32' },
  { name: '珊瑚红', value: '#FF5252' },
  { name: '阳光黄', value: '#FFD54F' },
  { name: '玫瑰粉', value: '#E91E63' },
  { name: '紫藤萝', value: '#9C27B0' },
  { name: '青竹色', value: '#00BCD4' },
  { name: '琥珀色', value: '#FF9800' }
]

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  router.push('/')
}

const selectTheme = (color) => {
  theme.value = color
  setThemeColor(color)
}

const selectThemeMode = (mode) => {
  themeMode.value = mode
  setTheme(mode)
}

const deleteAccount = () => { showDeleteConfirm.value = true }
const cancelDelete = () => {
  showDeleteConfirm.value = false
  confirmUsername.value = ''
  deleteError.value = ''
}

const confirmDelete = async () => {
  const currentUsername = localStorage.getItem('username')
  if (confirmUsername.value !== currentUsername) {
    deleteError.value = '用户名输入错误，请重新输入'
    setTimeout(() => { deleteError.value = '' }, 3000)
    return
  }
  
  try {
    isLoading.value = true
    const username = localStorage.getItem('username')
    
    // 首先获取所有健康分析报告并删除
    try {
      await healthStore.fetchAiAnalysisRecords(username)
      const recordIds = healthStore.aiAnalysisRecords.map(record => record.id)
      if (recordIds.length > 0) {
        await healthStore.deleteAiAnalysisRecords(recordIds)
      }
    } catch (error) {
      console.error('删除健康分析报告失败:', error)
      // 继续执行注销操作，不因为删除报告失败而中断
    }
    
    // 执行账号注销
    await api.delete(apiPaths.user.delete, {
      params: { username }
    })
    localStorage.clear()
    router.push('/')
  } catch (error) {
    let errorMessage = '网络错误'
    if (error.response?.data) {
      if (typeof error.response.data === 'string') {
        errorMessage = error.response.data
      } else if (error.response.data.message) {
        errorMessage = error.response.data.message
      } else {
        errorMessage = JSON.stringify(error.response.data)
      }
    }
    setErrorMessage('注销失败: ' + errorMessage)
  } finally {
    isLoading.value = false
    showDeleteConfirm.value = false
    confirmUsername.value = ''
  }
}

const closeChangePasswordModal = () => {
  showChangePasswordModal.value = false
  oldPassword.value = ''
  newPassword.value = ''
  confirmNewPassword.value = ''
  modalErrorMessage.value = ''
  modalSuccessMessage.value = ''
}

const closeSecurityQuestionModal = () => {
  showSecurityQuestionModal.value = false
  securityQuestion.value = ''
  securityAnswer.value = ''
  securityPassword.value = ''
  modalErrorMessage.value = ''
  modalSuccessMessage.value = ''
}

const setSecurityQuestion = async () => {
  const currentUsername = localStorage.getItem('username')
  if (!securityQuestion.value) return setModalErrorMessage('请输入密保问题')
  if (!securityAnswer.value) return setModalErrorMessage('请输入密保答案')
  if (!securityPassword.value) return setModalErrorMessage('请输入当前密码')

  try {
    isLoading.value = true
    await api.post(apiPaths.user.setSecurityQuestion, {
      username: currentUsername,
      password: securityPassword.value,
      securityQuestion: securityQuestion.value,
      securityAnswer: securityAnswer.value
    })
    setModalSuccessMessage('密保问题设置成功')
    setTimeout(() => {
      closeSecurityQuestionModal()
    }, 1000)
  } catch (error) {
    let errorMessage = '网络错误'
    if (error.response?.data) {
      if (typeof error.response.data === 'string') {
        errorMessage = error.response.data
      } else if (error.response.data.message) {
        errorMessage = error.response.data.message
      } else {
        errorMessage = JSON.stringify(error.response.data)
      }
    }
    setModalErrorMessage('设置失败: ' + errorMessage)
  } finally {
    isLoading.value = false
  }
}

const changePassword = async () => {
  const currentUsername = localStorage.getItem('username')

  if (!currentUsername) return setModalErrorMessage('用户名不存在，请重新登录')
  if (!oldPassword.value) return setModalErrorMessage('请输入当前密码')
  if (!newPassword.value) return setModalErrorMessage('请输入新密码')
  if (newPassword.value !== confirmNewPassword.value) return setModalErrorMessage('两次输入的新密码不一致')

  // 验证新密码不能和旧密码相同
  if (newPassword.value === oldPassword.value) {
    return setModalErrorMessage('新密码不能和旧密码相同')
  }

  // 验证密码长度不小于6位
  if (newPassword.value.length < 6) {
    return setModalErrorMessage('密码长度不能小于6位')
  }

  // 验证密码格式，只能包含字母、数字、@和_
  const passwordRegex = /^[a-zA-Z0-9@_]+$/
  if (!passwordRegex.test(newPassword.value)) {
    return setModalErrorMessage('密码只能包含字母、数字、@和_')
  }

  try {
    isLoading.value = true
    await api.post(apiPaths.user.changePassword, {
      username: currentUsername,
      oldPassword: oldPassword.value,
      newPassword: newPassword.value
    })
    setModalSuccessMessage('密码修改成功')
    setTimeout(() => {
      closeChangePasswordModal()
    }, 1000)
  } catch (error) {
    let errorMessage = '网络错误'
    if (error.response?.data) {
      if (typeof error.response.data === 'string') {
        errorMessage = error.response.data
      } else if (error.response.data.message) {
        errorMessage = error.response.data.message
      } else {
        errorMessage = JSON.stringify(error.response.data)
      }
    }
    setModalErrorMessage('修改失败: ' + errorMessage)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  theme.value = currentThemeColor.value
  themeMode.value = currentTheme.value
})
</script>