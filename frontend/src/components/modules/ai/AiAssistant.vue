<template>
  <div class="ai-assistant">
    <!-- 小助手头像和状态 -->
    <div class="ai-assistant__avatar-container" @click.stop="toggleChat">
      <div class="ai-assistant__avatar" :class="{ 'ai-assistant__avatar--active': isChatOpen }">
        <div class="ai-assistant__avatar-image">
          <!-- AI小助手头像 -->
          <div class="ai-assistant__avatar-icon" v-if="avatarType === 'icon'">
            <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path>
              <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
              <line x1="12" y1="22.08" x2="12" y2="12"></line>
            </svg>
          </div>
          <img v-else class="ai-assistant__avatar-image-custom" :src="avatarUrl" alt="AI小助手头像" />
          <!-- 状态指示器 -->
          <div class="ai-assistant__status" :class="{ 'ai-assistant__status--online': isOnline }"></div>
        </div>
        <div class="ai-assistant__name">{{ assistantName }}</div>
      </div>
    </div>

    <!-- 聊天窗口 -->
    <div class="ai-assistant__chat" :class="{ 'ai-assistant__chat--open': isChatOpen }" @click.stop>
      <!-- 聊天头部 -->
      <div class="ai-assistant__chat-header">
        <div class="ai-assistant__chat-header-info">
          <div class="ai-assistant__chat-header-name">{{ assistantName }}</div>
          <div class="ai-assistant__chat-header-status" :class="{ 'ai-assistant__chat-header-status--online': isOnline }">
            {{ isOnline ? '在线' : '离线' }}
          </div>
        </div>
        <div class="ai-assistant__chat-header-actions">
          <button class="ai-assistant__chat-header-button" @click.stop="startNewChat" title="新对话">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="12" y1="5" x2="12" y2="19"></line>
              <line x1="5" y1="12" x2="19" y2="12"></line>
            </svg>
          </button>
          <button class="ai-assistant__chat-header-button" @click.stop="toggleHistory" title="历史记录">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="10"></circle>
              <polyline points="12 6 12 12 16 14"></polyline>
            </svg>
          </button>
          <button class="ai-assistant__chat-header-button" @click.stop="openSettings" title="设置">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="3"></circle>
              <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path>
            </svg>
          </button>
          <button class="ai-assistant__chat-header-button" @click.stop="closeChat" title="关闭">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>
      </div>

      <!-- 聊天内容 -->
      <div class="ai-assistant__chat-content" ref="chatContent">
        <!-- 历史记录面板 - 全屏显示历史列表 -->
        <div v-if="isHistoryOpen" class="ai-assistant__history-panel">
          <div class="ai-assistant__history-panel-inner">
            <div class="ai-assistant__history-header">
              <span>历史记录</span>
              <button @click.stop="closeHistoryPanel" class="ai-assistant__history-close">×</button>
            </div>
            <div v-if="chatHistory.length === 0" class="ai-assistant__history-empty">
              <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10"></circle>
                <polyline points="12 6 12 12 16 14"></polyline>
              </svg>
              <p>暂无历史记录</p>
            </div>
            <div v-else class="ai-assistant__history-list">
              <div v-for="(session, index) in chatHistory" :key="session.id" class="ai-assistant__history-item" @click="loadChatSession(session)">
                <div class="ai-assistant__history-item-icon">
                  <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
                  </svg>
                </div>
                <div class="ai-assistant__history-item-content">
                  <div v-if="editingIndex === index" class="ai-assistant__history-item-edit">
                    <input
                      v-model="editingTitle"
                      @keyup.enter="saveTitle(index)"
                      @keyup.esc="cancelEdit"
                      @click.stop
                      ref="titleInput"
                      type="text"
                      maxlength="30"
                    />
                  </div>
                  <template v-else>
                    <div class="ai-assistant__history-item-title" @click.stop="startEdit(index, session.title)">{{ session.title }}</div>
                    <div class="ai-assistant__history-item-time">{{ formatHistoryTime(session.timestamp) }}</div>
                  </template>
                </div>
                <!-- 编辑状态下的保存和取消按钮 -->
                <template v-if="editingIndex === index">
                  <button class="ai-assistant__history-item-save" @click.stop="saveTitle(index)" title="保存">
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="20 6 9 17 4 12"></polyline>
                    </svg>
                  </button>
                  <button class="ai-assistant__history-item-cancel" @click.stop="cancelEdit" title="取消">
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <line x1="18" y1="6" x2="6" y2="18"></line>
                      <line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                  </button>
                </template>
                <!-- 正常状态下的删除按钮 -->
                <button v-else class="ai-assistant__history-item-delete" @click.stop="deleteChatSession(index)" title="删除">
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="3 6 5 6 21 6"></polyline>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                  </svg>
                </button>
              </div>
            </div>
          </div>
        </div>
        <!-- 消息列表 - 对话内容区域 -->
        <template v-else>
          <div class="ai-assistant__messages-container">
            <div v-for="(message, index) in messages" :key="index" class="ai-assistant__message" :class="{ 'ai-assistant__message--user': message.isUser }">
              <div class="ai-assistant__message-avatar" v-if="!message.isUser">
                <div v-if="avatarType === 'icon'" class="ai-assistant__message-avatar-icon">
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path>
                    <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
                    <line x1="12" y1="22.08" x2="12" y2="12"></line>
                  </svg>
                </div>
                <img v-else :src="avatarUrl" alt="AI" class="ai-assistant__message-avatar-custom" />
              </div>
              <div class="ai-assistant__message-content-wrapper">
                <div class="ai-assistant__message-content" v-html="message.isUser ? message.content : formatMessage(message.content)">
                </div>
                <!-- 用户消息中的图片 -->
                <div v-if="message.isUser && message.images && message.images.length > 0" class="ai-assistant__message-images">
                  <img
                    v-for="(img, i) in message.images"
                    :key="i"
                    :src="img"
                    alt="用户上传图片"
                    class="ai-assistant__message-image"
                    @click.stop="openChatImageViewer(img)"
                  />
                </div>
              </div>
            </div>
            <div v-if="isTyping" class="ai-assistant__message">
              <div class="ai-assistant__message-avatar">
                <div v-if="avatarType === 'icon'" class="ai-assistant__message-avatar-icon">
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path>
                    <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
                    <line x1="12" y1="22.08" x2="12" y2="12"></line>
                  </svg>
                </div>
                <img v-else :src="avatarUrl" alt="AI" class="ai-assistant__message-avatar-custom" />
              </div>
              <div class="ai-assistant__message-content-wrapper">
                <div class="ai-assistant__message-content ai-assistant__message-content--typing">
                  <div class="ai-assistant__typing-indicator">
                    <span></span>
                    <span></span>
                    <span></span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>
      </div>

      <!-- 聊天输入 -->
      <div class="ai-assistant__chat-input">
        <!-- 已选图片预览 -->
        <div v-if="uploadedImages.length > 0" class="ai-assistant__image-preview-bar">
          <div v-for="(img, idx) in uploadedImages" :key="idx" class="ai-assistant__image-preview-item">
            <img :src="img.preview" alt="上传图片预览" />
            <button class="ai-assistant__image-preview-remove" @click.stop="removeUploadedImage(idx)" title="移除图片">
              <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
            </button>
          </div>
        </div>
        <div class="ai-assistant__chat-input-row">
          <!-- 上传图片按钮 -->
          <label class="ai-assistant__image-upload-btn" title="上传图片">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
              <circle cx="8.5" cy="8.5" r="1.5"/>
              <polyline points="21 15 16 10 5 21"/>
            </svg>
            <input type="file" accept="image/*" multiple @change="handleChatImageUpload" class="ai-assistant__image-upload-input" />
          </label>
          <input
            type="text"
            v-model="inputMessage"
            @keyup.enter="sendMessage"
            placeholder="请输入您的问题..."
            :disabled="!isOnline"
          />
          <button @click.stop="sendMessage" :disabled="!isOnline || (!inputMessage.trim() && uploadedImages.length === 0)">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="22" y1="2" x2="11" y2="13"></line>
              <polygon points="22 2 15 22 11 13 2 9 22 2"></polygon>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- 设置弹窗 -->
    <div class="ai-assistant__settings" v-if="isSettingsOpen" @click.stop>
      <div class="ai-assistant__settings-overlay" @click.stop="closeSettings"></div>
      <div class="ai-assistant__settings-content">
        <div class="ai-assistant__settings-header">
          <h3>小助手设置</h3>
          <button class="ai-assistant__settings-close" @click.stop="closeSettings">×</button>
        </div>
        <div class="ai-assistant__settings-body">
          <!-- 查看模式：头像和名称展示 -->
          <template v-if="!isEditMode">
            <div class="ai-assistant__settings-preview">
              <div class="ai-assistant__settings-preview-avatar" @click.stop="openImageViewer">
                <div v-if="avatarType === 'icon'" class="ai-assistant__settings-preview-avatar-icon">
                  <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path>
                    <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
                    <line x1="12" y1="22.08" x2="12" y2="12"></line>
                  </svg>
                </div>
                <img v-else :src="avatarUrl" alt="小助手头像" class="ai-assistant__settings-preview-avatar-custom" />
              </div>
              <div class="ai-assistant__settings-preview-info">
                <div class="ai-assistant__settings-preview-name">{{ assistantName }}</div>
                <div class="ai-assistant__settings-preview-personality">
                  <span class="ai-assistant__settings-preview-personality-value">{{ currentPersonality?.name }}</span>
                  <span class="ai-assistant__settings-preview-personality-desc">· {{ currentPersonality?.description }}</span>
                </div>
              </div>
            </div>
          </template>

          <!-- 编辑模式：头像、名称、形态选择 -->
          <template v-else>
            <!-- 头像编辑区域 -->
            <div class="ai-assistant__settings-avatar-section">
              <div class="ai-assistant__settings-avatar">
                <div class="ai-assistant__settings-avatar-image" @click.stop="handleAvatarClick">
                  <div v-if="avatarType === 'icon'" class="ai-assistant__settings-avatar-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path>
                      <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
                      <line x1="12" y1="22.08" x2="12" y2="12"></line>
                    </svg>
                  </div>
                  <img v-else :src="avatarUrl" alt="小助手头像" class="ai-assistant__settings-avatar-custom" />
                  <div class="ai-assistant__settings-avatar-edit">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </div>
                </div>
                <input type="file" ref="avatarInput" @change="handleAvatarUpload" accept="image/*" class="ai-assistant__settings-avatar-input" />
              </div>
            </div>

            <!-- 名称设置 -->
            <div class="ai-assistant__settings-item ai-assistant__settings-name">
              <label>小助手名称</label>
              <input
                type="text"
                v-model="assistantName"
                @change="saveSettings"
                placeholder="请输入小助手名称"
              />
            </div>

            <!-- 形态设置 -->
            <div class="ai-assistant__settings-item ai-assistant__settings-personality">
              <label>小助手形态</label>
              <div class="ai-assistant__personality-options">
                <div
                  v-for="personality in personalities"
                  :key="personality.id"
                  class="ai-assistant__personality-option"
                  :class="{ 'ai-assistant__personality-option--active': selectedPersonality === personality.id }"
                  @click.stop="handlePersonalityClick(personality.id)"
                >
                  <div class="ai-assistant__personality-info">
                    <div class="ai-assistant__personality-name">{{ personality.name }}</div>
                    <div class="ai-assistant__personality-desc">{{ personality.description }}</div>
                  </div>
                  <div v-if="selectedPersonality === personality.id" class="ai-assistant__personality-check">
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="20 6 9 17 4 12"></polyline>
                    </svg>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <!-- 模式切换按钮 -->
          <div class="ai-assistant__settings-actions">
            <button
              class="ai-assistant__settings-button"
              @click.stop="toggleEditMode"
            >
              {{ isEditMode ? '保存并退出编辑' : '编辑设置' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 头像裁剪组件 -->
    <ImageCropper
      :isOpen="isCropModalOpen"
      :imageUrl="cropImageUrl"
      @close="closeCropModal"
      @crop="handleCropResult"
    />

    <!-- 图片查看组件 -->
    <ImageViewer
      :isOpen="isImageViewerOpen"
      :imageUrl="avatarUrl"
      @close="closeImageViewer"
    />

    <!-- 聊天图片查看组件 -->
    <ImageViewer
      :isOpen="isChatImageViewerOpen"
      :imageUrl="chatImageViewerUrl"
      @close="closeChatImageViewer"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick, computed } from 'vue'
import { marked } from 'marked'
import healthService from '../../../services/healthService'
import ImageCropper from '../../common/ImageCropper.vue'
import ImageViewer from '../../common/ImageViewer.vue'
import { aiStorageGet, aiStorageSet, aiStorageRemove } from '../../../utils/aiStorage'
import './AiAssistant.css'

// 计算当前选中的形态
const currentPersonality = computed(() => {
  return personalities.value.find(p => p.id === selectedPersonality.value)
})

// 格式化消息内容（支持Markdown）
const formatMessage = (content) => {
  if (!content) return ''
  return marked.parse(content)
}

// 状态管理
const isChatOpen = ref(false)
const isOnline = ref(true)
const isTyping = ref(false)
const isSettingsOpen = ref(false)
const isCropModalOpen = ref(false)
const isEditMode = ref(false)
const isImageViewerOpen = ref(false)
const isHistoryOpen = ref(false)
const chatContent = ref(null)
const avatarInput = ref(null)
const titleInput = ref(null)

// 聊天记录管理
const chatHistory = ref([])
const currentChatId = ref(null)

// 编辑历史记录标题
const editingIndex = ref(-1)
const editingTitle = ref('')

// 数据管理
const assistantName = ref('AI小助手')
const avatarType = ref('icon')
const avatarUrl = ref('')
const inputMessage = ref('')
const cropImageUrl = ref('')
const selectedPersonality = ref('温柔')
const uploadedImages = ref([])  // 聊天中待上传的图片 { file, preview, base64 }
const isChatImageViewerOpen = ref(false)  // 聊天图片查看器
const chatImageViewerUrl = ref('')
// 根据性格获取欢迎语
const getWelcomeMessage = (name, personalityId) => {
  const welcomeMessages = {
    温柔: `你好呀！我是${name}，你的专属健康小助手~ 有什么健康方面的问题都可以问我哦，我会耐心为你解答的！`,
    毒舌: `哟，终于想起我来了？我是${name}，你的健康顾问。有什么问题赶紧问，别浪费我时间。`,
    default: `你好！我是${name}，你的AI健康小助手，有什么可以帮你的吗？`
  }
  return welcomeMessages[personalityId] || welcomeMessages.default
}

// 天气状态描述（基于 Open-Meteo WMO Weather interpretation codes）
const getWeatherStatus = (code) => {
  const weatherMap = {
    0: '晴朗',
    1: '大部晴朗', 2: '多云', 3: '阴天',
    45: '雾', 48: '雾凇',
    51: '毛毛雨', 53: '小雨', 55: '中雨',
    56: '冻毛毛雨', 57: '冻雨',
    61: '小雨', 63: '中雨', 65: '大雨',
    66: '冻小雨', 67: '冻大雨',
    71: '小雪', 73: '中雪', 75: '大雪',
    77: '雪粒',
    80: '阵雨', 81: '强阵雨', 82: '暴雨',
    85: '阵雪', 86: '强阵雪',
    95: '雷雨', 96: '雷雨伴冰雹', 99: '强雷雨伴冰雹'
  }
  return weatherMap[code] || '多云'
}

// 根据温度获取健康提示
const getTempAdvice = (temp) => {
  if (temp <= 0) return '今天非常寒冷，出门记得穿暖和，注意防寒保暖，避免着凉。'
  if (temp <= 10) return '今天气温较低，建议适当增加衣物，注意保暖。'
  if (temp <= 20) return '今天气温凉爽宜人，适合户外活动，但早晚温差大，注意适时增减衣物。'
  if (temp <= 28) return '今天气温温暖舒适，是运动健身的好天气，记得多喝水。'
  if (temp <= 35) return '今天天气炎热，注意防晒补水，避免在高温时段进行剧烈运动。'
  return '今天酷热难耐，尽量减少外出，多喝水，注意防暑降温。'
}

// 获取当前位置（返回经纬度）
const getCurrentPosition = () => {
  return new Promise((resolve) => {
    if (!navigator.geolocation) {
      resolve(null)
      return
    }
    navigator.geolocation.getCurrentPosition(
      (position) => resolve({ lat: position.coords.latitude, lon: position.coords.longitude }),
      () => resolve(null),
      { timeout: 8000, enableHighAccuracy: false }
    )
  })
}

// 查询今日天气（默认北京）
const fetchTodayWeather = async () => {
  try {
    let pos = await getCurrentPosition()
    let city = '北京'
    if (!pos) {
      pos = { lat: 39.9042, lon: 116.4074 }
    } else {
      city = '当地'
    }
    const url = `https://api.open-meteo.com/v1/forecast?latitude=${pos.lat}&longitude=${pos.lon}&current_weather=true&timezone=auto`
    const response = await fetch(url)
    if (!response.ok) return null
    const data = await response.json()
    if (!data.current_weather) return null
    return {
      temperature: data.current_weather.temperature,
      weatherCode: data.current_weather.weathercode,
      weatherStatus: getWeatherStatus(data.current_weather.weathercode),
      city
    }
  } catch (error) {
    console.error('获取天气失败:', error)
    return null
  }
}

// 将天气信息发送到通知中心
const sendWeatherNotification = async (weather) => {
  if (!weather) return
  const username = localStorage.getItem('username')
  if (!username) return
  try {
    const tempStr = Math.round(weather.temperature)
    const assistantNameText = assistantName.value || 'AI小助手'
    const title = `${assistantNameText} · 今日天气提醒`
    const content = `今天${weather.city}天气${weather.weatherStatus}，气温${tempStr}℃。${getTempAdvice(weather.temperature)} 我已在聊天窗口为你送上今日问候，有什么健康方面的问题随时问我~`
    await healthService.notifications.createNotification({
      username,
      title,
      content,
      type: 'system'
    })
    window.dispatchEvent(new CustomEvent('notification-updated'))
  } catch (error) {
    console.error('发送天气通知失败:', error)
  }
}

const messages = ref([])

// 小助手形态选项
const personalities = ref([
  { id: '温柔', name: '温柔', description: '温柔体贴，耐心解答' },
  { id: '毒舌', name: '毒舌', description: '犀利幽默，直言不讳' }
])

// 重置为默认设置
const resetToDefaultSettings = () => {
  assistantName.value = 'AI小助手'
  avatarType.value = 'icon'
  avatarUrl.value = ''
  selectedPersonality.value = '温柔'
}

// 定期同步定时器
let syncInterval = null

// 初始化
onMounted(async () => {
  const username = localStorage.getItem('username')
  const savedUser = localStorage.getItem('aiAssistantChatUser')

  // 优先从localStorage加载设置（登录时已经加载）
  loadSettingsFromLocal()

  // 如果没有加载到设置（第一次登录），使用默认值
  if (!assistantName.value) {
    resetToDefaultSettings()
  }

  // 检查用户是否未登录或切换了用户
  if (!username || username !== savedUser) {
    // 未登录或切换用户，清空对话数据
    await clearChatStorage()
    chatHistory.value = []
    await initNewChat()
    // 保存当前用户
    if (username) {
      localStorage.setItem('aiAssistantChatUser', username)
    }
  } else {
    // 同一用户已登录，异步从数据库同步最新设置
    syncSettingsFromDB()
    await loadCurrentChat()
    await loadChatHistoryFromDB()
  }
  checkAiStatus()

  // 设置定期同步（每5分钟同步一次）
  syncInterval = setInterval(() => {
    const currentUsername = localStorage.getItem('username')
    if (currentUsername) {
      syncSettingsFromDB()
    }
  }, 5 * 60 * 1000) // 5分钟
})

// 组件卸载时清除定时器
onUnmounted(() => {
  if (syncInterval) {
    clearInterval(syncInterval)
    syncInterval = null
  }
})

// 从数据库同步AI助手设置（后台同步，不阻塞UI）
const syncSettingsFromDB = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) return

    const response = await healthService.aiAssistantSettings.get(username)
    if (response) {
      // 更新设置
      assistantName.value = response.name || 'AI小助手'
      avatarType.value = response.avatarType || 'icon'
      selectedPersonality.value = response.personality || '温柔'

      // 处理头像数据 - 从数据库获取Base64头像
      if (response.avatarData) {
        const contentType = response.avatarContentType || 'image/jpeg'
        avatarUrl.value = `data:${contentType};base64,${response.avatarData}`
      } else {
        avatarUrl.value = ''
      }

      // 保存到localStorage作为缓存
      localStorage.setItem('aiAssistantName', assistantName.value)
      localStorage.setItem('aiAssistantAvatarType', avatarType.value)
      localStorage.setItem('aiAssistantAvatarUrl', avatarUrl.value)
      localStorage.setItem('aiAssistantPersonality', selectedPersonality.value)
      // 记录同步时间
      localStorage.setItem('aiAssistantLastSync', Date.now().toString())
    }
  } catch (error) {
    // 同步失败静默处理，使用现有缓存
    logger.debug('同步AI助手设置失败，使用缓存:', error)
  }
}

