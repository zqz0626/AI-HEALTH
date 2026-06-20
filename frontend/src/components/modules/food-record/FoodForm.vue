<template>
  <div class="food-form">
    <form @submit.prevent="handleSubmit">
      <div class="form__grid">
        <!-- 第一行：餐别、记录时间、卡路里 -->
        <div class="form__group form__group--full-width">
          <div class="layout__three-column">
            <div class="food-form__meal-container">
              <label :for="formId + 'mealType'" class="form__label">餐别</label>
              <select :id="formId + 'mealType'" v-model="localForm.mealType" required class="form__input">
                <option value="">请选择餐别</option>
                <option value="早餐">早餐</option>
                <option value="午餐">午餐</option>
                <option value="晚餐">晚餐</option>
                <option value="加餐">加餐</option>
              </select>
            </div>
            <div class="food-form__time-container">
              <label :for="formId + 'recordTime'" class="form__label">记录时间</label>
              <CustomDateTimePicker 
                :id="formId + 'recordTime'" 
                v-model="localForm.recordTime" 
                required 
              />
            </div>
            <div class="food-form__calories-container">
              <label :for="formId + 'calories'" class="form__label">卡路里（选填）</label>
              <input type="number" :id="formId + 'calories'" v-model="localForm.calories" placeholder="总卡路里" class="form__input">
            </div>
          </div>
        </div>
        
        <!-- 第二行：营养信息 -->
        <div class="form__group form__group--full-width">
          <div class="layout__three-column">
            <div class="food-form__nutrient-container">
              <label :for="formId + 'totalCarbs'" class="form__label">碳水化合物（选填，g）</label>
              <input type="number" :id="formId + 'totalCarbs'" v-model="localForm.totalCarbs" placeholder="碳水克数" class="form__input" step="0.1">
            </div>
            <div class="food-form__nutrient-container">
              <label :for="formId + 'totalProtein'" class="form__label">蛋白质（选填，g）</label>
              <input type="number" :id="formId + 'totalProtein'" v-model="localForm.totalProtein" placeholder="蛋白质克数" class="form__input" step="0.1">
            </div>
            <div class="food-form__nutrient-container">
              <label :for="formId + 'totalFat'" class="form__label">脂肪（选填，g）</label>
              <input type="number" :id="formId + 'totalFat'" v-model="localForm.totalFat" placeholder="脂肪克数" class="form__input" step="0.1">
            </div>
          </div>
        </div>
        
        <!-- 食物和计量 -->
        <div class="form__group form__group--full-width">
          <label class="form__label">食物和计量</label>
          <div class="food-form__items-container">
            <div v-for="(item, index) in localForm.foodItems" :key="index" class="food-form__item">
              <div class="food-form__item-row">
                <input type="text" v-model="item.name" placeholder="食物名称" class="form__input">
                <input type="text" v-model="item.amount" placeholder="计量" class="form__input">
              </div>
              <button type="button" @click="removeFoodItem(index)" class="food-form__remove-item-btn">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                  <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
              </button>
            </div>
            <button type="button" @click="addFoodItem" class="food-form__add-item-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              <span>添加食物</span>
            </button>
          </div>
        </div>
        
        <!-- 照片 -->
        <div class="form__group form__group--full-width">
          <label :for="formId + 'photos'" class="form__label">食物照片（选填，AI将自动识别食物名称和热量）</label>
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
            <p class="ai-toggle__hint">开启后，系统将使用AI自动识别图片中的食物并注入备注</p>
          </div>
        </div>
        
        <!-- 备注 -->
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
const emit = defineEmits(['submit', 'cancel', 'error', 'openImageViewer'])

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
  mealType: '早餐',
  recordTime: getBeijingTime(),
  foodItems: [{ name: '', amount: '' }],
  calories: '',
  totalCarbs: '',
  totalProtein: '',
  totalFat: '',
  notes: '',
  photos: [],
  enableAi: true
})

