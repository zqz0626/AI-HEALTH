<template>
  <div v-if="props.isOpen" class="modal__overlay" @click="close">
    <div class="modal__container" @click.stop>
      <div class="modal__header">
        <h3>裁剪头像</h3>
        <button class="modal__close-btn" @click="close">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
      </div>
      
      <div class="modal__content">
        <div class="crop-preview-container">
          <!-- 主裁剪区域 -->
          <div class="crop-main-area">
            <!-- 左侧裁剪区 -->
            <div class="crop-container" ref="cropContainer">
              <img 
                ref="cropImageRef"
                :src="props.imageUrl" 
                alt="裁剪图片" 
                class="crop-image"
                @load="initializeCrop"
              >
              <div class="crop-area" ref="cropArea" @mousedown="handleMouseDown"></div>
            </div>
            
            <!-- 右侧预览和操作区 -->
            <div class="crop-right-panel">
              <!-- 预览 -->
              <div class="preview-container">
                <div class="preview-title">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                    <circle cx="12" cy="12" r="3"></circle>
                  </svg>
                  <span>预览</span>
                </div>
                <div class="preview-box">
                  <img :src="previewUrl" alt="预览" class="preview-image" v-if="previewUrl">
                  <div class="preview-placeholder" v-else>
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                      <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                      <circle cx="8.5" cy="8.5" r="1.5"></circle>
                      <polyline points="21 15 16 10 5 21"></polyline>
                    </svg>
                  </div>
                </div>
              </div>
              
              <!-- 操作按钮 -->
              <div class="preview-actions">
                <button class="preview-btn" @click="resetCrop" title="重置">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="23 4 23 10 17 10"></polyline>
                    <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"></path>
                  </svg>
                  <span>重置</span>
                </button>
                <button class="preview-btn" @click="rotateImage" title="旋转">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="23 4 23 10 17 10"></polyline>
                    <path d="M1 4v6h6"></path>
                    <path d="M3.51 15a9 9 0 1 0 2.13-9.36L1 10"></path>
                  </svg>
                  <span>旋转</span>
                </button>
              </div>
            </div>
          </div>
          
          <!-- 底部工具栏 -->
          <div class="crop-toolbar">
            <button class="toolbar-btn" @click="close">
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
              <span>取消</span>
            </button>
            <button class="toolbar-btn" @click="cropImage">
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="20 6 9 17 4 12"></polyline>
              </svg>
              <span>确认裁剪</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  isOpen: {
    type: Boolean,
    default: false
  },
  imageUrl: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['close', 'crop'])

const cropContainer = ref(null)
const cropImageRef = ref(null)
const cropArea = ref(null)
const previewUrl = ref('')

// 保存原始图片URL，用于重置
const originalImageUrl = ref('')

// 裁剪区域的位置和大小
const cropAreaInfo = ref({
  x: 0,
  y: 0,
  width: 200,
  height: 200
})

// 鼠标状态
const isDragging = ref(false)
const startX = ref(0)
const startY = ref(0)
const startCropX = ref(0)
const startCropY = ref(0)

// 裁剪框最小大小
const minCropSize = 50
// 裁剪框最大大小
const maxCropSize = 1000

// 关闭裁剪器
const close = () => {
  emit('close')
  resetCrop()
}

// 重置裁剪状态 - 恢复默认裁剪区域和原始图片（包括旋转）
const resetCrop = () => {
  // 恢复原始图片（重置旋转）
  if (originalImageUrl.value && cropImageRef.value) {
    cropImageRef.value.src = originalImageUrl.value
  }
  // 重新初始化裁剪区域到默认状态
  setTimeout(() => {
    initializeCrop()
  }, 100)
}