// 从数据库加载AI助手设置（强制从数据库读取，用于首次加载或刷新）
const loadSettingsFromDB = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      // 未登录使用默认值
      resetToDefaultSettings()
      return
    }

    const response = await healthService.aiAssistantSettings.get(username)
    if (response) {
      assistantName.value = response.name || 'AI小助手'
      avatarType.value = response.avatarType || 'icon'
      selectedPersonality.value = response.personality || '温柔'

      // 处理头像数据 - 从数据库获取Base64头像
      if (response.avatarData) {
        const contentType = response.avatarContentType || 'image/jpeg'
        avatarUrl.value = `data:${contentType};base64,${response.avatarData}`
      } else {
        avatarUrl.value = ''
      }

      // 保存到localStorage作为缓存
      localStorage.setItem('aiAssistantName', assistantName.value)
      localStorage.setItem('aiAssistantAvatarType', avatarType.value)
      localStorage.setItem('aiAssistantAvatarUrl', avatarUrl.value)
      localStorage.setItem('aiAssistantPersonality', selectedPersonality.value)
      localStorage.setItem('aiAssistantLastSync', Date.now().toString())
    }
  } catch (error) {
    logger.error('从数据库加载AI助手设置失败:', error)
    // 失败时使用localStorage的值或默认值
    loadSettingsFromLocal()
  }
}