// 当record属性变化时，更新本地表单数据
watch(() => props.record, (newRecord) => {
  if (newRecord) {
    // 处理时间格式，确保使用北京时间
    let recordTime = newRecord.recordTime
    if (recordTime) {
      if (typeof recordTime === 'string') {
        try {
          const date = new Date(recordTime)
          // 调整为北京时间（UTC+8）
          const beijingTime = new Date(date.getTime() + (8 * 60 * 60 * 1000))
          recordTime = beijingTime.toISOString().slice(0, 16)
        } catch (e) {
          console.error('Error parsing recordTime:', e)
        }
      } else if (recordTime instanceof Date) {
        // 调整为北京时间（UTC+8）
        const beijingTime = new Date(recordTime.getTime() + (8 * 60 * 60 * 1000))
        recordTime = beijingTime.toISOString().slice(0, 16)
      }
    }
    
    localForm.value = {
      mealType: newRecord.mealType,
      recordTime: recordTime || getBeijingTime(),
      calories: newRecord.calories || '',
      totalCarbs: newRecord.totalCarbs ?? '',
      totalProtein: newRecord.totalProtein ?? '',
      totalFat: newRecord.totalFat ?? '',
      foodItems: JSON.parse(JSON.stringify(newRecord.foodItems || [{ name: '', amount: '', unit: '份' }])), // 深拷贝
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
          // 处理数组类型的照片数据（可能是 FoodPhoto 对象列表）
          newRecord.photos.forEach(photo => {
            if (photo.photoData) {
              // 处理 FoodPhoto 对象
              let preview = ''
              if (typeof photo.photoData === 'string') {
                // 如果 photoData 是字符串，直接使用
                preview = photo.photoData.startsWith('data:image/') ? photo.photoData : 'data:image/jpeg;base64,' + photo.photoData
              } else if (typeof photo.photoData === 'object' && photo.photoData.length) {
                // 如果 photoData 是对象（可能是 byte 数组），转换为 Base64 字符串
                let base64String = ''
                for (let i = 0; i < photo.photoData.length; i++) {
                  base64String += String.fromCharCode(photo.photoData[i])
                }
                preview = 'data:image/jpeg;base64,' + base64String
              }
              if (preview) {
                parsedPhotos.push({
                  id: generateId(),
                  file: null,
                  preview: preview
                })
              }
            } else if (typeof photo === 'string') {
              // 处理字符串类型的图片数据
              if (photo.startsWith('data:image/')) {
                // 直接使用Base64字符串作为预览
                parsedPhotos.push({
                  id: generateId(),
                  file: null,
                  preview: photo
                })
              } else {
                // 假设是Base64编码的图片数据
                parsedPhotos.push({
                  id: generateId(),
                  file: null,
                  preview: 'data:image/jpeg;base64,' + photo
                })
              }
            }
          })
        } else if (typeof newRecord.photos === 'string') {
          // 检查是否是Base64编码的字符串
          if (newRecord.photos.length > 0 && !newRecord.photos.startsWith('[')) {
            // 假设是Base64编码的图片数据
            try {
              // 尝试Base64解码
              const decodedStr = atob(newRecord.photos)
              // 尝试解析解码后的字符串
              const photos = JSON.parse(decodedStr)
              if (Array.isArray(photos)) {
                photos.forEach(photoData => {
                  if (typeof photoData === 'string') {
                    if (photoData.startsWith('data:image/')) {
                      // 直接使用Base64字符串作为预览
                      parsedPhotos.push({
                        id: generateId(),
                        file: null,
                        preview: photoData
                      })
                    } else {
                      // 假设是Base64编码的图片数据
                      parsedPhotos.push({
                        id: generateId(),
                        file: null,
                        preview: 'data:image/jpeg;base64,' + photoData
                      })
                    }
                  }
                })
              }
            } catch (e) {
              console.error('Error processing Base64 photos:', e)
              // 如果解码失败，尝试直接作为Base64图片处理
              parsedPhotos.push({
                id: generateId(),
                file: null,
                preview: 'data:image/jpeg;base64,' + newRecord.photos
              })
            }
          } else {
            // 尝试直接解析为JSON
            try {
              const photos = JSON.parse(newRecord.photos)
              if (Array.isArray(photos)) {
                photos.forEach(photoPath => {
                  // 检查是否是Base64字符串
                  if (photoPath.startsWith('data:image/')) {
                    // 直接使用Base64字符串作为预览
                    parsedPhotos.push({
                      id: generateId(),
                      file: null,
                      preview: photoPath
                    })
                  } else {
                    // 假设是Base64编码的图片数据
                    parsedPhotos.push({
                      id: generateId(),
                      file: null,
                      preview: 'data:image/jpeg;base64,' + photoPath
                    })
                  }
                })
              }
            } catch (e) {
              console.error('Error parsing photos from string:', e)
            }
          }
        } else if (typeof newRecord.photos === 'object' && newRecord.photos.length) {
          // 处理byte数组
          try {
            // 转换为字符串
            let str = ''
            for (let i = 0; i < newRecord.photos.length; i++) {
              str += String.fromCharCode(newRecord.photos[i])
            }

            // 检查是否是Base64编码的字符串
            if (str.length > 0 && !str.startsWith('[')) {
              // 尝试Base64解码
              const decodedStr = atob(str)
              // 尝试解析解码后的字符串
              const photos = JSON.parse(decodedStr)
              if (Array.isArray(photos)) {
                photos.forEach(photoData => {
                  if (typeof photoData === 'string') {
                    if (photoData.startsWith('data:image/')) {
                      // 直接使用Base64字符串作为预览
                      parsedPhotos.push({
                        id: generateId(),
                        file: null,
                        preview: photoData
                      })
                    } else {
                      // 假设是Base64编码的图片数据
                      parsedPhotos.push({
                        id: generateId(),
                        file: null,
                        preview: 'data:image/jpeg;base64,' + photoData
                      })
                    }
                  }
                })
              }
            } else {
              // 尝试直接解析为JSON
              const photos = JSON.parse(str)
              if (Array.isArray(photos)) {
                photos.forEach(photoData => {
                  // 检查是否是Base64字符串
                  if (photoData.startsWith('data:image/')) {
                    // 直接使用Base64字符串作为预览
                    parsedPhotos.push({
                      id: generateId(),
                      file: null,
                      preview: photoData
                    })
                  } else {
                    // 假设是Base64编码的图片数据
                    parsedPhotos.push({
                      id: generateId(),
                      file: null,
                      preview: 'data:image/jpeg;base64,' + photoData
                    })
                  }
                })
              }
            }
          } catch (e) {
            console.error('Error parsing photos from byte array:', e)
          }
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

// 添加食物项
const addFoodItem = () => {
  localForm.value.foodItems.push({ name: '', amount: '', unit: '份' })
}

// 移除食物项
const removeFoodItem = (index) => {
  if (localForm.value.foodItems.length > 1) {
    localForm.value.foodItems.splice(index, 1)
  }
}

// 处理表单提交
const handleSubmit = () => {
  // 验证卡路里不能为负数
  if (localForm.value.calories && parseFloat(localForm.value.calories) < 0) {
    emit('error', '卡路里不能为负数')
    return
  }
  
  // 提交表单数据
  emit('submit', { ...localForm.value })
}

// 打开图片查看器
const openImageViewer = (imageUrl) => {
  emit('openImageViewer', imageUrl)
}

// 重置表单
const resetForm = () => {
  localForm.value = {
    mealType: '早餐',
    recordTime: getBeijingTime(),
    foodItems: [{ name: '', amount: '', unit: '份' }],
    calories: '',
    totalCarbs: '',
    totalProtein: '',
    totalFat: '',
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

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 8px;
}

.quick-tag {
  display: inline-block;
  padding: 4px 12px;
  background-color: var(--bg-card, #f5f5f5);
  border: 1px solid var(--border-color, #e0e0e0);
  border-radius: 16px;
  font-size: 13px;
  color: var(--text-primary, #333);
  cursor: pointer;
  transition: all 0.2s ease;
  user-select: none;
}

.quick-tag:hover {
  background-color: var(--theme-color, #6366f1);
  color: #fff;
  border-color: var(--theme-color, #6366f1);
}

.food-form__item-row {
  display: flex;
  flex-direction: row;
  gap: 8px;
  flex: 1;
}

.food-form__item-row > .form__input:first-child {
  flex: 2;
}

.food-form__item-row > .form__input:nth-child(2) {
  flex: 1;
}
</style>
