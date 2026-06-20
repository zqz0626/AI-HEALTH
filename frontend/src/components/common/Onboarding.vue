<template>
  <teleport to="body">
    <div v-if="isOpen" class="onboarding__overlay" @click.self="closeOnboarding">
      <div class="onboarding__modal">
        <div class="onboarding__progress">
          <div class="onboarding__progress-bar" :style="{ width: progressPercent + '%' }"></div>
        </div>
        <div class="onboarding__steps-indicator">
          <span
            v-for="s in 3"
            :key="s"
            :class="['onboarding__step-dot', {
              'onboarding__step-dot--active': step >= s,
              'onboarding__step-dot--current': step === s
            }]"
          >{{ s }}</span>
        </div>

        <!-- Step 1: 基本信息 -->
        <div v-if="step === 1" class="onboarding__step">
          <div class="onboarding__step-icon">
            <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
              <circle cx="12" cy="7" r="4"></circle>
            </svg>
          </div>
          <h2 class="onboarding__title">欢迎来到 AI Health！</h2>
          <p class="onboarding__desc">请先填写您的基本信息，帮助我们更好地为您服务</p>
          <div class="onboarding__form">
            <div class="onboarding__form-row">
              <div class="onboarding__form-group">
                <label class="onboarding__label">身高 (cm)</label>
                <input v-model="form.height" type="number" placeholder="170" class="onboarding__input" />
              </div>
              <div class="onboarding__form-group">
                <label class="onboarding__label">体重 (kg)</label>
                <input v-model="form.weight" type="number" placeholder="65" class="onboarding__input" />
              </div>
            </div>
            <div class="onboarding__form-row">
              <div class="onboarding__form-group">
                <label class="onboarding__label">年龄</label>
                <input v-model="form.age" type="number" placeholder="25" class="onboarding__input" />
              </div>
              <div class="onboarding__form-group">
                <label class="onboarding__label">性别</label>
                <select v-model="form.gender" class="onboarding__input">
                  <option value="">请选择</option>
                  <option value="male">男</option>
                  <option value="female">女</option>
                </select>
              </div>
            </div>
          </div>
        </div>

        <!-- Step 2: 目标设置 -->
        <div v-if="step === 2" class="onboarding__step">
          <div class="onboarding__step-icon">
            <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="10"></circle>
              <circle cx="12" cy="12" r="6"></circle>
              <circle cx="12" cy="12" r="2"></circle>
            </svg>
          </div>
          <h2 class="onboarding__title">设定您的健康目标</h2>
          <p class="onboarding__desc">告诉我们您的目标，我们将为您制定个性化方案</p>
          <div class="onboarding__form">
            <div class="onboarding__form-group">
              <label class="onboarding__label">目标体重 (kg)</label>
              <input v-model="form.targetWeight" type="number" placeholder="60" class="onboarding__input" />
            </div>
            <div class="onboarding__form-group">
              <label class="onboarding__label">运动频率</label>
              <select v-model="form.exerciseFrequency" class="onboarding__input">
                <option value="">请选择</option>
                <option value="daily">每天</option>
                <option value="weekly_3_4">每周3-4次</option>
                <option value="weekly_1_2">每周1-2次</option>
                <option value="rarely">较少运动</option>
              </select>
            </div>
            <div class="onboarding__form-group">
              <label class="onboarding__label">饮食偏好</label>
              <select v-model="form.dietPreference" class="onboarding__input">
                <option value="">请选择</option>
                <option value="balanced">均衡饮食</option>
                <option value="low_carb">低碳水</option>
                <option value="high_protein">高蛋白</option>
                <option value="vegetarian">素食</option>
                <option value="mediterranean">地中海饮食</option>
              </select>
            </div>
          </div>
        </div>

        <!-- Step 3: 完成 -->
        <div v-if="step === 3" class="onboarding__step">
          <div class="onboarding__step-icon onboarding__step-icon--success">
            <svg xmlns="http://www.w3.org/2000/svg" width="56" height="56" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
              <polyline points="22 4 12 14.01 9 11.01"></polyline>
            </svg>
          </div>
          <h2 class="onboarding__title">设置完成！</h2>
          <p class="onboarding__desc">您已完成了基本信息设置，现在可以开始使用 AI Health 了！<br/>我们将根据您的数据提供个性化的健康建议。</p>
        </div>

        <div class="onboarding__actions">
          <button v-if="step > 1" class="onboarding__btn onboarding__btn--secondary" @click="prevStep">
            上一步
          </button>
          <button v-if="step < 3" class="onboarding__btn onboarding__btn--primary" @click="nextStep">
            下一步
          </button>
          <button v-if="step === 3" class="onboarding__btn onboarding__btn--primary" @click="finishOnboarding" :disabled="saving">
            {{ saving ? '保存中...' : '开始使用' }}
          </button>
        </div>
      </div>
    </div>
  </teleport>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import userService from '../../services/userService'

