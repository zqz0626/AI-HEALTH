<template>
  <Layout title="体重记录">
    <div class="record__content">
      <div class="record__container">
        <!-- 消息提示 -->
        <div v-if="showMessage" class="record__message-toast" :class="messageType">
          {{ message }}
        </div>
        
        <!-- 体重记录表单 -->
        <div class="record__section">
          <div class="record__section-header">
            <div class="record__section-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="5" r="3"></circle>
                <path d="M19 12c-1.5 0-3-1-3-2.5s1.5-2.5 3-2.5 3 1 3 2.5-1.5 2.5-3 2.5z"></path>
                <path d="M5 12c1.5 0 3-1 3-2.5S6.5 7 5 7 2 8 2 9.5 3.5 12 5 12z"></path>
                <path d="M12 22c4.4 0 8-3.6 8-8s-3.6-8-8-8-8 3.6-8 8 3.6 8 8 8z"></path>
              </svg>
            </div>
            <div class="record__section-header-content">
              <h3 class="record__section-title">添加体重记录</h3>
              <p class="record__section-hint">如实记录以保证使用效果</p>
            </div>
          </div>
          <div class="record__section-content">
            <WeightForm
              ref="weightFormRef"
              @submit="handleAddRecord"
              @error="handleFormError"
            />
          </div>
        </div>
        
        <!-- 体重记录列表 -->
        <div class="record__section">
          <WeightRecordList 
            :records="records"
            @showDetails="showRecordDetails"
            @edit="editRecord"
            @delete="handleDeleteRecords"
            @toggleFavorite="toggleFavorite"
            @showChart="showChart"
            @show-message="showToast"
          />
        </div>
      </div>
    </div>
    
    <!-- 查看记录模态框 -->
    <div v-if="showViewModal" class="modal__overlay" @click="closeViewModal">
      <div class="modal__container" @click.stop>
        <div class="modal__content">
          <div class="modal__header">
            <h3>查看体重记录</h3>
            <button @click="closeViewModal" class="modal__close-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <div class="modal__body">
            <div v-if="currentViewRecord">
              <div class="record__detail-row">
                <div class="record__detail-item">
                  <label>体重</label>
                  <span class="record__detail-value">{{ currentViewRecord.weight }} kg</span>
                </div>
                <div class="record__detail-item">
                  <label>记录日期</label>
                  <span class="record__detail-value">{{ formatDate(currentViewRecord.recordDate) }}</span>
                </div>
              </div>
              
              <div v-if="currentViewRecord.notes" class="record__detail-section">
                <h4>备注</h4>
                <p class="record__notes">{{ currentViewRecord.notes }}</p>
              </div>
            </div>
          </div>
          <div class="form__submit-container">
            <button @click="editRecord(currentViewRecord)" class="form__submit-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
              </svg>
              <span>编辑</span>
            </button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 编辑记录模态框 -->
    <div v-if="showEditModal" class="modal__overlay" @click="closeEditModal">
      <div class="modal__container" @click.stop>
        <div class="modal__content">
          <div class="modal__header">
            <h3>编辑体重记录</h3>
            <button @click="closeEditModal" class="modal__close-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <div class="modal__body">
            <WeightForm 
              :record="currentEditRecord"
              :isEdit="true"
              @submit="handleEditSubmit"
              @error="handleFormError"
            />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 删除确认模态框 -->
    <div v-if="showDeleteModal" class="modal__overlay" @click="closeDeleteModal">
      <div class="delete-modal__container" @click.stop>
        <div class="delete-modal__header">
          <h3>确认删除</h3>
        </div>
        <div class="delete-modal__body">
          <p>确定要删除这条体重记录吗？此操作不可撤销。</p>
          <div class="delete-modal__checkbox">
            <input type="checkbox" id="skipDeleteConfirm" v-model="skipDeleteConfirm">
            <label for="skipDeleteConfirm">本次登录不再提示</label>
          </div>
        </div>
        <div class="delete-modal__footer">
          <button @click="closeDeleteModal" class="delete-modal__btn delete-modal__btn--cancel">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
            <span>取消</span>
          </button>
          <button @click="confirmDelete" class="delete-modal__btn delete-modal__btn--delete">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="3,6 5,6 21,6"></polyline>
              <path d="M19,6v14a2,2 0 0,1 -2,2H7a2,2 0 0,1 -2,-2V6m3,0V4a2,2 0 0,1 2,-2h4a2,2 0 0,1 2,2v2"></path>
            </svg>
            <span>删除</span>
          </button>
        </div>
      </div>
    </div>
    
    <!-- 趋势图模态框 -->
    <div v-if="showChartModal" class="modal__overlay" @click="closeChartModal">
      <div class="modal__container modal__container--chart" @click.stop>
        <div class="modal__content">
          <div class="modal__header">
            <h3>体重变化趋势图</h3>
            <button @click="closeChartModal" class="modal__close-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <div class="modal__body">
            <div v-if="filteredRecordsForChart.length > 0">
              <WeightChart :records="filteredRecordsForChart" />
            </div>
            <div v-else class="record__no-records">
              <div class="record__no-records-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 2v20M2 12h20M4.93 4.93l14.14 14.14M19.07 4.93L4.93 19.07"></path>
                  <circle cx="12" cy="12" r="3"></circle>
                </svg>
              </div>
              <p>暂无体重数据</p>
              <p class="record__no-records-hint">点击"添加记录"按钮，开始记录您的体重变化趋势</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Layout from '../components/common/Layout.vue'