// 旋转图片
const rotateImage = () => {
  if (!cropImageRef.value) return
  
  // 获取当前图片
  const img = cropImageRef.value
  
  // 如果是第一次旋转，保存原始图片URL
  if (!originalImageUrl.value) {
    originalImageUrl.value = img.src
  }
  
  // 创建画布进行旋转
  const canvas = document.createElement('canvas')
  const ctx = canvas.getContext('2d')
  
  if (!ctx) return
  
  // 交换宽高
  canvas.width = img.naturalHeight
  canvas.height = img.naturalWidth
  
  // 旋转90度
  ctx.translate(canvas.width / 2, canvas.height / 2)
  ctx.rotate(90 * Math.PI / 180)
  ctx.drawImage(img, -img.naturalWidth / 2, -img.naturalHeight / 2)
  
  // 转换为图片URL
  const rotatedImageUrl = canvas.toDataURL('image/jpeg', 1.0)
  
  // 更新图片源
  img.src = rotatedImageUrl
  
  // 重置裁剪区域
  setTimeout(() => {
    initializeCrop()
  }, 100)
}

// 初始化裁剪区域
const initializeCrop = () => {
  if (!cropContainer.value || !cropImageRef.value || !cropArea.value) {
    return
  }

  // 保存原始图片URL（如果还没有保存）
  if (!originalImageUrl.value && cropImageRef.value.src) {
    originalImageUrl.value = cropImageRef.value.src
  }

  const containerWidth = cropContainer.value.clientWidth
  const containerHeight = cropContainer.value.clientHeight

  // 设置裁剪区域的默认位置和大小
  const cropSize = Math.min(200, containerWidth - 40, containerHeight - 40)
  cropAreaInfo.value = {
    x: (containerWidth - cropSize) / 2,
    y: (containerHeight - cropSize) / 2,
    width: cropSize,
    height: cropSize
  }

  // 更新裁剪区域样式
  updateCropAreaStyle()
  // 重新添加滚轮事件监听器
  addWheelListener()
  // 生成预览
  generatePreview()
}

// 更新裁剪区域样式
const updateCropAreaStyle = () => {
  if (!cropArea.value) return
  
  cropArea.value.style.left = `${cropAreaInfo.value.x}px`
  cropArea.value.style.top = `${cropAreaInfo.value.y}px`
  cropArea.value.style.width = `${cropAreaInfo.value.width}px`
  cropArea.value.style.height = `${cropAreaInfo.value.height}px`
}

// 处理鼠标按下事件
const handleMouseDown = (event) => {
  isDragging.value = true
  startX.value = event.clientX
  startY.value = event.clientY
  startCropX.value = cropAreaInfo.value.x
  startCropY.value = cropAreaInfo.value.y
  
  // 添加鼠标移动和释放事件监听器
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
}

// 处理鼠标移动事件
const handleMouseMove = (event) => {
  if (!isDragging.value) return
  
  const deltaX = event.clientX - startX.value
  const deltaY = event.clientY - startY.value
  
  // 更新裁剪区域位置
  cropAreaInfo.value.x = startCropX.value + deltaX
  cropAreaInfo.value.y = startCropY.value + deltaY
  
  // 确保裁剪区域不超出容器
  if (cropContainer.value) {
    const containerWidth = cropContainer.value.clientWidth
    const containerHeight = cropContainer.value.clientHeight
    
    cropAreaInfo.value.x = Math.max(0, Math.min(cropAreaInfo.value.x, containerWidth - cropAreaInfo.value.width))
    cropAreaInfo.value.y = Math.max(0, Math.min(cropAreaInfo.value.y, containerHeight - cropAreaInfo.value.height))
  }
  
  // 更新裁剪区域样式
  updateCropAreaStyle()
  // 生成预览
  generatePreview()
}

// 处理鼠标释放事件
const handleMouseUp = () => {
  isDragging.value = false
  // 移除事件监听器
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
}

// 添加鼠标滚轮事件监听器
const addWheelListener = () => {
  if (cropContainer.value) {
    // 先移除现有的监听器，避免重复绑定
    cropContainer.value.removeEventListener('wheel', handleWheel)
    // 添加新的监听器
    cropContainer.value.addEventListener('wheel', handleWheel)
  }
}