// 从localStorage加载设置（作为缓存）
const loadSettingsFromLocal = () => {
  const savedName = localStorage.getItem('aiAssistantName')
  const savedAvatarType = localStorage.getItem('aiAssistantAvatarType')
  const savedAvatarUrl = localStorage.getItem('aiAssistantAvatarUrl')
  const savedPersonality = localStorage.getItem('aiAssistantPersonality')

  if (savedName) {
    assistantName.value = savedName
  }
  if (savedAvatarType) {
    avatarType.value = savedAvatarType
  }
  if (savedAvatarUrl) {
    avatarUrl.value = savedAvatarUrl
  }
  if (savedPersonality) {
    selectedPersonality.value = savedPersonality
  }
}

// 保存设置到数据库
const saveSettingsToDB = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) return

    const settings = {
      name: assistantName.value,
      avatarType: avatarType.value,
      personality: selectedPersonality.value
    }

    await healthService.aiAssistantSettings.save(username, settings)

    // 同时保存到localStorage作为缓存
    localStorage.setItem('aiAssistantName', assistantName.value)
    localStorage.setItem('aiAssistantAvatarType', avatarType.value)
    localStorage.setItem('aiAssistantPersonality', selectedPersonality.value)
  } catch (error) {
    // 失败时至少保存到localStorage
    localStorage.setItem('aiAssistantName', assistantName.value)
    localStorage.setItem('aiAssistantAvatarType', avatarType.value)
    localStorage.setItem('aiAssistantPersonality', selectedPersonality.value)
  }
}

