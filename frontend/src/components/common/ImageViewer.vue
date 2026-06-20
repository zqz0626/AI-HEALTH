<template>
  <div v-if="props.isOpen" class="image-viewer-overlay" @click="close">
    <div class="image-viewer-content" @click.stop>
      <button class="close-btn" @click="close">
        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <line x1="18" y1="6" x2="6" y2="18"></line>
          <line x1="6" y1="6" x2="18" y2="18"></line>
        </svg>
      </button>
      
      <div class="image-container-wrapper" @click.stop>
        <div 
          class="image-container"
          :style="{ transform: `translate(${position.x}px, ${position.y}px) scale(${zoom})` }"
          @wheel="handleWheel"
          @mousedown="handleMouseDown"
        >
          <img 
            :src="props.imageUrl" 
            alt="查看图片" 
            class="view-image"
          >
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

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

const emit = defineEmits(['close'])

// 图片状态
const zoom = ref(1)
const position = ref({ x: 0, y: 0 })

// 拖动状态
const isDragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })

// 关闭模态框
const close = () => {
  emit('close')
  // 重置图片状态
  zoom.value = 1
  position.value = { x: 0, y: 0 }
  isDragging.value = false
}

// 处理鼠标滚轮事件
const handleWheel = (event) => {
  event.preventDefault()
  const delta = event.deltaY > 0 ? -0.1 : 0.1
  if ((zoom.value > 0.5 || delta > 0) && (zoom.value < 3 || delta < 0)) {
    zoom.value += delta
  }
}

// 处理鼠标按下事件
const handleMouseDown = (event) => {
  if (event.button !== 0) return
  event.preventDefault()
  isDragging.value = true
  dragStart.value = {
    x: event.clientX - position.value.x,
    y: event.clientY - position.value.y
  }
  
  // 添加全局事件监听器
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
}

// 处理鼠标移动事件
const handleMouseMove = (event) => {
  if (isDragging.value) {
    event.preventDefault()
    position.value = {
      x: event.clientX - dragStart.value.x,
      y: event.clientY - dragStart.value.y
    }
  }
}

// 处理鼠标抬起事件
const handleMouseUp = () => {
  isDragging.value = false
  
  // 移除全局事件监听器
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
}
</script>

<style scoped>
.image-viewer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(0, 0, 0, 0.9);
  z-index: 9999;
}

.image-viewer-content {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.close-btn {
  position: fixed;
  top: 20px;
  right: 20px;
  background: rgba(0, 0, 0, 0.5);
  border: none;
  color: white;
  font-size: 24px;
  cursor: pointer;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;
  z-index: 10000;
}

.close-btn:hover {
  background-color: rgba(255, 255, 255, 0.2);
  transform: scale(1.1);
}

.image-container-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: auto;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-container {
  position: relative;
  cursor: grab;
  user-select: none;
  transition: transform 0.1s ease-out;
}

.image-container:active {
  cursor: grabbing;
}

.view-image {
  max-width: 90vw;
  max-height: 90vh;
  object-fit: contain;
  display: block;
}
</style>