const props = defineProps({
  isOpen: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close'])

const step = ref(1)
const saving = ref(false)

const form = reactive({
  height: '',
  weight: '',
  age: '',
  gender: '',
  targetWeight: '',
  exerciseFrequency: '',
  dietPreference: ''
})

const progressPercent = computed(() => {
  return (step.value / 3) * 100
})

const nextStep = () => {
  if (step.value < 3) {
    step.value++
  }
}

const prevStep = () => {
  if (step.value > 1) {
    step.value--
  }
}

const closeOnboarding = () => {
  // 不允许点击遮罩关闭
}

const finishOnboarding = async () => {
  saving.value = true
  try {
    const username = localStorage.getItem('username')
    const userId = localStorage.getItem('userId')
    if (username && userId) {
      const updateData = {
        id: userId,
        username: username,
        height: form.height ? parseFloat(form.height) : undefined,
        weight: form.weight ? parseFloat(form.weight) : undefined,
        age: form.age ? parseInt(form.age) : undefined,
        gender: form.gender || undefined,
        targetWeight: form.targetWeight ? parseFloat(form.targetWeight) : undefined,
        exerciseFrequency: form.exerciseFrequency || undefined,
        dietPreference: form.dietPreference || undefined
      }
      await userService.updateUserInfo(userId, updateData)
    }
    // 持久化密码等特殊数据更新需要 userService
    localStorage.setItem('onboardingCompleted', 'true')
    emit('close')
  } catch (err) {
    console.error('保存用户信息失败:', err)
    localStorage.setItem('onboardingCompleted', 'true')
    emit('close')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.onboarding__overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
  backdrop-filter: blur(4px);
}

.onboarding__modal {
  background: var(--bg-card, #fff);
  border-radius: 20px;
  padding: 40px;
  width: 480px;
  max-width: 90vw;
  max-height: 85vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  position: relative;
}

.onboarding__progress {
  height: 4px;
  background: var(--border-color, #e0e0e0);
  border-radius: 2px;
  margin-bottom: 24px;
  overflow: hidden;
}

.onboarding__progress-bar {
  height: 100%;
  background: var(--theme-color, #6366f1);
  border-radius: 2px;
  transition: width 0.3s ease;
}

.onboarding__steps-indicator {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-bottom: 32px;
}

.onboarding__step-dot {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  background: var(--border-color, #e0e0e0);
  color: var(--text-muted, #999);
  transition: all 0.3s ease;
}

.onboarding__step-dot--active {
  background: var(--theme-color, #6366f1);
  color: #fff;
}

.onboarding__step-dot--current {
  transform: scale(1.15);
  box-shadow: 0 0 12px rgba(99, 102, 241, 0.4);
}

.onboarding__step {
  text-align: center;
  padding: 0 20px;
}

.onboarding__step-icon {
  margin-bottom: 20px;
  color: var(--theme-color, #6366f1);
}

.onboarding__step-icon--success {
  color: #10b981;
}

.onboarding__title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary, #333);
  margin-bottom: 12px;
}

.onboarding__desc {
  font-size: 14px;
  color: var(--text-secondary, #666);
  margin-bottom: 28px;
  line-height: 1.6;
}

.onboarding__form {
  text-align: left;
}

.onboarding__form-row {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.onboarding__form-group {
  flex: 1;
  margin-bottom: 16px;
}

.onboarding__label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary, #555);
  margin-bottom: 6px;
}

.onboarding__input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--border-color, #e0e0e0);
  border-radius: 10px;
  font-size: 14px;
  background: var(--bg-page, #f9fafb);
  color: var(--text-primary, #333);
  outline: none;
  transition: border-color 0.2s ease;
  box-sizing: border-box;
}

.onboarding__input:focus {
  border-color: var(--theme-color, #6366f1);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.onboarding__actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 32px;
}

.onboarding__btn {
  padding: 12px 32px;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.onboarding__btn--primary {
  background: var(--theme-color, #6366f1);
  color: #fff;
}

.onboarding__btn--primary:hover:not(:disabled) {
  background: #5558e6;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}

.onboarding__btn--primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.onboarding__btn--secondary {
  background: var(--border-color, #e0e0e0);
  color: var(--text-secondary, #666);
}

.onboarding__btn--secondary:hover {
  background: #d0d0d0;
}
</style>