// 保存设置（兼容旧代码调用）
const saveSettings = () => {
  saveSettingsToDB()
}

// 保存当前对话到 IndexedDB（存储空间远超 localStorage）
const saveCurrentChat = async () => {
  const username = localStorage.getItem('username')
  if (!username) return

  await aiStorageSet('aiAssistantCurrentChat', messages.value)
  await aiStorageSet('aiAssistantCurrentChatId', currentChatId.value || '')
  localStorage.setItem('aiAssistantChatUser', username)
}

// 加载当前对话
const loadCurrentChat = async () => {
  const username = localStorage.getItem('username')
  const savedUser = localStorage.getItem('aiAssistantChatUser')

  // 检查是否是同一用户
  if (!username || username !== savedUser) {
    await clearChatStorage()
    await initNewChat()
    return
  }

  const savedChat = await aiStorageGet('aiAssistantCurrentChat')
  const savedChatId = await aiStorageGet('aiAssistantCurrentChatId')

  if (savedChat) {
    messages.value = savedChat
    currentChatId.value = savedChatId || Date.now()
  } else {
    await initNewChat()
  }
}

// 清空所有AI助手相关的存储（只清空对话相关，保留设置）
const clearChatStorage = async () => {
  await aiStorageRemove('aiAssistantCurrentChat')
  await aiStorageRemove('aiAssistantCurrentChatId')
  localStorage.removeItem('aiAssistantChatUser')
}

