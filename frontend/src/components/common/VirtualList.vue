<template>
  <div ref="containerRef" class="virtual-list-container" @scroll="handleScroll">
    <div class="virtual-list-phantom" :style="{ height: `${totalHeight}px` }"></div>
    <div class="virtual-list-content" :style="{ transform: `translateY(${offsetY}px)` }">
      <div
        v-for="item in visibleItems"
        :key="item.id || item.key"
        class="virtual-list-item"
        :style="{ height: `${itemHeight}px` }"
      >
        <slot :item="item.data" :index="item.index" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'

const props = defineProps({
  items: {
    type: Array,
    default: () => []
  },
  itemHeight: {
    type: Number,
    default: 200
  },
  bufferSize: {
    type: Number,
    default: 5
  }
})

const containerRef = ref(null)
const scrollTop = ref(0)
const containerHeight = ref(0)

// 计算总高度
const totalHeight = computed(() => {
  return props.items.length * props.itemHeight
})

// 计算可见区域的起始索引
const startIndex = computed(() => {
  const index = Math.floor(scrollTop.value / props.itemHeight)
  return Math.max(0, index - props.bufferSize)
})

// 计算可见区域的结束索引
const endIndex = computed(() => {
  const visibleCount = Math.ceil(containerHeight.value / props.itemHeight)
  const index = Math.floor(scrollTop.value / props.itemHeight) + visibleCount
  return Math.min(props.items.length - 1, index + props.bufferSize)
})

// 计算可见项目
const visibleItems = computed(() => {
  const items = []
  for (let i = startIndex.value; i <= endIndex.value && i < props.items.length; i++) {
    items.push({
      id: props.items[i].id || `item-${i}`,
      key: `item-${i}`,
      index: i,
      data: props.items[i]
    })
  }
  return items
})

// 计算偏移量
const offsetY = computed(() => {
  return startIndex.value * props.itemHeight
})

// 处理滚动事件
let scrollTimer = null
const handleScroll = () => {
  if (scrollTimer) return
  scrollTimer = requestAnimationFrame(() => {
    if (containerRef.value) {
      scrollTop.value = containerRef.value.scrollTop
    }
    scrollTimer = null
  })
}

// 更新容器高度
const updateContainerHeight = () => {
  if (containerRef.value) {
    containerHeight.value = containerRef.value.clientHeight
  }
}

// 监听items变化
watch(() => props.items, () => {
  nextTick(() => {
    updateContainerHeight()
  })
}, { deep: true })

// 监听滚动到顶部或底部
const emit = defineEmits(['scrollToTop', 'scrollToBottom'])

let lastScrollTop = 0
const handleScrollEvents = () => {
  if (!containerRef.value) return
  
  const currentScrollTop = containerRef.value.scrollTop
  const maxScrollTop = totalHeight.value - containerHeight.value
  
  // 滚动到顶部
  if (currentScrollTop <= 0 && lastScrollTop > 0) {
    emit('scrollToTop')
  }
  
  // 滚动到底部
  if (currentScrollTop >= maxScrollTop - 10 && lastScrollTop < maxScrollTop - 10) {
    emit('scrollToBottom')
  }
  
  lastScrollTop = currentScrollTop
}

// ResizeObserver 监听容器大小变化
let resizeObserver = null

onMounted(() => {
  updateContainerHeight()
  
  // 使用 ResizeObserver 监听容器大小变化
  if (window.ResizeObserver) {
    resizeObserver = new ResizeObserver(() => {
      updateContainerHeight()
    })
    resizeObserver.observe(containerRef.value)
  }
  
  // 监听滚动事件
  containerRef.value?.addEventListener('scroll', handleScrollEvents, { passive: true })
})

onUnmounted(() => {
  if (resizeObserver && containerRef.value) {
    resizeObserver.unobserve(containerRef.value)
  }
  containerRef.value?.removeEventListener('scroll', handleScrollEvents)
  if (scrollTimer) {
    cancelAnimationFrame(scrollTimer)
  }
})

// 暴露方法
const scrollToIndex = (index) => {
  if (containerRef.value) {
    containerRef.value.scrollTop = index * props.itemHeight
  }
}

const scrollToTop = () => {
  if (containerRef.value) {
    containerRef.value.scrollTop = 0
  }
}

const scrollToBottom = () => {
  if (containerRef.value) {
    containerRef.value.scrollTop = totalHeight.value
  }
}

defineExpose({
  scrollToIndex,
  scrollToTop,
  scrollToBottom
})
</script>

<style scoped>
.virtual-list-container {
  position: relative;
  overflow-y: auto;
  height: 100%;
  width: 100%;
}

.virtual-list-phantom {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: -1;
}

.virtual-list-content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  will-change: transform;
}

.virtual-list-item {
  box-sizing: border-box;
}
</style>
