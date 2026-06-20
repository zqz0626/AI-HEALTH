<template>
  <Layout title="饮食记录">
    <div class="record__content">
      <div class="record__container">
        <!-- 消息提示 -->
        <div v-if="showMessage" class="record__message-toast" :class="messageType">
          {{ message }}
        </div>
        
        <!-- 饮食记录表单 -->
        <div class="record__section">
          <div class="record__section-header">
            <div class="record__section-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17 8h1a4 4 0 1 1 0 8h-1"></path>
                <path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V8z"></path>
                <line x1="6" y1="2" x2="6" y2="4"></line>
                <line x1="10" y1="2" x2="10" y2="4"></line>
                <line x1="14" y1="2" x2="14" y2="4"></line>
              </svg>
            </div>
            <div class="record__section-header-content">
              <h3 class="record__section-title">添加饮食记录</h3>
              <p class="record__section-hint">如实记录以保证使用效果</p>
            </div>
          </div>
          <div class="record__section-content">
            <FoodForm
              ref="foodFormRef"
              @submit="handleAddRecord"
              @error="handleFormError"
              @openImageViewer="openImageViewer"
            />
          </div>
        </div>
        
        <!-- 饮食记录列表 -->
        <div class="record__section">
          <FoodRecordList 
            :records="records"
            @showDetails="showRecordDetails"
            @edit="editRecord"
            @delete="handleDeleteRecords"
            @toggleFavorite="toggleFavorite"
            @openImageViewer="openImageViewer"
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
            <h3>查看饮食记录</h3>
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
                  <label>餐别</label>
                  <span class="record__detail-value">{{ currentViewRecord.mealType }}</span>
                </div>
                <div class="record__detail-item">
                  <label>卡路里</label>
                  <span class="record__detail-value">{{ currentViewRecord.calories || '未填写' }}</span>
                </div>
              </div>
              <div class="record__detail-row">
                <div class="record__detail-item">
                  <label>碳水化合物</label>
                  <span class="record__detail-value">{{ currentViewRecord.totalCarbs != null ? currentViewRecord.totalCarbs + 'g' : '未填写' }}</span>
                </div>
                <div class="record__detail-item">
                  <label>蛋白质</label>
                  <span class="record__detail-value">{{ currentViewRecord.totalProtein != null ? currentViewRecord.totalProtein + 'g' : '未填写' }}</span>
                </div>
                <div class="record__detail-item">
                  <label>脂肪</label>
                  <span class="record__detail-value">{{ currentViewRecord.totalFat != null ? currentViewRecord.totalFat + 'g' : '未填写' }}</span>
                </div>
              </div>
              <div class="record__detail-row">
                <div class="record__detail-item" style="grid-column: 1 / -1;">
                  <label>记录时间</label>
                  <span class="record__detail-value">{{ formatDate(currentViewRecord.recordTime) }}</span>
                </div>
              </div>
              
              <div class="record__detail-section">
                <h4>食物和计量</h4>
                <div class="record__items-table">
                  <table>
                    <thead>
                      <tr>
                        <th>食物名称</th>
                        <th>计量</th>
                        <th v-if="currentViewRecord.foodItems && currentViewRecord.foodItems.some(item => item.calories)">卡路里</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="(item, index) in (currentViewRecord.foodItems || [])" :key="index">
                        <td>{{ item.name }}</td>
                        <td>{{ item.amount || '未填写' }}</td>
                        <td v-if="currentViewRecord.foodItems && currentViewRecord.foodItems.some(item => item.calories)">{{ item.calories || '未填写' }}</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>
              
              <div v-if="currentViewRecord.photos && parsePhotos(currentViewRecord.photos).length > 0" class="record__detail-section">
                <h4>照片</h4>
                <div class="record__photo">
                  <div class="record__photos-grid">
                    <img v-for="(photo, index) in parsePhotos(currentViewRecord.photos)" :key="index" :src="photo.startsWith('data:image/') ? photo : 'data:image/jpeg;base64,' + photo" alt="食物照片" class="record__item-photo" @click.stop="openImageViewer(photo.startsWith('data:image/') ? photo : 'data:image/jpeg;base64,' + photo)">
                  </div>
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
            <h3>编辑饮食记录</h3>
            <button @click="closeEditModal" class="modal__close-btn">
              <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <div class="modal__body">
            <FoodForm 
              :record="currentEditRecord"
              :isEdit="true"
              @submit="handleEditSubmit"
              @error="handleFormError"
              @openImageViewer="openImageViewer"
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
          <p>确定要删除这条饮食记录吗？此操作不可撤销。</p>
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
    
    <!-- 图片查看器 -->
    <ImageViewer 
      :isOpen="showImageViewer" 
      :imageUrl="currentImageUrl"
      @close="closeImageViewer"
    />
  </Layout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import Layout from '../components/common/Layout.vue'
import ImageViewer from '../components/common/ImageViewer.vue'
import FoodForm from '../components/modules/food-record/FoodForm.vue'
import FoodRecordList from '../components/modules/food-record/FoodRecordList.vue'
import { 
  fetchFoodRecords, 
  addFoodRecord, 
  updateFoodRecord, 
  batchDeleteFoodRecords, 
  toggleFavoriteStatus,
  formatDate,
  parsePhotos
} from '../utils/foodRecordApi.js'

// 状态管理
const records = ref([])
const showMessage = ref(false)
const message = ref('')
const messageType = ref('success')

// 表单引用
const foodFormRef = ref(null)

// 模态框状态
const showViewModal = ref(false)
const currentViewRecord = ref(null)
const showEditModal = ref(false)
const currentEditRecord = ref(null)
const showDeleteModal = ref(false)
const deleteRecordIds = ref([])
const skipDeleteConfirm = ref(false)

// 图片查看器状态
const showImageViewer = ref(false)
const currentImageUrl = ref('')

// 生命周期钩子
onMounted(() => {
  loadFoodRecords()
})

// 加载饮食记录
const loadFoodRecords = async () => {
  try {
    const username = localStorage.getItem('username')
    if (!username) {
      showToast('请先登录', 'error')
      return
    }
    
    const data = await fetchFoodRecords(username)
    records.value = data
  } catch (error) {
    console.error('加载饮食记录失败:', error)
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

    await addFoodRecord({ ...formData, username })
    showToast('添加成功')
    // 重新加载数据
    await loadFoodRecords()
    // 重置表单
    foodFormRef.value?.resetForm()
  } catch (error) {
    console.error('添加记录失败:', error)
    showToast('添加失败，请稍后重试', 'error')
  }
}

// 处理编辑提交
const handleEditSubmit = async (formData) => {
  try {
    if (!currentEditRecord.value) return

    const username = localStorage.getItem('username')
    if (!username) {
      showToast('请先登录', 'error')
      return
    }

    await updateFoodRecord(currentEditRecord.value.id, { ...formData, username })

    showEditModal.value = false
    showToast('更新成功')
    // 重新加载数据
    await loadFoodRecords()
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
    
    await batchDeleteFoodRecords(deleteRecordIds.value)
    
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
    showToast('删除失败，请稍后重试', 'error')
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
    showToast('操作失败，请稍后重试', 'error')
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
    showToast('操作失败，请稍后重试', 'error')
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

// 打开图片查看器
const openImageViewer = (imageUrl) => {
  currentImageUrl.value = imageUrl
  showImageViewer.value = true
}

// 关闭图片查看器
const closeImageViewer = () => {
  showImageViewer.value = false
  currentImageUrl.value = ''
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
</script>