// 初始化新对话
const initNewChat = async () => {
  currentChatId.value = Date.now()
  messages.value = [{
    content: getWelcomeMessage(assistantName.value, selectedPersonality.value),
    isUser: false
  }]
  saveCurrentChat()
  // 仍查询天气并发送到通知中心，但聊天窗口保持原有欢迎语
  const weather = await fetchTodayWeather()
  sendWeatherNotification(weather)
}

// 保存历史记录到数据库
const saveChatHistoryToDB = async (session) => {
  try {
    const username = localStorage.getItem('username')
    if (!username) return
    
    await healthService.aiAssistant.saveHistory(
      username,
      session.id,
      session.title,
      JSON.stringify(session.messages)
    )
  } catch (error) {
    // 保存失败静默处理
  }
}

// 从数据库加载历史记录
const loadChatHistoryFromDB = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      chatHistory.value = []
      return
    }

    const response = await healthService.aiAssistant.getHistoryList(username)
    if (response && Array.isArray(response)) {
      chatHistory.value = response.map(item => ({
        id: item.sessionId,
        title: item.title,
        timestamp: item.createdAt,
        messages: [] // 详情需要单独加载
      }))
    }
  } catch (error) {
    chatHistory.value = []
  }
}

// 从数据库删除历史记录
const deleteChatHistoryFromDB = async (sessionId) => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      return false
    }

    const response = await healthService.aiAssistant.deleteHistory(username, sessionId)
    return response && response.success
  } catch (error) {
    return false
  }
}

