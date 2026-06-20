<template>
  <div class="sleep-form">
    <form @submit.prevent="handleSubmit">
      <div class="form__grid">
        <!-- 第一行：记录名、睡眠质量 -->
        <div class="form__group form__group--full-width">
          <div class="layout__flex">
            <div class="meal-container" style="flex: 1;">
              <label :for="formId + 'recordName'" class="form__label">记录名</label>
              <input type="text" :id="formId + 'recordName'" v-model="localForm.recordName" placeholder="请输入记录名" required class="form__input">
            </div>
            <div class="time-container" style="flex: 1;">
              <label :for="formId + 'sleepQuality'" class="form__label">睡眠质量</label>
              <select :id="formId + 'sleepQuality'" v-model="localForm.sleepQuality" required class="form__input">
                <option value="">请选择睡眠质量</option>
                <option value="优秀">优秀</option>
                <option value="良好">良好</option>
                <option value="一般">一般</option>
                <option value="较差">较差</option>
              </select>
            </div>
          </div>
        </div>
        
        <!-- 第二行：入睡时间、起床时间 -->
        <div class="form__group form__group--full-width">
          <div class="layout__flex">
            <div class="time-container" style="flex: 1;">
              <label :for="formId + 'sleepTime'" class="form__label">入睡时间</label>
              <CustomDateTimePicker :id="formId + 'sleepTime'" v-model="localForm.sleepTime" required />
            </div>
            <div class="time-container" style="flex: 1;">
              <label :for="formId + 'wakeTime'" class="form__label">起床时间</label>
              <CustomDateTimePicker :id="formId + 'wakeTime'" v-model="localForm.wakeTime" required />
            </div>
          </div>
        </div>
        
        <!-- 第三行：睡眠时长 -->
        <div class="form__group form__group--full-width">
          <div class="time-container">
            <label :for="formId + 'duration'" class="form__label">睡眠时长</label>
            <input type="text" :id="formId + 'duration'" :value="calculateDuration(localForm.sleepTime, localForm.wakeTime)" readonly class="form__input">
          </div>
        </div>
        
        <!-- 照片 -->
        <div class="form__group form__group--full-width">
          <label :for="formId + 'photos'" class="form__label">照片（选填，AI将自动提取睡眠数据（深睡时长、REM、评分等））</label>
          <div class="photo-upload">
            <div class="photo__preview-container photo__preview-container--multiple">
              <div v-for="(photo, index) in localForm.photos" :key="photo.id" class="photo__preview-item">
                <div v-if="photo.loading" class="photo__loading">
                  <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"></circle>
                    <path d="M12 6v6l4 2"></path>
                  </svg>
                  <span>加载中...</span>
                </div>
                <div v-else class="photo__container">
                  <div class="photo__index">{{ index + 1 }}</div>
                  <img :src="photo.preview" alt="照片预览" class="photo__preview" @click.stop="openImageViewer(photo.preview)">
                  <div class="photo__actions">
                    <button type="button" @click="movePhotoUp(index)" class="photo__order-btn photo__order-btn--up" :disabled="localForm.photos.length <= 1">
                      <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="18 15 12 9 6 15"></polyline>
                      </svg>
                    </button>
                    <button type="button" @click="movePhotoDown(index)" class="photo__order-btn photo__order-btn--down" :disabled="localForm.photos.length <= 1">
                      <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="6 9 12 15 18 9"></polyline>
                      </svg>
                    </button>
                  </div>
                </div>
                <button type="button" @click="removePhoto(index)" class="photo__remove-btn">
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                    <line x1="6" y1="6" x2="18" y2="18"></line>
                  </svg>
                </button>
              </div>
              <!-- 总是显示添加图片的占位符 -->
              <div class="photo__preview-item photo__preview-item--add">
                <div class="photo__placeholder">
                  <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                    <circle cx="8.5" cy="8.5" r="1.5"></circle>
                    <polyline points="21,15 16,10 5,21"></polyline>
                  </svg>
                  <span>添加图片</span>
                </div>
                <input type="file" :id="formId + 'photos'" @change="handlePhotosChange" accept="image/*" multiple class="photo__input">
              </div>
            </div>
          </div>
          
          <!-- AI识别开关 -->
          <div class="ai-toggle-container">
            <label class="ai-toggle">
              <input type="checkbox" v-model="localForm.enableAi" class="ai-toggle__input">
              <span class="ai-toggle__track">
                <span class="ai-toggle__thumb"></span>
              </span>
              <span class="ai-toggle__label">启用AI识别</span>
            </label>
            <p class="ai-toggle__hint">开启后，系统将使用AI自动识别图片中的睡眠数据并注入备注</p>
          </div>
        </div>
        
        <!-- 备注（选填） -->
        <div class="form__group form__group--full-width">
          <label :for="formId + 'notes'" class="form__label">备注（选填）</label>
          <textarea :id="formId + 'notes'" v-model="localForm.notes" rows="3" class="form__textarea"></textarea>
        </div>
      </div>
      <div class="form__submit-container">
        <button type="submit" class="form__submit-btn">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          <span>{{ isEdit ? '保存' : '提交记录' }}</span>
        </button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import ImageViewer from '../../common/ImageViewer.vue'