import WeightForm from '../components/modules/weight-record/WeightForm.vue'
import WeightRecordList from '../components/modules/weight-record/WeightRecordList.vue'
import WeightChart from '../components/common/WeightChart.vue'
import { createWeightRecord, getWeightRecordsByUserId, updateWeightRecord, toggleFavoriteStatus, batchDeleteWeightRecords } from '../utils/weightRecordApi'
import { formatDate } from '../utils/commonUtils'

// 状态管理
const records = ref([])
const showMessage = ref(false)
const message = ref('')
const messageType = ref('success')

// 表单引用
const weightFormRef = ref(null)

// 图表相关
const showChartModal = ref(false)
const filteredRecordsForChart = ref([])

// 模态框状态
const showViewModal = ref(false)
const currentViewRecord = ref(null)
const showEditModal = ref(false)
const currentEditRecord = ref(null)
const showDeleteModal = ref(false)
const deleteRecordIds = ref([])
const skipDeleteConfirm = ref(false)

// 生命周期钩子
onMounted(() => {
  loadWeightRecords()
})

// 加载体重记录
const loadWeightRecords = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      showToast('请先登录', 'error')
      return
    }
    
    const data = await getWeightRecordsByUserId(username)
    records.value = data
  } catch (error) {
    console.error('加载体重记录失败:', error)
    showToast('加载失败，请稍后重试', 'error')
  }
}

// 处理添加记录
const handleAddRecord = async (formData) => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      showToast('请先登录', 'error')
      return
    }

    await createWeightRecord({ ...formData, username })
    showToast('添加成功')
    // 重新加载数据
    await loadWeightRecords()
    // 重置表单
    weightFormRef.value?.resetForm()
  } catch (error) {
    console.error('添加记录失败:', error)
    showToast('添加失败，请稍后重试', 'error')
  }
}

// 处理编辑提交
const handleEditSubmit = async (formData) => {
  try {
    if (!currentEditRecord.value) return

    await updateWeightRecord(currentEditRecord.value.id, formData)

    showEditModal.value = false
    showToast('更新成功')
    // 重新加载数据
    await loadWeightRecords()
  } catch (error) {
    console.error('更新记录失败:', error)
    showToast('更新失败，请稍后重试', 'error')
  }
}

// 处理删除记录
const handleDeleteRecords = (ids) => {
  deleteRecordIds.value = ids
  
  // 检查是否需要显示确认模态框
  const skipConfirm = localStorage.getItem('skipDeleteConfirm') === 'true'
  const savedUsername = localStorage.getItem('skipDeleteConfirmUsername')
  const currentUsername = localStorage.getItem('username')
  
  // 只有当skipConfirm为true且用户名相同（同一登录会话）时才跳过确认
  if (skipConfirm && savedUsername === currentUsername) {
    // 直接删除
    confirmDelete()
  } else {
    // 显示删除确认模态框
    showDeleteModal.value = true
  }
}