// 触发头像上传
const triggerAvatarUpload = () => {
  if (avatarInput.value) {
    avatarInput.value.click()
  }
}

// 打开图片查看器
const openImageViewer = () => {
  if (avatarType.value !== 'icon' && avatarUrl.value) {
    isImageViewerOpen.value = true
  }
}

// 关闭图片查看器
const closeImageViewer = () => {
  isImageViewerOpen.value = false
}

// 打开聊天图片查看器
const openChatImageViewer = (url) => {
  chatImageViewerUrl.value = url
  isChatImageViewerOpen.value = true
}

// 关闭聊天图片查看器
const closeChatImageViewer = () => {
  isChatImageViewerOpen.value = false
  chatImageViewerUrl.value = ''
}

// 选择形态
const selectPersonality = (personalityId) => {
  selectedPersonality.value = personalityId
  saveSettings()
}

// 处理头像点击
const handleAvatarClick = () => {
  if (isEditMode.value) {
    triggerAvatarUpload()
  } else {
    openImageViewer()
  }
}

// 处理形态点击
const handlePersonalityClick = (personalityId) => {
  if (isEditMode.value) {
    selectPersonality(personalityId)
  }
}

// 处理头像上传
const handleAvatarUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      cropImageUrl.value = e.target.result
      isCropModalOpen.value = true
    }
    reader.readAsDataURL(file)
  }
}

// 处理裁剪结果
const handleCropResult = async (croppedFile) => {
  // 先显示本地预览
  const reader = new FileReader()
  reader.onload = (e) => {
    avatarUrl.value = e.target.result
    avatarType.value = 'custom'
  }
  reader.readAsDataURL(croppedFile)

  // 上传到服务器
  try {
    const username = localStorage.getItem('username')
    if (username) {
      const response = await healthService.aiAssistantSettings.uploadAvatar(username, croppedFile)
      if (response && response.success && response.avatarData) {
        // 使用服务器返回的头像数据
        const contentType = response.avatarContentType || 'image/jpeg'
        avatarUrl.value = `data:${contentType};base64,${response.avatarData}`
        // 保存到localStorage
        localStorage.setItem('aiAssistantAvatarUrl', avatarUrl.value)
      }
    }
  } catch (error) {
    // 上传失败但仍保留本地预览
  }

  // 保存其他设置
  saveSettings()
}

