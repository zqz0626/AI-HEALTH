<template>
  <div class="layout">
    <Sidebar />
    
    <div class="layout__main-content">
      <Header :title="title" />
      
      <div class="layout__content">
        <slot></slot>
      </div>
    </div>
    
    <!-- AI小助手 -->
    <div class="layout__ai-assistant">
      <AiAssistant />
    </div>

    <!-- 新用户引导 -->
    <Onboarding :isOpen="showOnboarding" @close="showOnboarding = false" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import AiAssistant from '../modules/ai/AiAssistant.vue'
import Onboarding from './Onboarding.vue'

const props = defineProps({
  title: {
    type: String,
    default: '健康管理'
  }
})

const showOnboarding = ref(false)

onMounted(() => {
  const isCompleted = localStorage.getItem('onboardingCompleted')
  if (!isCompleted) {
    showOnboarding.value = true
  }
})
</script>

<style>
/* 样式已在main.css中统一导入 */
</style>