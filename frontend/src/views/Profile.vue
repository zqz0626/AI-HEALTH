<template>
  <Layout title="个人资料">
    <div class="profile__content flex gap-6">
      <!-- 左侧导航栏 -->
      <div class="profile__sidebar">
        <div class="profile__sidebar-card">
          <div class="profile__sidebar-content">
            <!-- 头像部分 -->
            <div class="profile__avatar-section">
              <div class="profile__avatar-container">
                <!-- 查看模式 -->
                <div v-if="!editModes['basic']" style="position: relative; z-index: 10; cursor: pointer;" @click="openImageViewer(avatarPreview || user.avatar)">
                  <img v-if="avatarPreview" :src="avatarPreview" alt="头像预览" style="width: 100%; height: 100%; object-fit: contain;">
                  <img v-else-if="user.avatar" :src="user.avatar" alt="用户头像" style="width: 100%; height: 100%; object-fit: contain;">
                  <div v-else class="w-full h-full flex items-center justify-center text-white" style="font-weight: 600; font-size: 32px;">
                    {{ user.username ? user.username.charAt(0).toUpperCase() : 'U' }}
                  </div>
                </div>
                
                <!-- 编辑模式 -->
                <div v-else style="position: relative; z-index: 10; cursor: pointer;" @click="triggerAvatarUpload">
                  <img v-if="avatarPreview" :src="avatarPreview" alt="头像预览" style="width: 100%; height: 100%; object-fit: contain;">
                  <img v-else-if="user.avatar" :src="user.avatar" alt="用户头像" style="width: 100%; height: 100%; object-fit: contain;">
                  <div v-else class="w-full h-full flex items-center justify-center text-white" style="font-weight: 600; font-size: 32px;">
                    {{ user.username ? user.username.charAt(0).toUpperCase() : 'U' }}
                  </div>
                  <div class="absolute top-0 left-0 w-full h-full" style="z-index: 20;">
                    <input ref="avatarInput" type="file" @change="handleAvatarChange" accept="image/*" class="absolute top-0 left-0 w-full h-full opacity-0 cursor-pointer">
                    <div class="profile__avatar-overlay">
                      <span>更换头像</span>
                    </div>
                  </div>
                </div>
              </div>
              <h3 class="mt-8 text-3xl font-bold text-white text-center">
                {{ user.username || '未设置用户名' }}
              </h3>
              <span v-if="user.title" class="profile__title-tag">
                {{ user.title }}
            </span>
            </div>
            
            <!-- 个人信息概览 -->
            <div class="profile__overview">
              <h4 class="text-lg font-semibold mb-4 text-white text-opacity-90">个人信息</h4>
              <div class="profile__overview-item">
                <div>
                  <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                    <circle cx="12" cy="7" r="4"></circle>
                  </svg>
                  <span>性别</span>
                </div>
                <span class="profile__overview-value">{{ user.gender || '未设置' }}</span>
              </div>
              <div class="profile__overview-item">
                <div>
                  <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8"></path>
                    <path d="M3 10a2 2 0 0 1 .709-1.528l7-5a2 2 0 0 1 2.582 0l7 5A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"></path>
                  </svg>
                  <span>年龄</span>
                </div>
                <span class="profile__overview-value">{{ getAge() === '未设置' ? '未设置' : getAge() + '岁' }}</span>
              </div>
              <div class="profile__overview-item">
                <div>
                  <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                    <line x1="16" y1="2" x2="16" y2="6"></line>
                    <line x1="8" y1="2" x2="8" y2="6"></line>
                    <line x1="3" y1="10" x2="21" y2="10"></line>
                  </svg>
                  <span>注册天数</span>
                </div>
                <span class="profile__overview-value">{{ getRegistrationDays() }}天</span>
              </div>
            </div>
            
            <!-- 导航菜单 -->
            <div class="profile__nav-menu">
              <h4 class="text-lg font-semibold mb-4 text-white text-opacity-90">功能导航</h4>
              <div>
                <button 
                  v-for="tab in tabs" 
                  :key="tab.id" 
                  @click="activeTab = tab.id" 
                  class="profile__btn-secondary w-full"
                  :class="activeTab === tab.id ? 'profile__nav-menu-btn-active' : ''"
                >
                  <svg :xmlns="'http://www.w3.org/2000/svg'" :width="'22'" :height="'22'" :viewBox="'0 0 24 24'" :fill="'none'" :stroke="'currentColor'" :stroke-width="'2'" :stroke-linecap="'round'" :stroke-linejoin="'round'">
                    <path :d="tab.icon"></path>
                  </svg>
                  <span class="font-medium">{{ tab.name }}</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧内容区域 -->
      <div class="profile__main-content">

        <!-- 内容标签页 -->

        <!-- 基本信息标签页 -->
        <div v-if="activeTab === 'basic'" class="profile__tab-content">
          <div class="profile__tab-header">
            <div class="profile__tab-header-content">
              <div class="profile__tab-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 4v16m8-8H4M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0z"></path>
                </svg>
              </div>
              <div>
                <h3 class="profile__tab-title">基本信息</h3>
                <p class="profile__tab-hint">管理您的个人资料信息</p>
              </div>
            </div>
            <div v-if="!editModes[activeTab]">
              <button @click="toggleEditMode(activeTab)" class="profile__btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                </svg>
                <span class="font-medium">编辑</span>
              </button>
            </div>
            <div v-else class="flex gap-3">
              <button @click="toggleEditMode(activeTab)" class="profile__btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                  <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
                <span class="font-medium">取消</span>
              </button>
              <button @click="updateProfile" class="profile__btn-secondary bg-primary text-white border-primary" :disabled="isLoading">
                <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                  <polyline points="22 4 12 14.01 9 11.01"></polyline>
                </svg>
                <span class="font-medium">{{ isLoading ? '更新中...' : '更新' }}</span>
              </button>
            </div>
          </div>
          <div class="profile__tab-content-inner">
            <!-- 查看模式 -->
            <div v-if="!editModes[activeTab]" class="profile__view-mode">
              <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-8">
                <!-- 第一行：用户名、头衔、性别 -->
                <div class="profile__info-item">
                  <span class="profile__info-label">用户名</span>
                  <span class="profile__info-value">{{ user.username || '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">头衔</span>
                  <span class="profile__info-value">{{ user.title || '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">性别</span>
                  <span class="profile__info-value">{{ user.gender || '未设置' }}</span>
                </div>
                
                <!-- 第二行：身高、体重、体脂率 -->
                <div class="profile__info-item">
                  <span class="profile__info-label">身高 (cm)</span>
                  <span class="profile__info-value">{{ user.height || '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">体重 (kg)</span>
                  <span class="profile__info-value">{{ user.weight || '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">体脂率 (%)</span>
                  <span class="profile__info-value">{{ user.bodyFatPercentage || '未设置' }}</span>
                </div>
                
                <!-- 第三行：出生日期、生活习惯、年龄 -->
                <div class="profile__info-item">
                  <span class="profile__info-label">出生日期</span>
                  <span class="profile__info-value">{{ user.birthDate ? formatDate(user.birthDate) : '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">生活习惯</span>
                  <span class="profile__info-value">{{ user.lifestyle || '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">城市</span>
                  <span class="profile__info-value">{{ user.city || '未设置' }}</span>
                </div>
                
                <!-- 第四行：电话、邮箱、QQ -->
                <div class="profile__info-item">
                  <span class="profile__info-label">电话号码</span>
                  <span class="profile__info-value">{{ user.phoneNumber || '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">邮箱</span>
                  <span class="profile__info-value">{{ user.email || '未设置' }}</span>
                </div>
                <div class="profile__info-item">
                  <span class="profile__info-label">QQ</span>
                  <span class="profile__info-value">{{ user.qq || '未设置' }}</span>
                </div>
                
                <!-- 第五行：个人目标 -->
                <div class="profile__info-item profile__info-item--full-width">
                  <span class="profile__info-label">个人目标</span>
                  <span class="profile__info-value">{{ user.goal || '未设置' }}</span>
                </div>
                
                <!-- 第六行：个性留言 -->
                <div class="profile__info-item profile__info-item--full-width">
                  <span class="profile__info-label">个性留言</span>
                  <span class="profile__info-value">{{ user.bio || '未设置' }}</span>
                </div>
                
                <!-- 第七行：分析备注 -->
                <div class="profile__info-item profile__info-item--full-width">
                  <span class="profile__info-label">分析备注</span>
                  <span class="profile__info-value">{{ user.analysisNotes || '未设置' }}</span>
                </div>
              </div>
            </div>
            
            <!-- 编辑模式 -->
            <div v-else class="profile__edit-mode">
              <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-8">
                <!-- 第一行：用户名、头衔、性别 -->
                <div class="profile__edit-item">
                  <label for="username" class="form__label">用户名</label>
                  <input type="text" id="username" v-model="user.username" class="form__input">
                </div>
                <div class="profile__edit-item">
                  <label for="title" class="form__label">头衔</label>
                  <input type="text" id="title" v-model="user.title" placeholder="头衔" class="form__input">
                </div>
                <div class="profile__edit-item">
                  <label for="gender" class="form__label">性别</label>
                  <select id="gender" v-model="user.gender" class="form__input">
                    <option value="">请选择</option>
                    <option value="男">男</option>
                    <option value="女">女</option>
                    <option value="其他">其他</option>
                  </select>
                </div>
                
                <!-- 第二行：身高、体重、体脂率 -->
                <div class="profile__edit-item">
                  <label for="height" class="form__label">身高 (cm)</label>
                  <input type="number" id="height" v-model="user.height" step="0.1" placeholder="身高" class="form__input">
                </div>
                <div class="profile__edit-item">
                  <label for="weight" class="form__label">体重 (kg)</label>
                  <input type="number" id="weight" v-model="user.weight" step="0.1" placeholder="体重" class="form__input">
                </div>
                <div class="profile__edit-item">
                  <label for="bodyFatPercentage" class="form__label">体脂率 (%)</label>
                  <input type="number" id="bodyFatPercentage" v-model="user.bodyFatPercentage" step="0.1" placeholder="体脂率" class="form__input">
                </div>
                
                <!-- 第三行：出生日期、生活习惯、城市 -->
                <div class="profile__edit-item">
                  <label for="birthDate" class="form__label">出生日期</label>
                  <CustomDatePicker 
                    input-id="birthDate" 
                    v-model="user.birthDate" 
                    :date-only="true"
                  />
                </div>
                <div class="profile__edit-item">
                  <label for="lifestyle" class="form__label">生活习惯</label>
                  <select id="lifestyle" v-model="user.lifestyle" class="form__input">
                    <option value="">请选择</option>
                    <option value="久坐不动">久坐不动</option>
                    <option value="偶尔运动">偶尔运动</option>
                    <option value="经常运动">经常运动</option>
                    <option value="运动狂魔">运动狂魔</option>
                  </select>
                </div>
                <div class="profile__edit-item">
                  <label for="city" class="form__label">城市</label>
                  <input type="text" id="city" v-model="user.city" placeholder="城市" class="form__input">
                </div>
                
                <!-- 第四行：电话、邮箱、QQ -->
                <div class="profile__edit-item">
                  <label for="phoneNumber" class="form__label">电话号码</label>
                  <input type="tel" id="phoneNumber" v-model="user.phoneNumber" placeholder="电话号码" class="form__input">
                </div>
                <div class="profile__edit-item">
                  <label for="email" class="form__label">邮箱</label>
                  <input type="email" id="email" v-model="user.email" class="form__input">
                </div>
                <div class="profile__edit-item">
                  <label for="qq" class="form__label">QQ</label>
                  <input type="text" id="qq" v-model="user.qq" placeholder="QQ号码" class="form__input">
                </div>
                
                <!-- 第五行：个人目标 -->
                <div class="profile__edit-item profile__edit-item--full-width">
                  <label for="goal" class="form__label">个人目标</label>
                  <textarea id="goal" v-model="user.goal" rows="3" placeholder="个人目标" class="form__textarea"></textarea>
                </div>
                
                <!-- 第六行：个性留言 -->
                <div class="profile__edit-item profile__edit-item--full-width">
                  <label for="bio" class="form__label">个性留言</label>
                  <textarea id="bio" v-model="user.bio" rows="3" placeholder="个性留言" class="form__textarea"></textarea>
                </div>
                
                <!-- 第七行：分析备注 -->
                <div class="profile__edit-item profile__edit-item--full-width">
                  <label for="analysisNotes" class="form__label">分析备注（健康分析时会结合备注进行分析，可以输入病史或者目标等）</label>
                  <textarea id="analysisNotes" v-model="user.analysisNotes" rows="3" placeholder="分析备注" class="form__textarea"></textarea>
                </div>
              </div>
              

            </div>
          </div>
        </div>

        <!-- 运动日历标签页 -->
        <div v-if="activeTab === 'workout'" class="profile__tab-content">
          <div class="profile__tab-header">
            <div class="profile__tab-header-content">
              <div class="profile__tab-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M13.5 5.5 19 11l-5.5 5.5L10 13.5 4.5 19 6 20.5l5.5-5.5L17 10l1.5 1.5L23 5.5 21.5 4l-5.5 5.5L12 6z"></path>
                </svg>
              </div>
              <div>
                <h3 class="profile__tab-title">运动日历</h3>
                <p class="profile__tab-hint">查看您的运动历史记录</p>
              </div>
            </div>
            <div class="profile__calendar-header-stats">
              <div class="profile__calendar-header-stat">
                <span class="profile__calendar-header-stat-label">本月</span>
                <span class="profile__calendar-header-stat-value">{{ currentMonthWorkoutDays }}天</span>
              </div>
              <div class="profile__calendar-header-stat-divider"></div>
              <div class="profile__calendar-header-stat">
                <span class="profile__calendar-header-stat-label">总计</span>
                <span class="profile__calendar-header-stat-value">{{ totalWorkoutDays }}天</span>
              </div>
            </div>
          </div>
          <div class="profile__tab-content-inner">
            <div class="flex items-center justify-between mb-6">
              <button @click="changeMonth(-1)" class="btn profile__btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="15 18 9 12 15 6"></polyline>
                </svg>
              </button>
              <div class="profile__calendar-nav">
                <input 
                  type="number" 
                  v-model.number="currentYear" 
                  @blur="validateAndUpdateYear"
                  @keyup.enter="validateAndUpdateYear"
                  class="profile__calendar-input"
                  min="2000"
                  max="2100"
                >
                <span class="profile__calendar-input-label">年</span>
                <input 
                  type="number" 
                  v-model.number="currentMonthInput" 
                  @blur="validateAndUpdateMonth"
                  @keyup.enter="validateAndUpdateMonth"
                  class="profile__calendar-input"
                  min="1"
                  max="12"
                >
                <span class="profile__calendar-input-label">月</span>
              </div>
              <button @click="changeMonth(1)" class="btn profile__btn-secondary">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="9 18 15 12 9 6"></polyline>
                </svg>
              </button>
            </div>
            <div class="profile__calendar-grid">
              <div class="profile__calendar-header">
                <div v-for="day in ['日', '一', '二', '三', '四', '五', '六']" :key="day">
                  {{ day }}
                </div>
              </div>
              <div v-for="(day, index) in calendarDays" :key="index" class="profile__calendar-day" :class="{ 'profile__calendar-day--other-month': day.otherMonth, 'profile__calendar-day--has-workout': day.hasWorkout && !day.otherMonth }">
                <span class="font-medium">{{ day.day }}</span>
                <div v-if="day.hasWorkout" class="w-2 h-2 rounded-full bg-primary mt-1"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- 个性图片标签页 -->
        <div v-if="activeTab === 'personalImages'" class="profile__tab-content">
          <div class="profile__tab-header">
            <div class="profile__tab-header-content">
              <div class="profile__tab-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z M14 14a2 2 0 1 0-4 0 2 2 0 0 0 4 0z M18 11h-3.586l1.293-1.293a1 1 0 0 0-1.414-1.414l-3 3a1 1 0 0 0 0 1.414l3 3a1 1 0 0 0 1.414-1.414L14.414 13H18z"></path>
                </svg>
              </div>
              <div>
                <h3 class="profile__tab-title">个性图片</h3>
                <p class="profile__tab-hint">上传和管理您的个性图片</p>
              </div>
            </div>
            <div class="flex items-center gap-4">
              <!-- 分页标签 -->
              <div v-if="totalPages > 1 && !editModes[activeTab]" class="profile__pagination">
                <!-- 上一页按钮 - 总页数大于3时显示 -->
                <button 
                  v-if="currentPage > 1 && totalPages > 3"
                  @click="currentPage = currentPage - 1"
                  class="profile__pagination-btn"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="15 18 9 12 15 6"></polyline>
                  </svg>
                </button>
                
                <!-- 页码按钮 -->
                <button 
                  v-for="page in visiblePages" 
                  :key="page"
                  @click="currentPage = page"
                  :class="['profile__pagination-btn', 
                    currentPage === page ? 'profile__pagination-btn--active' : '']"
                >
                  {{ page }}
                </button>
                
                <!-- 下一页按钮 - 总页数大于3时显示 -->
                <button 
                  v-if="currentPage < totalPages && totalPages > 3"
                  @click="currentPage = currentPage + 1"
                  class="profile__pagination-btn"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="9 18 15 12 9 6"></polyline>
                  </svg>
                </button>
              </div>
              <div v-if="!editModes[activeTab]">
                <button @click="toggleEditMode(activeTab)" class="profile__btn-secondary">
                  <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                  </svg>
                  <span class="font-medium">编辑</span>
                </button>
              </div>
              <div v-else class="flex gap-3">
                <button @click="toggleEditMode(activeTab)" class="profile__btn-secondary">
                  <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                    <line x1="6" y1="6" x2="18" y2="18"></line>
                  </svg>
                  <span class="font-medium">取消</span>
                </button>
                <button @click="updateProfile" class="profile__btn-secondary bg-primary text-white border-primary" :disabled="isLoading">
                  <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                    <polyline points="22 4 12 14.01 9 11.01"></polyline>
                  </svg>
                  <span class="font-medium">{{ isLoading ? '更新中...' : '更新' }}</span>
                </button>
              </div>
            </div>
          </div>
          <div class="profile__tab-content-inner flex flex-col min-h-[400px] relative">
            <!-- 编辑模式 -->
            <div v-if="editModes[activeTab]" class="flex flex-col gap-6">
              <!-- 照片上传 -->
              <div class="form__group form__group--full-width">
                <label for="personalImages" class="form__label">照片（选填，可上传多张）</label>
                <div class="photo-upload">
                  <div class="photo__preview-container photo__preview-container--multiple">
                    <div v-for="(photo, index) in personalImages" :key="photo.id" class="photo__preview-item">
                      <div v-if="photo.loading" class="photo__loading">
                        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <circle cx="12" cy="12" r="10"></circle>
                          <path d="M12 6v6l4 2"></path>
                        </svg>
                        <span>加载中...</span>
                      </div>
                      <div v-else class="photo__container">
                        <div class="photo__index">{{ index + 1 }}</div>
                        <img :src="photo.preview" alt="照片预览" class="photo__preview" @click.stop="openImageViewer(photo.preview)">
                        <div class="photo__actions">
                          <button type="button" @click="movePhotoUp(index)" class="photo__order-btn photo__order-btn--up" :disabled="personalImages.length <= 1">
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                              <polyline points="18 15 12 9 6 15"></polyline>
                            </svg>
                          </button>
                          <button type="button" @click="movePhotoDown(index)" class="photo__order-btn photo__order-btn--down" :disabled="personalImages.length <= 1">
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                              <polyline points="6 9 12 15 18 9"></polyline>
                            </svg>
                          </button>
                        </div>
                      </div>
                      <button type="button" @click="deleteImage(index)" class="photo__remove-btn">
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <line x1="18" y1="6" x2="6" y2="18"></line>
                          <line x1="6" y1="6" x2="18" y2="18"></line>
                        </svg>
                      </button>
                    </div>
                    <!-- 总是显示添加图片的占位符 -->
                    <div class="photo__preview-item photo__preview-item--add">
                      <div class="photo__placeholder">
                        <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                          <circle cx="8.5" cy="8.5" r="1.5"></circle>
                          <polyline points="21,15 16,10 5,21"></polyline>
                        </svg>
                        <span>添加图片</span>
                      </div>
                      <input type="file" id="personalImages" ref="imageInput" @change="handleImageUpload" accept="image/*" multiple class="photo__input">
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 查看模式 -->
            <div v-else class="flex flex-col gap-6 min-h-[400px]">
              <!-- 图片网格缩略图 - 一行3个 -->
              <div v-if="currentPageImages.length > 0" class="record-list__records-grid" style="grid-template-columns: repeat(3, 1fr); gap: 20px;">
                <div v-for="(image, index) in currentPageImages" :key="image.id" class="profile__personal-image-card">
                  <img v-lazy="image.preview" alt="个性图片" class="profile__personal-image" @click="openImageViewer(image.preview)">
                </div>
              </div>
              
              <!-- 空状态提示 -->
              <div v-else class="profile__no-records">
                <div class="profile__no-records-icon">
                  <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                    <circle cx="8.5" cy="8.5" r="1.5"></circle>
                    <polyline points="21 15 16 10 5 21"></polyline>
                  </svg>
                </div>
                <p>暂无个性图片</p>
                <p class="profile__no-records-hint">点击"编辑"按钮添加您的个性图片</p>
              </div>

            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 图片查看器 -->
    <ImageViewer 
      :is-open="isImageViewerOpen" 
      :image-url="currentImageUrl" 
      @close="closeImageViewer" 
    />
    
    <!-- 头像裁剪器 -->
    <ImageCropper 
      :is-open="isCropperOpen" 
      :image-url="cropperImageUrl" 
      @close="closeCropper" 
      @crop="handleCrop" 
    />
  </Layout>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import Layout from '../components/common/Layout.vue'
import CustomDatePicker from '../components/common/CustomDatePicker.vue'
import ImageCropper from '../components/common/ImageCropper.vue'
import ImageViewer from '../components/common/ImageViewer.vue'
import { getUserInfo, updateUserInfo, updateAvatar, updatePhotos } from '../utils/userApi'
import api from '../services/api'
import apiPaths from '../utils/apiPaths'
import { ElMessage } from 'element-plus'
// 样式已在main.css中统一导入

const user = ref({
  id: null,
  username: '',
  email: '',
  title: '',
  gender: '',
  height: '',
  weight: '',
  bodyFatPercentage: '',
  lifestyle: '',
  city: '',
  birthDate: '',
  bio: '',
  phoneNumber: '',
  qq: '',
  goal: '',
  analysisNotes: ''
})

// 模式切换状态
const editModes = ref({
  basic: false,
  personalImages: false
})

// 保存用户数据的备份
const userBackup = ref({})

// 切换编辑/查看模式
const toggleEditMode = (tab) => {
  if (editModes.value[tab]) {
    // 从编辑模式切换到查看模式
    editModes.value[tab] = false
    // 切换到查看模式时，恢复用户数据并清空头像预览和文件
    if (tab === 'basic') {
      // 恢复用户数据
      Object.assign(user.value, userBackup.value)
      // 清空头像预览和文件
      avatarPreview.value = ''
      avatarFile.value = null
    }
  } else {
    // 从查看模式切换到编辑模式
    editModes.value[tab] = true
    // 切换到编辑模式时，保存用户数据的备份
    if (tab === 'basic') {
      // 保存用户数据的备份
      userBackup.value = JSON.parse(JSON.stringify(user.value))
      // 重置文件输入框的值，允许选择同一个文件
      setTimeout(() => {
        const fileInput = document.querySelector('.profile__avatar-container input[type="file"]')
        if (fileInput) {
          fileInput.value = ''
        }
      }, 100)
    }
  }
}

// 标签页状态
const activeTab = ref('basic')
const tabs = [
  { id: 'basic', name: '基本信息', icon: 'M12 4v16m8-8H4M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0z' },
  { id: 'workout', name: '运动日历', icon: 'M13.5 5.5 19 11l-5.5 5.5L10 13.5 4.5 19 6 20.5l5.5-5.5L17 10l1.5 1.5L23 5.5 21.5 4l-5.5 5.5L12 6z' },
  { id: 'personalImages', name: '个性图片', icon: 'M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z M14 14a2 2 0 1 0-4 0 2 2 0 0 0 4 0z M18 11h-3.586l1.293-1.293a1 1 0 0 0-1.414-1.414l-3 3a1 1 0 0 0 0 1.414l3 3a1 1 0 0 0 1.414-1.414L14.414 13H18z' }
]

// 监听标签页变化，当切换到个性图片标签时加载图片
watch(activeTab, (newTab) => {
  if (newTab === 'personalImages') {
    loadPersonalImages()
  }
})

// 运动记录日历数据
const workoutRecords = ref([])
const totalWorkoutRecords = ref([])
const currentMonth = ref(new Date().getMonth())
const currentYear = ref(new Date().getFullYear())

// 月份输入框显示值（1-12）
const currentMonthInput = computed({
  get: () => currentMonth.value + 1,
  set: (val) => {
    const num = parseInt(val)
    if (num >= 1 && num <= 12) {
      currentMonth.value = num - 1
    }
  }
})

// 验证并更新年份
const validateAndUpdateYear = () => {
  let year = parseInt(currentYear.value)
  if (isNaN(year) || year < 2000) {
    year = 2000
  } else if (year > 2100) {
    year = 2100
  }
  currentYear.value = year
  getWorkoutRecords()
}

// 验证并更新月份
const validateAndUpdateMonth = () => {
  let month = parseInt(currentMonthInput.value)
  if (isNaN(month) || month < 1) {
    month = 1
  } else if (month > 12) {
    month = 12
  }
  currentMonth.value = month - 1
  getWorkoutRecords()
}

// 缓存已处理的月份运动记录，避免重复计算
const workoutCache = ref(new Map())

// 计算活跃天数
const activeDays = computed(() => {
  const uniqueDays = new Set()
  totalWorkoutRecords.value.forEach(record => {
    const date = new Date(record.recordTime)
    uniqueDays.add(date.toDateString())
  })
  return uniqueDays.size
})

// 生成年份选项（前后5年）
const yearOptions = computed(() => {
  const currentYearValue = new Date().getFullYear()
  const years = []
  for (let i = currentYearValue - 5; i <= currentYearValue + 5; i++) {
    years.push(i)
  }
  return years
})

// 计算本月运动记录天数
const currentMonthWorkoutDays = computed(() => {
  const uniqueDays = new Set()
  workoutRecords.value.forEach(record => {
    const recordDate = new Date(record.recordTime)
    if (recordDate.getFullYear() === currentYear.value && 
        recordDate.getMonth() === currentMonth.value) {
      uniqueDays.add(recordDate.toDateString())
    }
  })
  return uniqueDays.size
})

// 计算总运动天数（所有记录的唯一日期数）
const totalWorkoutDays = computed(() => {
  const uniqueDays = new Set()
  if (totalWorkoutRecords.value && totalWorkoutRecords.value.length > 0) {
    totalWorkoutRecords.value.forEach(record => {
      if (record && record.recordTime) {
        const recordDate = new Date(record.recordTime)
        // 检查日期是否有效
        if (!isNaN(recordDate.getTime())) {
          const dateString = recordDate.toDateString()
          uniqueDays.add(dateString)
        }
      }
    })
  }
  return uniqueDays.size
})

// 切换月份
const changeMonth = (direction) => {
  currentMonth.value += direction
  if (currentMonth.value < 0) {
    currentMonth.value = 11
    currentYear.value--
  } else if (currentMonth.value > 11) {
    currentMonth.value = 0
    currentYear.value++
  }
  getWorkoutRecords()
}

// 生成日历天数
const calendarDays = ref([])

const generateCalendarDays = () => {
  const days = []
  const firstDay = new Date(currentYear.value, currentMonth.value, 1)
  const lastDay = new Date(currentYear.value, currentMonth.value + 1, 0)
  const startDate = new Date(firstDay)
  startDate.setDate(startDate.getDate() - firstDay.getDay())
  
  // 优化：创建一个对象来存储有运动记录的日期，提高查找效率
  const workoutDates = new Set()
  workoutRecords.value.forEach(record => {
    const recordDate = new Date(record.recordTime)
    const dateKey = `${recordDate.getFullYear()}-${recordDate.getMonth()}-${recordDate.getDate()}`
    workoutDates.add(dateKey)
  })
  
  // 生成42天（6周）的日历
  for (let i = 0; i < 42; i++) {
    const date = new Date(startDate)
    date.setDate(startDate.getDate() + i)
    const dateKey = `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}`
    const hasWorkout = workoutDates.has(dateKey)
    
    days.push({
      day: date.getDate(),
      otherMonth: date.getMonth() !== currentMonth.value,
      hasWorkout: hasWorkout
    })
  }
  
  calendarDays.value = days
}

// 获取运动记录
const getWorkoutRecords = async () => {
  try {
    const username = localStorage.getItem('username')
    const cacheKey = `${currentYear.value}-${currentMonth.value}`
    
    // 检查缓存中是否已有该月份的数据
    if (workoutCache.value.has(cacheKey)) {
      workoutRecords.value = workoutCache.value.get(cacheKey)
      generateCalendarDays()
      return
    }
    
    const data = await api.get(apiPaths.exercise.records, {
      params: {
        username,
        year: currentYear.value,
        month: currentMonth.value + 1
      }
    })
    
    // 缓存数据
    workoutCache.value.set(cacheKey, data)
    workoutRecords.value = data
    generateCalendarDays()
  } catch (error) {
    console.error('Error fetching workout records:', error)
  }
}

// 获取所有运动记录
const getTotalWorkoutRecords = async () => {
  try {
    const username = localStorage.getItem('username') || 'test'
    const data = await api.get(apiPaths.exercise.records, {
      params: { username }
    })
    
    // 确保data是数组
    if (Array.isArray(data)) {
      totalWorkoutRecords.value = data
    } else {
      console.error('API返回的数据不是数组:', data)
      totalWorkoutRecords.value = []
    }
  } catch (error) {
    console.error('Error fetching total workout records:', error)
  }
}

const isLoading = ref(false)

// 头像相关状态
const avatarPreview = ref('')
const avatarFile = ref(null)

// 图片查看器相关状态
const isImageViewerOpen = ref(false)
const currentImageUrl = ref('')

// 头像裁剪器相关状态
const isCropperOpen = ref(false)
const cropperImageUrl = ref('')

// 生成唯一ID的辅助函数
const generateId = () => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

// 个人图片相关状态
const personalImages = ref([])
const imageInput = ref(null)
const hasPhotosChanged = ref(false)

// 分页相关状态
const currentPage = ref(1)
const itemsPerPage = ref(6) // 网格布局，每页6张图片（2行，每行3个）

// 计算当前页显示的图片
const currentPageImages = computed(() => {
  const startIndex = (currentPage.value - 1) * itemsPerPage.value
  const endIndex = startIndex + itemsPerPage.value
  return personalImages.value.slice(startIndex, endIndex)
})

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(personalImages.value.length / itemsPerPage.value)
})

// 计算当前显示的页码范围（滑动窗口）
const visiblePages = computed(() => {
  const pages = []
  const total = totalPages.value
  const current = currentPage.value
  
  if (total <= 3) {
    // 页数小于等于3时，显示所有页码
    for (let i = 1; i <= total; i++) {
      pages.push(i)
    }
  } else {
    // 页数大于3时，显示当前页附近的5个页码（滑动窗口）
    let start = Math.max(1, current - 2)
    let end = start + 4
    
    if (end > total) {
      end = total
      start = Math.max(1, end - 4)
    }
    
    for (let i = start; i <= end; i++) {
      pages.push(i)
    }
  }
  
  return pages
})

// 移动图片位置
const movePhotoUp = (index) => {
  if (personalImages.value.length > 1) {
    const photos = [...personalImages.value]
    if (index === 0) {
      // 第一张图片上移到最后
      const firstPhoto = photos.shift()
      photos.push(firstPhoto)
    } else {
      // 普通上移
      const temp = photos[index]
      photos[index] = photos[index - 1]
      photos[index - 1] = temp
    }
    personalImages.value = photos
    hasPhotosChanged.value = true
  }
}

const movePhotoDown = (index) => {
  if (personalImages.value.length > 1) {
    const photos = [...personalImages.value]
    if (index === photos.length - 1) {
      // 最后一张图片下移到最前
      const lastPhoto = photos.pop()
      photos.unshift(lastPhoto)
    } else {
      // 普通下移
      const temp = photos[index]
      photos[index] = photos[index + 1]
      photos[index + 1] = temp
    }
    personalImages.value = photos
    hasPhotosChanged.value = true
  }
}

// 打开图片查看器
const openImageViewer = (imageUrl) => {
  if (imageUrl) {
    currentImageUrl.value = imageUrl
    isImageViewerOpen.value = true
  }
}

// 关闭图片查看器
const closeImageViewer = () => {
  isImageViewerOpen.value = false
  currentImageUrl.value = ''
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

// 计算注册天数
const getRegistrationDays = () => {
  if (!user.value.registrationDate) {
    return 0
  }
  const registrationDate = new Date(user.value.registrationDate)
  const today = new Date()
  const diffTime = Math.abs(today - registrationDate)
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  return diffDays
}

// 计算年龄
const getAge = () => {
  if (!user.value.birthDate) {
    return '未设置'
  }
  const birthDate = new Date(user.value.birthDate)
  const today = new Date()
  let age = today.getFullYear() - birthDate.getFullYear()
  const monthDiff = today.getMonth() - birthDate.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
    age--
  }
  return age
}

// 处理头像上传
const handleAvatarChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    // 重置文件输入框的值，允许再次选择同一个文件
    event.target.value = ''
    
    // 创建预览并打开裁剪器
    const reader = new FileReader()
    reader.onload = (e) => {
      cropperImageUrl.value = e.target.result
      isCropperOpen.value = true
    }
    reader.readAsDataURL(file)
  }
}

// 处理裁剪完成
const handleCrop = (croppedFile) => {
  avatarFile.value = croppedFile
  // 创建预览
  const reader = new FileReader()
  reader.onload = (e) => {
    avatarPreview.value = e.target.result
  }
  reader.readAsDataURL(croppedFile)
}

// 关闭裁剪器
const closeCropper = () => {
  isCropperOpen.value = false
  cropperImageUrl.value = ''
}

// 触发头像上传
const triggerAvatarUpload = () => {
  const avatarInput = document.querySelector('.profile__avatar-container input[type="file"]')
  if (avatarInput) {
    avatarInput.click()
  }
}

// 处理图片上传
const handleImageUpload = (event) => {
  const files = event.target.files
  if (files.length > 0) {
    hasPhotosChanged.value = true
    for (let i = 0; i < files.length; i++) {
      const file = files[i]
      // 立即添加占位符，确保数组长度稳定
      const photoId = generateId()
      const newPhoto = {
        id: photoId,
        file: file,
        preview: '', // 空预览，稍后更新
        loading: true // 标记为加载中
      }
      personalImages.value.push(newPhoto)
      
      // 异步加载图片
      const reader = new FileReader()
      reader.onload = (e) => {
        // 找到对应的照片并更新预览
        const photoIndex = personalImages.value.findIndex(p => p.id === photoId)
        if (photoIndex !== -1) {
          personalImages.value[photoIndex].preview = e.target.result
          personalImages.value[photoIndex].loading = false
        }
      }
      reader.readAsDataURL(file)
    }
  }
  // 重置文件输入，允许重复选择同一文件
  event.target.value = ''
}

// 删除图片
const deleteImage = (index) => {
  // 基于索引删除，确保即使有新图片正在加载也能正确删除
  personalImages.value.splice(index, 1)
  hasPhotosChanged.value = true
}

// 获取用户信息
const loadUserInfo = async () => {
  try {
    isLoading.value = true
    const username = localStorage.getItem('username')
    
    // 尝试从本地存储获取缓存的非图片数据
    const cachedUserData = localStorage.getItem(`user_${username}_basic`)
    const cacheTime = localStorage.getItem(`user_${username}_time`)
    const now = Date.now()
    
    // 如果有缓存且缓存时间小于5分钟，则使用缓存的基本信息
    if (cachedUserData && cacheTime && (now - parseInt(cacheTime)) < 5 * 60 * 1000) {
      const basicUserData = JSON.parse(cachedUserData)
      
      // 先设置基本信息，提高页面响应速度
      user.value = {
        id: basicUserData.id || null,
        username: basicUserData.username || '',
        email: basicUserData.email || '',
        title: basicUserData.title || '',
        gender: basicUserData.gender || '',
        height: basicUserData.height || '',
        weight: basicUserData.weight || '',
        bodyFatPercentage: basicUserData.bodyFatPercentage || '',
        lifestyle: basicUserData.lifestyle || '',
        city: basicUserData.city || '',
        birthDate: basicUserData.birthDate || '',
        bio: basicUserData.bio || '',
        phoneNumber: basicUserData.phoneNumber || '',
        qq: basicUserData.qq || '',
        goal: basicUserData.goal || '',
        registrationDate: basicUserData.registrationDate || '2026-03-20',
        avatar: basicUserData.avatar || '' // 从缓存读取头像
      }
      
      // 同时从服务器获取最新数据（包括图片）
      fetchLatestUserData(username)
      return
    }
    
    // 无缓存或缓存过期，从服务器获取
    await fetchLatestUserData(username)
  } catch (error) {
    console.error('Error:', error)
  } finally {
    isLoading.value = false
  }
}

// 从服务器获取最新用户数据（不包括个性图片）
const fetchLatestUserData = async (username) => {
  try {
    const userData = await getUserInfo(username)
    
    if (userData) {
      // 处理头像数据
      let avatarUrl = ''
      if (userData.avatar && userData.avatar.photoData) {
        avatarUrl = 'data:image/jpeg;base64,' + userData.avatar.photoData
      }
      
      // 构建完整用户对象（不包括个性图片）
      const completeUser = {
        id: userData.id || null,
        username: userData.username || '',
        email: userData.email || '',
        title: userData.title || '',
        gender: userData.gender || '',
        height: userData.height || '',
        weight: userData.weight || '',
        bodyFatPercentage: userData.bodyFatPercentage || '',
        lifestyle: userData.lifestyle || '',
        city: userData.city || '',
        birthDate: userData.birthDate || '',
        bio: userData.bio || '',
        phoneNumber: userData.phoneNumber || '',
        qq: userData.qq || '',
        goal: userData.goal || '',
        analysisNotes: userData.analysisNotes || '',
        registrationDate: userData.registrationDate || '2026-03-20',
        avatar: avatarUrl
      }
      
      // 更新用户数据
      user.value = completeUser
      
      // 缓存用户数据到本地存储（包括头像）
      const basicUserData = {
        ...completeUser,
        photos: [] // 不缓存个性图片
      }
      
      try {
        localStorage.setItem(`user_${username}_basic`, JSON.stringify(basicUserData))
        localStorage.setItem(`user_${username}_time`, Date.now().toString())
      } catch (storageError) {
        console.warn('本地存储缓存失败:', storageError)
        // 存储失败时不影响页面加载
      }
    } else {
      console.error('获取用户信息失败: 无数据返回')
    }
  } catch (error) {
    console.error('Error fetching latest user data:', error)
  }
}

// 加载个性图片
const loadPersonalImages = async () => {
  try {
    const username = localStorage.getItem('username')
    const userData = await getUserInfo(username)
    
    if (userData) {
      // 处理个性图片数据
      if (userData.photos && Array.isArray(userData.photos)) {
        personalImages.value = userData.photos.map((photo, index) => ({
          id: generateId(),
          file: null,
          preview: photo,
          loading: false
        }))
      } else {
        personalImages.value = []
      }
    } else {
      console.error('获取个性图片失败: 无数据返回')
    }
  } catch (error) {
    console.error('Error loading personal images:', error)
  }
}

const base64ToBlob = (base64, mimeType) => {
  const byteCharacters = atob(base64)
  const byteNumbers = new Array(byteCharacters.length)
  for (let i = 0; i < byteCharacters.length; i++) {
    byteNumbers[i] = byteCharacters.charCodeAt(i)
  }
  const byteArray = new Uint8Array(byteNumbers)
  return new Blob([byteArray], { type: mimeType })
}

const updateProfile = async () => {
  // 表单验证
  if (!user.value.username) {
    console.error('请输入用户名')
    return
  }
  
  if (user.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(user.value.email)) {
    console.error('请输入有效的邮箱地址')
    return
  }
  
  if (user.value.height && (isNaN(user.value.height) || user.value.height <= 0)) {
    console.error('请输入有效的身高')
    return
  }
  
  if (user.value.weight && (isNaN(user.value.weight) || user.value.weight <= 0)) {
    console.error('请输入有效的体重')
    return
  }
  
  try {
    isLoading.value = true
    
    // 先处理头像上传
    let currentAvatar = user.value.avatar
    if (avatarFile.value) {
      try {
        const avatarResult = await updateAvatar(user.value.id || '', avatarFile.value)
        
        if (avatarResult) {
          // 更新用户头像
          if (avatarResult.avatar) {
            // 直接使用后端返回的base64字符串
            if (avatarResult.avatar.photoData) {
              currentAvatar = 'data:image/jpeg;base64,' + avatarResult.avatar.photoData
              user.value.avatar = currentAvatar
              // 更新localStorage中的头像，以便Header组件能够实时更新
              localStorage.setItem('avatar', currentAvatar)
              // 触发自定义事件，通知Header组件更新头像
              window.dispatchEvent(new CustomEvent('avatar-updated', { detail: currentAvatar }))
            }
          }
        }
      } catch (avatarError) {
        // 继续执行，不阻止其他数据的更新
      } finally {
        // 清空头像文件和预览
        avatarFile.value = null
        avatarPreview.value = ''
      }
    }
    
    // 处理个性图片上传（只在有图片变更时发送请求）
    if (hasPhotosChanged.value) {
      try {
        // 确保用户ID存在
        if (!user.value.id) {
          console.error('用户ID不存在，无法上传图片')
        } else {
          // 准备要上传的图片
          const photosToUpload = []
          personalImages.value.forEach((photo, index) => {
            if (photo.file) {
              // 新上传的图片
              photosToUpload.push(photo.file)
            } else {
              // 原有的图片，需要重新编码发送
              const base64Data = photo.preview.replace(/^data:image\/[^;]+;base64,/, '')
              const blob = base64ToBlob(base64Data, 'image/jpeg')
              photosToUpload.push(blob)
            }
          })
          
          const photosResult = await updatePhotos(user.value.id, photosToUpload)
          
          if (photosResult) {
            // 重置图片变更状态
            hasPhotosChanged.value = false
          }
        }
      } catch (photosError) {
        // 继续执行，不阻止其他数据的更新
      }
    }
    
    // 然后更新其他个人信息
    // 优先从 localStorage 获取 userId，因为这是登录时保存的
    const userId = localStorage.getItem('userId') || user.value.id
    if (userId) {
      const userData = {
        id: userId,
        username: user.value.username || '',
        email: user.value.email || '',
        title: user.value.title || '',
        gender: user.value.gender || '',
        height: user.value.height || '',
        weight: user.value.weight || '',
        bodyFatPercentage: user.value.bodyFatPercentage || '',
        lifestyle: user.value.lifestyle || '',
        city: user.value.city || '',
        birthDate: user.value.birthDate || '',
        bio: user.value.bio || '',
        phoneNumber: user.value.phoneNumber || '',
        qq: user.value.qq || '',
        goal: user.value.goal || '',
        analysisNotes: user.value.analysisNotes || ''
      }
      
      const updatedUser = await updateUserInfo(userData)
      
      if (updatedUser) {
        // 更新用户信息
        user.value = {
          ...updatedUser,
          registrationDate: user.value.registrationDate || updatedUser.registrationDate,
          avatar: currentAvatar || updatedUser.avatar
        }
        localStorage.setItem('username', updatedUser.username || '')
        localStorage.setItem('email', updatedUser.email || '')
        
        // 更新用户数据备份，确保下次进入编辑模式时的备份是最新的
        userBackup.value = JSON.parse(JSON.stringify(user.value))
        
        // 切换回查看模式
        toggleEditMode(activeTab.value)
        
        // 清除用户信息缓存，确保下次加载时获取最新数据
        const username = localStorage.getItem('username')
        localStorage.removeItem(`user_${username}_basic`)
        localStorage.removeItem(`user_${username}_time`)
      }
    } else {
      console.error('用户ID不存在，请重新登录')
      ElMessage.error('用户ID不存在，请重新登录')
    }
  } catch (error) {
    console.error('保存用户信息失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  // 并行执行所有请求，提高加载速度
  Promise.all([
    loadUserInfo(),
    getWorkoutRecords(),
    getTotalWorkoutRecords()
  ]).catch(error => {
    console.error('加载数据时出错:', error)
  })
})
</script>