// 关闭裁剪弹窗
const closeCropModal = () => {
  isCropModalOpen.value = false
  cropImageUrl.value = ''
}

// 打开设置
const openSettings = () => {
  // 先关闭聊天窗口
  isChatOpen.value = false
  // 打开设置弹窗
  isSettingsOpen.value = true
  // 默认进入查看模式（非编辑模式）
  isEditMode.value = false
}

// 关闭设置
const closeSettings = () => {
  isSettingsOpen.value = false
  // 退出编辑模式
  isEditMode.value = false
}

// 切换编辑模式
const toggleEditMode = () => {
  if (isEditMode.value) {
    // 当前是编辑模式，保存并退出编辑
    saveSettings()
    isEditMode.value = false
  } else {
    // 当前是查看模式，进入编辑模式
    isEditMode.value = true
  }
}

// 切换聊天窗口
const toggleChat = () => {
  // 如果设置弹窗是打开的，先关闭它
  if (isSettingsOpen.value) {
    isSettingsOpen.value = false
    isEditMode.value = false
  }
  // 切换聊天窗口状态
  isChatOpen.value = !isChatOpen.value
  if (isChatOpen.value) {
    scrollToBottom()
  }
}

// 关闭聊天窗口
const closeChat = () => {
  isChatOpen.value = false
}

// 开始新对话
const startNewChat = async () => {
  // 保存当前对话到历史记录（数据库）
  if (messages.value.length > 1) {
    // 查找本地历史记录，保留用户已修改的标题
    const existingIndex = chatHistory.value.findIndex(h => h.id === String(currentChatId.value))
    const existingTitle = existingIndex >= 0 ? chatHistory.value[existingIndex].title : null
    
    // 如果没有已修改的标题，则使用第一条消息生成标题
    const title = existingTitle || (messages.value[1]?.content?.slice(0, 20) + '...') || '新对话'
    
    const chatSession = {
      id: String(currentChatId.value || Date.now()),
      title: title,
      messages: [...messages.value],
      timestamp: new Date().toISOString()
    }
    // 保存到数据库
    await saveChatHistoryToDB(chatSession)
    // 更新本地列表 - 如果已存在则更新，否则添加
    if (existingIndex >= 0) {
      chatHistory.value[existingIndex] = {
        id: chatSession.id,
        title: chatSession.title,
        timestamp: chatSession.timestamp,
        messages: []
      }
    } else {
      chatHistory.value.unshift({
        id: chatSession.id,
        title: chatSession.title,
        timestamp: chatSession.timestamp,
        messages: []
      })
    }
    // 限制历史记录数量
    if (chatHistory.value.length > 10) {
      chatHistory.value = chatHistory.value.slice(0, 10)
    }
  }
  // 重置当前对话
  await initNewChat()
}

// 切换历史记录显示
const toggleHistory = () => {
  isHistoryOpen.value = !isHistoryOpen.value
}

// 关闭历史记录面板
const closeHistoryPanel = () => {
  isHistoryOpen.value = false
}

// 格式化历史记录时间显示
const formatHistoryTime = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  const now = new Date()
  const diffMs = now - date
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMs / 3600000)
  const diffDays = Math.floor(diffMs / 86400000)

  if (diffMins < 1) {
    return '刚刚'
  } else if (diffMins < 60) {
    return `${diffMins}分钟前`
  } else if (diffHours < 24) {
    return `${diffHours}小时前`
  } else if (diffDays < 7) {
    return `${diffDays}天前`
  } else {
    return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
  }
}

// 加载历史对话
const loadChatSession = async (session) => {
  // 立即关闭历史记录面板，切换到对话视图
  isHistoryOpen.value = false

  // 先保存当前对话到历史记录（数据库）
  if (messages.value.length > 1) {
    // 查找本地历史记录，保留用户已修改的标题
    const existingIndex = chatHistory.value.findIndex(h => h.id === String(currentChatId.value))
    const existingTitle = existingIndex >= 0 ? chatHistory.value[existingIndex].title : null
    
    // 如果没有已修改的标题，则使用第一条消息生成标题
    const title = existingTitle || (messages.value[1]?.content?.slice(0, 20) + '...') || '新对话'
    
    const currentSession = {
      id: String(currentChatId.value || Date.now()),
      title: title,
      messages: [...messages.value],
      timestamp: new Date().toISOString()
    }
    // 保存到数据库
    await saveChatHistoryToDB(currentSession)
    // 更新本地列表
    if (existingIndex >= 0) {
      chatHistory.value[existingIndex] = { ...currentSession, messages: [] }
    } else {
      chatHistory.value.unshift({ ...currentSession, messages: [] })
    }
  }

  // 从数据库加载选中的历史对话详情
  try {
    const username = localStorage.getItem('username')
    if (username && session.id) {
      const response = await healthService.aiAssistant.getHistoryDetail(username, session.id)
      if (response && response.success && response.messages) {
        messages.value = JSON.parse(response.messages)
      } else {
        messages.value = session.messages || []
      }
    } else {
      messages.value = session.messages || []
    }
  } catch (error) {
    messages.value = session.messages || []
  }

  currentChatId.value = session.id
  saveCurrentChat()
  nextTick(() => scrollToBottom())
}