// 处理鼠标滚轮事件（缩放裁剪框）
const handleWheel = (event) => {
  event.preventDefault()
  
  if (!cropContainer.value || !cropArea.value) return
  
  // 计算缩放比例
    const delta = event.deltaY > 0 ? 0.95 : 1.05
  
  // 计算鼠标在容器内的位置
  const rect = cropContainer.value.getBoundingClientRect()
  const mouseX = event.clientX - rect.left
  const mouseY = event.clientY - rect.top
  
  // 计算鼠标在裁剪框内的相对位置
  const cropRect = cropArea.value.getBoundingClientRect()
  const relativeX = (mouseX - cropAreaInfo.value.x) / cropAreaInfo.value.width
  const relativeY = (mouseY - cropAreaInfo.value.y) / cropAreaInfo.value.height
  
  // 计算新的裁剪框大小
  const newWidth = Math.max(minCropSize, Math.min(cropAreaInfo.value.width * delta, maxCropSize))
  const newHeight = Math.max(minCropSize, Math.min(cropAreaInfo.value.height * delta, maxCropSize))
  
  // 计算新的裁剪框位置，保持鼠标相对位置不变
  const newX = cropAreaInfo.value.x - (newWidth - cropAreaInfo.value.width) * relativeX
  const newY = cropAreaInfo.value.y - (newHeight - cropAreaInfo.value.height) * relativeY
  
  // 确保裁剪框不超出容器
  if (cropContainer.value) {
    const containerWidth = cropContainer.value.clientWidth
    const containerHeight = cropContainer.value.clientHeight
    
    // 调整位置，确保裁剪框在容器内
    const adjustedX = Math.max(0, Math.min(newX, containerWidth - newWidth))
    const adjustedY = Math.max(0, Math.min(newY, containerHeight - newHeight))
    
    // 更新裁剪区域信息
    cropAreaInfo.value = {
      x: adjustedX,
      y: adjustedY,
      width: newWidth,
      height: newHeight
    }
    
    // 更新裁剪区域样式
    updateCropAreaStyle()
    // 生成预览
    generatePreview()
  }
}

// 生成预览
const generatePreview = () => {
  if (!cropImageRef.value || !cropArea.value || !cropContainer.value) return
  
  try {
    const canvas = document.createElement('canvas')
    const ctx = canvas.getContext('2d')
    
    if (!ctx) {
      console.error('生成预览失败: 无法获取画布上下文')
      return
    }
    
    // 设置画布大小
    const previewSize = 150
    canvas.width = previewSize
    canvas.height = previewSize
    
    // 计算裁剪参数
    const image = cropImageRef.value
    const imageWidth = image.naturalWidth || image.width
    const imageHeight = image.naturalHeight || image.height
    
    // 获取图片在容器中的位置和大小
    const containerRect = cropContainer.value.getBoundingClientRect()
    const imageRect = image.getBoundingClientRect()
    
    // 计算图片的显示尺寸和位置
    const displayWidth = imageRect.width
    const displayHeight = imageRect.height
    const imageLeft = imageRect.left - containerRect.left
    const imageTop = imageRect.top - containerRect.top
    
    // 计算缩放比例
    const scaleX = imageWidth / displayWidth
    const scaleY = imageHeight / displayHeight
    
    // 计算实际裁剪区域（相对于原始图片）
    let actualCropX = (cropAreaInfo.value.x - imageLeft) * scaleX
    let actualCropY = (cropAreaInfo.value.y - imageTop) * scaleY
    let actualCropWidth = cropAreaInfo.value.width * scaleX
    let actualCropHeight = cropAreaInfo.value.height * scaleY
    
    // 调整裁剪参数，确保在有效范围内
    actualCropX = Math.max(0, actualCropX)
    actualCropY = Math.max(0, actualCropY)
    actualCropWidth = Math.max(0, Math.min(actualCropWidth, imageWidth - actualCropX))
    actualCropHeight = Math.max(0, Math.min(actualCropHeight, imageHeight - actualCropY))
    
    // 确保裁剪参数有效
    if (actualCropWidth <= 0 || actualCropHeight <= 0) {
      console.error('生成预览失败: 裁剪参数无效')
      return
    }
    
    // 绘制裁剪后的图片
    ctx.drawImage(
      image,
      actualCropX,
      actualCropY,
      actualCropWidth,
      actualCropHeight,
      0,
      0,
      previewSize,
      previewSize
    )
    
    // 生成预览URL
    if (previewUrl.value) {
      URL.revokeObjectURL(previewUrl.value)
    }
    previewUrl.value = canvas.toDataURL('image/jpeg', 1.0)
  } catch (error) {
    console.error('生成预览失败:', error)
  }
}

