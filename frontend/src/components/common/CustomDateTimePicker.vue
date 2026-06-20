<template>
  <div class="custom-date-time-picker">
    <input
      type="datetime-local"
      :id="id"
      v-model="inputValue"
      @change="handleChange"
      class="form__input"
      :placeholder="placeholder"
      :max="maxDateTime"
    />
  </div>
</template>

<script setup>
import { ref, watch, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '年/月/日 --:--'
  },
  id: {
    type: String,
    default: `date-time-picker-${Date.now()}`
  }
})

const emit = defineEmits(['update:modelValue'])

const inputValue = ref(props.modelValue)
const currentTime = ref(new Date())
let timer = null

// 计算最大日期时间（当前北京时间）- 实时更新
const maxDateTime = computed(() => {
  const beijingTime = new Date(currentTime.value.getTime() + (8 * 60 * 60 * 1000))
  return beijingTime.toISOString().slice(0, 16)
})

const handleChange = (event) => {
  emit('update:modelValue', event.target.value)
}

onMounted(() => {
  // 每秒更新当前时间
  timer = setInterval(() => {
    currentTime.value = new Date()
  }, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})

watch(
  () => props.modelValue,
  (newValue) => {
    inputValue.value = newValue
  }
)
</script>