// 删除历史对话
const deleteChatSession = async (index) => {
  const session = chatHistory.value[index]
  if (session && session.id) {
    // 从数据库删除
    await deleteChatHistoryFromDB(session.id)
  }
  // 从本地列表删除
  chatHistory.value.splice(index, 1)
}

// 开始编辑历史记录标题
const startEdit = (index, title) => {
  editingIndex.value = index
  editingTitle.value = title
  nextTick(() => {
    if (titleInput.value) {
      titleInput.value.focus()
      titleInput.value.select()
    }
  })
}

// 保存编辑的标题
const saveTitle = async (index) => {
  if (editingTitle.value.trim()) {
    const session = chatHistory.value[index]
    if (session) {
      session.title = editingTitle.value.trim()
      // 更新数据库
      const username = localStorage.getItem('username')
      if (username && session.id) {
        try {
          await healthService.aiAssistant.updateHistoryTitle(username, session.id, session.title)
        } catch (error) {
          // 更新失败静默处理
        }
      }
    }
  }
  editingIndex.value = -1
  editingTitle.value = ''
}

// 取消编辑
const cancelEdit = () => {
  editingIndex.value = -1
  editingTitle.value = ''
}

// 处理聊天图片上传
const handleChatImageUpload = (event) => {
  const files = event.target.files
  if (!files || files.length === 0) return

  for (const file of files) {
    if (!file.type.startsWith('image/')) continue
    if (file.size > 10 * 1024 * 1024) {
      alert('图片大小不能超过 10MB')
      continue
    }
    const reader = new FileReader()
    reader.onload = (e) => {
      uploadedImages.value.push({
        file: file,
        preview: e.target.result,
        base64: e.target.result.split(',')[1]
      })
    }
    reader.readAsDataURL(file)
  }
  event.target.value = ''
}

// 移除已上传图片
const removeUploadedImage = (index) => {
  uploadedImages.value.splice(index, 1)
}

// 发送消息
const sendMessage = async () => {
  const hasText = inputMessage.value.trim()
  const hasImages = uploadedImages.value.length > 0
  if ((!hasText && !hasImages) || !isOnline.value) return

  const userContent = inputMessage.value.trim()
  const imageBase64List = uploadedImages.value.map(img => img.base64)
  const imagePreviews = uploadedImages.value.map(img => img.preview)

  // 添加用户消息到聊天
  messages.value.push({
    content: userContent,
    images: imagePreviews,
    isUser: true
  })
  saveCurrentChat()

  inputMessage.value = ''
  uploadedImages.value = []

  scrollToBottom()
  isTyping.value = true

  try {
    const username = localStorage.getItem('username')
    const assistantConfig = {
      name: assistantName.value,
      personality: currentPersonality.value
    }
    const response = await healthService.aiAssistant.chat(
      userContent,
      username,
      {},
      assistantConfig,
      imageBase64List
    )

    if (response && response.reply) {
      messages.value.push({
        content: response.reply,
        isUser: false
      })
    } else {
      messages.value.push({
        content: '抱歉，我暂时无法理解你的问题，请换一种方式提问。',
        isUser: false
      })
    }
    saveCurrentChat()
    // 自动保存到数据库
    if (currentChatId.value && messages.value.length > 1) {
      const existingIndex = chatHistory.value.findIndex(h => h.id === String(currentChatId.value))
      const existingTitle = existingIndex >= 0 ? chatHistory.value[existingIndex].title : null
      const title = existingTitle || (messages.value[1]?.content?.slice(0, 20) + '...') || '新对话'
      const chatSession = {
        id: String(currentChatId.value),
        title: title,
        messages: [...messages.value],
        timestamp: new Date().toISOString()
      }
      await saveChatHistoryToDB(chatSession)
      if (existingIndex >= 0) {
        chatHistory.value[existingIndex] = {
          id: chatSession.id,
          title: chatSession.title,
          timestamp: chatSession.timestamp,
          messages: []
        }
      }
    }
  } catch (error) {
    messages.value.push({
      content: '抱歉，我暂时无法回复，请稍后再试。',
      isUser: false
    })
    saveCurrentChat()
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (chatContent.value) {
      chatContent.value.scrollTop = chatContent.value.scrollHeight
    }
  })
}

// 监听聊天窗口状态
watch(isChatOpen, (newValue) => {
  if (newValue) {
    scrollToBottom()
  }
})

// 检查AI服务状态
const checkAiStatus = async () => {
  try {
    const response = await healthService.aiAssistant.getStatus()
    isOnline.value = response && response.online
  } catch (error) {
    isOnline.value = false
  }
}
</script>
