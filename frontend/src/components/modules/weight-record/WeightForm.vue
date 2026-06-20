<template>
  <div class="weight-form">
    <form @submit.prevent="handleSubmit">
      <div class="form__grid">
        <!-- 第一行：体重和记录日期 -->
        <div class="form__group form__group--full-width">
          <div class="layout__two-column">
            <div class="weight-container">
              <label for="weight" class="form__label">体重（kg）</label>
              <input type="number" id="weight" v-model="formData.weight" step="0.1" required class="form__input" placeholder="请输入体重">
            </div>
            <div class="date-container">
              <label for="recordDate" class="form__label">记录日期</label>
              <CustomDateTimePicker id="recordDate" v-model="formData.recordDate" required />
            </div>
          </div>
        </div>
        
        <!-- 备注 -->
        <div class="form__group form__group--full-width">
          <label for="notes" class="form__label">备注（选填）</label>
          <textarea id="notes" v-model="formData.notes" rows="3" class="form__textarea"></textarea>
        </div>
      </div>
      <div class="form__submit-container">
        <button type="submit" class="form__submit-btn">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          <span>{{ isEdit ? '保存修改' : '提交记录' }}</span>
        </button>
      </div>
    </form>
  </div>
</template>



<script setup>
import { ref, onMounted } from 'vue'
import CustomDateTimePicker from '../../common/CustomDateTimePicker.vue'

// 获取北京时间（UTC+8）的辅助函数
const getBeijingTime = () => {
  const now = new Date()
  const beijingTime = new Date(now.getTime() + (8 * 60 * 60 * 1000))
  return beijingTime.toISOString().slice(0, 16)
}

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

const emit = defineEmits(['submit', 'error'])

const formData = ref({
  weight: '',
  recordDate: getBeijingTime(),
  notes: ''
})

onMounted(() => {
  if (props.record) {
    // 处理日期格式，确保兼容datetime-local控件
    let recordDate = props.record.recordDate
    if (recordDate) {
      // 尝试将后端返回的日期格式转换为datetime-local需要的格式
      if (typeof recordDate === 'string') {
        // 如果是字符串，尝试解析为日期对象
        try {
          const date = new Date(recordDate)
          // 调整为北京时间（UTC+8）
          const beijingTime = new Date(date.getTime() + (8 * 60 * 60 * 1000))
          recordDate = beijingTime.toISOString().slice(0, 16)
        } catch (e) {
          console.error('Error parsing recordDate:', e)
        }
      } else if (recordDate instanceof Date) {
        // 如果是日期对象，调整为北京时间（UTC+8）
        const beijingTime = new Date(recordDate.getTime() + (8 * 60 * 60 * 1000))
        recordDate = beijingTime.toISOString().slice(0, 16)
      }
    }
    
    formData.value = {
      weight: props.record.weight.toString(),
      recordDate: recordDate || getBeijingTime(),
      notes: props.record.notes || ''
    }
  }
})

const handleSubmit = () => {
  if (!formData.value.weight) {
    emit('error', '请输入体重')
    return
  }
  
  const weight = parseFloat(formData.value.weight)
  if (isNaN(weight) || weight <= 0) {
    emit('error', '请输入有效的体重值')
    return
  }
  
  emit('submit', {
    weight: weight,
    recordDate: formData.value.recordDate,
    notes: formData.value.notes
  })
}

// 重置表单
const resetForm = () => {
  formData.value = {
    weight: '',
    recordDate: getBeijingTime(),
    notes: ''
  }
}

// 暴露方法给父组件
defineExpose({
  resetForm
})
</script>