// 裁剪图片
const cropImage = () => {
  if (!cropImageRef.value || !cropContainer.value) {
    console.error('裁剪图片失败: 图片元素不存在')
    return
  }
  
  try {
    const canvas = document.createElement('canvas')
    const ctx = canvas.getContext('2d')
    
    if (!ctx) {
      console.error('裁剪图片失败: 无法获取画布上下文')
      return
    }
    
    // 设置画布大小为固定值，确保头像大小一致
    const avatarSize = 300
    canvas.width = avatarSize
    canvas.height = avatarSize
    
    // 计算裁剪参数
    const image = cropImageRef.value
    const naturalWidth = image.naturalWidth || image.width
    const naturalHeight = image.naturalHeight || image.height
    
    if (naturalWidth === 0 || naturalHeight === 0) {
      console.error('裁剪图片失败: 图片尺寸无效')
      return
    }
    
    // 获取图片在容器中的位置和大小
    const containerRect = cropContainer.value.getBoundingClientRect()
    const imageRect = image.getBoundingClientRect()
    
    // 计算图片的显示尺寸和位置
    const displayWidth = imageRect.width
    const displayHeight = imageRect.height
    const imageLeft = imageRect.left - containerRect.left
    const imageTop = imageRect.top - containerRect.top
    
    // 计算缩放比例
    const scaleX = naturalWidth / displayWidth
    const scaleY = naturalHeight / displayHeight
    
    // 确保缩放比例有效
    if (isNaN(scaleX) || isNaN(scaleY) || scaleX <= 0 || scaleY <= 0) {
      console.error('裁剪图片失败: 缩放比例无效')
      return
    }
    
    // 计算实际裁剪区域（相对于原始图片）
    let actualCropX = (cropAreaInfo.value.x - imageLeft) * scaleX
    let actualCropY = (cropAreaInfo.value.y - imageTop) * scaleY
    let actualCropWidth = cropAreaInfo.value.width * scaleX
    let actualCropHeight = cropAreaInfo.value.height * scaleY
    
    // 调整裁剪参数，确保在有效范围内
    actualCropX = Math.max(0, actualCropX)
    actualCropY = Math.max(0, actualCropY)
    actualCropWidth = Math.max(0, Math.min(actualCropWidth, naturalWidth - actualCropX))
    actualCropHeight = Math.max(0, Math.min(actualCropHeight, naturalHeight - actualCropY))
    
    // 确保裁剪参数有效
    if (actualCropWidth <= 0 || actualCropHeight <= 0) {
      console.error('裁剪图片失败: 裁剪参数无效')
      return
    }
    
    // 裁剪并绘制到画布
    try {
      ctx.drawImage(
        image,
        actualCropX,
        actualCropY,
        actualCropWidth,
        actualCropHeight,
        0,
        0,
        avatarSize,
        avatarSize
      )
    } catch (drawError) {
      console.error('绘制图片失败:', drawError)
      return
    }
    
    // 将画布转换为Blob
    canvas.toBlob((blob) => {
      if (blob) {
        // 创建一个新的File对象
        const croppedFile = new File([blob], 'avatar.jpg', {
          type: 'image/jpeg',
          lastModified: Date.now()
        })
        
        // 发送裁剪结果
        emit('crop', croppedFile)
        // 关闭裁剪器
        close()
      } else {
        console.error('裁剪图片失败: 无法创建Blob')
      }
    }, 'image/jpeg', 1.0)
  } catch (error) {
    console.error('裁剪图片失败:', error)
  }
}

// 生命周期钩子
onMounted(() => {
  // 添加鼠标事件监听器
  if (cropArea.value) {
    cropArea.value.addEventListener('mousedown', handleMouseDown)
  }
  // 添加滚轮事件监听器
  addWheelListener()
})

onUnmounted(() => {
  // 移除事件监听器
  if (cropArea.value) {
    cropArea.value.removeEventListener('mousedown', handleMouseDown)
  }
  if (cropContainer.value) {
    cropContainer.value.removeEventListener('wheel', handleWheel)
  }
  // 释放预览URL
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }
})

// 监听图片URL变化
watch(() => props.imageUrl, (newUrl) => {
  if (newUrl) {
    // 重置裁剪状态
    resetCrop()
  }
})
</script>