import CustomDateTimePicker from '../../common/CustomDateTimePicker.vue'

// Props
const props = defineProps({
  record: {
    type: Object,
    default: null
  },
  isEdit: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['submit', 'error', 'openImageViewer'])

// 图片查看器状态
const showImageViewer = ref(false)
const currentImageUrl = ref('')

// 生成唯一的表单ID，用于区分添加和编辑表单的元素ID
const formId = computed(() => props.isEdit ? 'edit-' : 'add-')

// 生成唯一ID的辅助函数
const generateId = () => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

// 获取北京时间（UTC+8）的辅助函数
const getBeijingTime = () => {
  const now = new Date()
  const beijingTime = new Date(now.getTime() + (8 * 60 * 60 * 1000))
  return beijingTime.toISOString().slice(0, 16)
}

// 本地表单数据
const localForm = ref({
  recordName: '',
  sleepTime: (() => {
    const yesterday = new Date()
    yesterday.setDate(yesterday.getDate() - 1)
    yesterday.setHours(22, 0, 0, 0)
    const beijingTime = new Date(yesterday.getTime() + (8 * 60 * 60 * 1000))
    return beijingTime.toISOString().slice(0, 16)
  })(),
  wakeTime: getBeijingTime(),
  sleepQuality: '良好',
  notes: '',
  photos: [],
  enableAi: true
})

// 计算睡眠时长
const calculateDuration = (sleepTime, wakeTime) => {
  const sleep = new Date(sleepTime)
  const wake = new Date(wakeTime)
  let duration = (wake - sleep) / (1000 * 60 * 60)
  if (duration < 0) {
    duration += 24
  }
  return duration.toFixed(1)
}

// 当record属性变化时，更新本地表单数据
watch(() => props.record, (newRecord) => {
  if (newRecord) {
    // 处理时间格式，确保使用北京时间
    let sleepTime = newRecord.sleepTime
    let wakeTime = newRecord.wakeTime
    
    // 处理入睡时间
    if (sleepTime) {
      if (typeof sleepTime === 'string') {
        try {
          const date = new Date(sleepTime)
          // 调整为北京时间（UTC+8）
          const beijingTime = new Date(date.getTime() + (8 * 60 * 60 * 1000))
          sleepTime = beijingTime.toISOString().slice(0, 16)
        } catch (e) {
          console.error('Error parsing sleepTime:', e)
        }
      } else if (sleepTime instanceof Date) {
        // 调整为北京时间（UTC+8）
        const beijingTime = new Date(sleepTime.getTime() + (8 * 60 * 60 * 1000))
        sleepTime = beijingTime.toISOString().slice(0, 16)
      }
    }
    
    // 处理起床时间
    if (wakeTime) {
      if (typeof wakeTime === 'string') {
        try {
          const date = new Date(wakeTime)
          // 调整为北京时间（UTC+8）
          const beijingTime = new Date(date.getTime() + (8 * 60 * 60 * 1000))
          wakeTime = beijingTime.toISOString().slice(0, 16)
        } catch (e) {
          console.error('Error parsing wakeTime:', e)
        }
      } else if (wakeTime instanceof Date) {
        // 调整为北京时间（UTC+8）
        const beijingTime = new Date(wakeTime.getTime() + (8 * 60 * 60 * 1000))
        wakeTime = beijingTime.toISOString().slice(0, 16)
      }
    }
    
    localForm.value = {
      recordName: newRecord.recordName || '',
      sleepTime: sleepTime || (() => {
        const yesterday = new Date()
        yesterday.setDate(yesterday.getDate() - 1)
        yesterday.setHours(22, 0, 0, 0)
        const beijingTime = new Date(yesterday.getTime() + (8 * 60 * 60 * 1000))
        return beijingTime.toISOString().slice(0, 16)
      })(),
      wakeTime: wakeTime || getBeijingTime(),
      sleepQuality: newRecord.sleepQuality,
      notes: newRecord.notes || '',
      photos: [],
      enableAi: true
    }
    
    // 处理图片数据
    if (newRecord.photos) {
      try {
        // 解析图片数据
        const parsedPhotos = []
        
        if (Array.isArray(newRecord.photos)) {
          newRecord.photos.forEach((photo, index) => {
            if (photo.startsWith('data:image/')) {
              parsedPhotos.push({
                id: generateId(),
                file: null,
                preview: photo,
                loading: false
              })
            } else {
              // 假设是Base64编码的图片数据
              parsedPhotos.push({
                id: generateId(),
                file: null,
                preview: 'data:image/jpeg;base64,' + photo,
                loading: false
              })
            }
          })
        }
        
        localForm.value.photos = parsedPhotos
      } catch (e) {
        console.error('Error parsing photos:', e)
      }
    }
  }
}, { immediate: true })

// 移动图片位置
const movePhotoUp = (index) => {
  if (localForm.value.photos.length > 1) {
    const photos = [...localForm.value.photos]
    if (index === 0) {
      // 第一张图片上移到最后
      const firstPhoto = photos.shift()
      photos.push(firstPhoto)
    } else {
      // 普通上移
      const temp = photos[index]
      photos[index] = photos[index - 1]
      photos[index - 1] = temp
    }
    localForm.value.photos = photos
  }
}

const movePhotoDown = (index) => {
  if (localForm.value.photos.length > 1) {
    const photos = [...localForm.value.photos]
    if (index === photos.length - 1) {
      // 最后一张图片下移到最前
      const lastPhoto = photos.pop()
      photos.unshift(lastPhoto)
    } else {
      // 普通下移
      const temp = photos[index]
      photos[index] = photos[index + 1]
      photos[index + 1] = temp
    }
    localForm.value.photos = photos
  }
}

// 处理照片上传
const handlePhotosChange = (event) => {
  const files = event.target.files
  if (files.length > 0) {
    for (let i = 0; i < files.length; i++) {
      const file = files[i]
      
      // 限制图片大小为10MB
      const maxSize = 10 * 1024 * 1024 // 10MB
      if (file.size > maxSize) {
        emit('error', '图片大小不能超过10MB')
        continue
      }
      
      // 立即添加占位符，确保数组长度稳定
      const photoId = generateId()
      const newPhoto = {
        id: photoId,
        file: file,
        preview: '', // 空预览，稍后更新
        loading: true // 标记为加载中
      }
      localForm.value.photos.push(newPhoto)
      
      // 异步加载图片
      const reader = new FileReader()
      reader.onload = (e) => {
        // 找到对应的照片并更新预览
        const photoIndex = localForm.value.photos.findIndex(p => p.id === photoId)
        if (photoIndex !== -1) {
          localForm.value.photos[photoIndex].preview = e.target.result
          localForm.value.photos[photoIndex].loading = false
        }
      }
      reader.readAsDataURL(file)
    }
  }
  // 重置文件输入，允许重复选择同一文件
  event.target.value = ''
}

// 移除照片
const removePhoto = (index) => {
  // 基于索引删除，确保即使有新图片正在加载也能正确删除
  localForm.value.photos.splice(index, 1)
}

// 处理表单提交
const handleSubmit = () => {
  // 表单验证
  if (!localForm.value.recordName) {
    emit('error', '请填写记录名')
    return
  }
  
  if (!localForm.value.sleepTime) {
    emit('error', '请填写入睡时间')
    return
  }
  
  if (!localForm.value.wakeTime) {
    emit('error', '请填写起床时间')
    return
  }
  
  if (!localForm.value.sleepQuality) {
    emit('error', '请选择睡眠质量')
    return
  }
  
  // 计算睡眠时长
  const duration = calculateDuration(localForm.value.sleepTime, localForm.value.wakeTime)
  
  // 验证睡眠时长不能为负数
  if (parseFloat(duration) < 0) {
    emit('error', '睡眠时长不能为负数')
    return
  }
  
  // 提交表单数据
  emit('submit', { ...localForm.value, duration })
}

// 打开图片查看器
const openImageViewer = (imageUrl) => {
  emit('openImageViewer', imageUrl)
}

// 重置表单
const resetForm = () => {
  localForm.value = {
    recordName: '',
    sleepTime: (() => {
      const yesterday = new Date()
      yesterday.setDate(yesterday.getDate() - 1)
      yesterday.setHours(22, 0, 0, 0)
      const beijingTime = new Date(yesterday.getTime() + (8 * 60 * 60 * 1000))
      return beijingTime.toISOString().slice(0, 16)
    })(),
    wakeTime: getBeijingTime(),
    sleepQuality: '良好',
    notes: '',
    photos: [],
    enableAi: true
  }
}

// 暴露方法给父组件
defineExpose({
  resetForm
})
</script>

<style scoped>
.ai-toggle-container {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
  padding: 12px 16px;
  background-color: var(--bg-card, #f8f9fa);
  border-radius: 12px;
  border: 1px solid var(--border-color, #e9ecef);
}

.ai-toggle {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.ai-toggle__input {
  display: none;
}

.ai-toggle__track {
  position: relative;
  width: 44px;
  height: 24px;
  background-color: #ddd;
  border-radius: 12px;
  transition: background-color 0.3s ease;
}

.ai-toggle__input:checked + .ai-toggle__track {
  background-color: var(--theme-color, #6366f1);
}

.ai-toggle__thumb {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 20px;
  height: 20px;
  background-color: #fff;
  border-radius: 50%;
  transition: transform 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.ai-toggle__input:checked + .ai-toggle__track .ai-toggle__thumb {
  transform: translateX(20px);
}

.ai-toggle__label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary, #333);
}

.ai-toggle__hint {
  flex: 1;
  font-size: 13px;
  color: var(--text-muted, #888);
  margin: 0;
}
</style>

