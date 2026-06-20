<template>
  <div class="custom-date-picker">
    <input
      :type="dateOnly ? 'date' : 'datetime-local'"
      :id="inputId"
      v-model="inputValue"
      @change="handleChange"
      class="form__input"
      :placeholder="placeholder"
      :max="dateOnly ? maxDate : maxDateTime"
    />
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '年/月/日'
  },
  inputId: {
    type: String,
    default: `date-picker-${Date.now()}`
  },
  dateOnly: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const inputValue = ref(props.modelValue)

// 计算最大日期时间（当前北京时间）
const maxDateTime = computed(() => {
  const now = new Date()
  const beijingTime = new Date(now.getTime() + (8 * 60 * 60 * 1000))
  return beijingTime.toISOString().slice(0, 16)
})

// 计算最大日期（当前北京时间，仅日期）
const maxDate = computed(() => {
  const now = new Date()
  const beijingTime = new Date(now.getTime() + (8 * 60 * 60 * 1000))
  return beijingTime.toISOString().slice(0, 10)
})



const handleChange = (event) => {
  emit('update:modelValue', event.target.value)
}

watch(
  () => props.modelValue,
  (newValue) => {
    inputValue.value = newValue
  }
)
</script>