// 确认删除
const confirmDelete = async () => {
  try {
    // 记录删除前是否正在查看被删除的记录
    const wasViewingDeleted = currentViewRecord.value && deleteRecordIds.value.includes(currentViewRecord.value.id)
    
    await batchDeleteWeightRecords(deleteRecordIds.value)
    
    // 从本地记录中移除
    records.value = records.value.filter(record => !deleteRecordIds.value.includes(record.id))
    
    // 保存跳过确认的设置
    if (skipDeleteConfirm.value) {
      localStorage.setItem('skipDeleteConfirm', 'true')
      localStorage.setItem('skipDeleteConfirmUsername', localStorage.getItem('username'))
    }
    
    showDeleteModal.value = false
    // 如果删除的是正在查看的记录，关闭查看弹窗
    if (wasViewingDeleted) {
      closeViewModal()
    }
    showToast('删除成功')
  } catch (error) {
    console.error('删除记录失败:', error)
    showToast(error.message || '删除失败，请稍后重试', 'error')
  }
}

// 切换收藏状态
const toggleFavorite = async (record) => {
  try {
    const newFavoriteState = !record.favorited
    
    // 先更新本地状态，提供即时反馈
    record.favorited = newFavoriteState
    
    await toggleFavoriteStatus(record.id, newFavoriteState)
    
    // 如果查看弹窗打开且显示的是同一条记录，同步更新收藏状态
    if (showViewModal.value && currentViewRecord.value && currentViewRecord.value.id === record.id) {
      currentViewRecord.value = { ...currentViewRecord.value, favorited: newFavoriteState }
    }
  } catch (error) {
    // 如果失败，恢复原来的状态
    record.favorited = !record.favorited
    console.error('更新收藏状态失败:', error)
    showToast(error.message || '操作失败，请稍后重试', 'error')
  }
}

// 切换所有记录的收藏状态
const toggleAllFavorites = async () => {
  try {
    // 检查是否所有记录都已收藏
    const allFavorited = records.value.every(record => record.favorited)
    const newFavoriteState = !allFavorited
    
    // 先更新本地状态，提供即时反馈
    records.value.forEach(record => {
      record.favorited = newFavoriteState
    })
    
    // 为每条记录调用API更新收藏状态
    const updatePromises = records.value.map(record => {
      return toggleFavoriteStatus(record.id, newFavoriteState)
    })
    
    await Promise.all(updatePromises)
  } catch (error) {
    console.error('更新所有收藏状态失败:', error)
    showToast(error.message || '操作失败，请稍后重试', 'error')
  }
}

// 显示记录详情
const showRecordDetails = (record) => {
  currentViewRecord.value = record
  showViewModal.value = true
}

// 编辑记录
const editRecord = (record) => {
  // 先关闭查看模态框
  closeViewModal()
  // 然后打开编辑模态框
  currentEditRecord.value = record
  showEditModal.value = true
}

// 关闭查看模态框
const closeViewModal = () => {
  showViewModal.value = false
  currentViewRecord.value = null
}

// 关闭编辑模态框
const closeEditModal = () => {
  showEditModal.value = false
  currentEditRecord.value = null
}

// 关闭删除模态框
const closeDeleteModal = () => {
  showDeleteModal.value = false
  deleteRecordIds.value = []
}

// 处理表单错误
const handleFormError = (errorMessage) => {
  showToast(errorMessage, 'error')
}

// 显示消息提示
const showToast = (msg, type = 'success') => {
  message.value = msg
  messageType.value = type
  showMessage.value = true
  setTimeout(() => {
    showMessage.value = false
  }, 3000)
}

// 显示折线图模态框
const showChart = (filteredRecords) => {
  filteredRecordsForChart.value = filteredRecords || records.value
  showChartModal.value = true
}

// 关闭折线图模态框
const closeChartModal = () => {
  showChartModal.value = false
}
</script>