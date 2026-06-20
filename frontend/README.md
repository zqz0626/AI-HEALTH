# AI-HEALTH 前端项目

## 项目简介

AI-HEALTH 前端项目是一个基于 Vue 3 的健康管理系统前端应用，提供直观、易用的用户界面，支持用户管理、健康记录（饮食、情绪、睡眠、体重、运动）等功能。

## 技术栈

- **前端框架**：Vue 3 (Composition API)
- **状态管理**：Pinia
- **路由管理**：Vue Router
- **UI 组件库**：Element Plus
- **构建工具**：Vite
- **开发语言**：JavaScript/TypeScript
- **样式方案**：原生 CSS + CSS 变量

## 项目结构

### 前端项目结构详解

```
frontend/
├── src/
│   ├── components/             # 组件
│   │   ├── common/            # 公共组件
│   │   │   ├── CustomDatePicker.vue  # 自定义日期选择器
│   │   │   ├── CustomDateTimePicker.vue  # 自定义日期时间选择器
│   │   │   ├── Header.vue      # 头部组件
│   │   │   ├── ImageCropper.vue  # 图片裁剪组件
│   │   │   ├── ImageViewer.vue  # 图片查看器
│   │   │   ├── Layout.vue      # 布局组件
│   │   │   ├── Login.vue       # 登录组件
│   │   │   ├── Sidebar.vue      # 侧边栏组件
│   │   │   ├── ThemeToggle.vue  # 主题切换组件
│   │   │   ├── VirtualList.vue  # 虚拟列表组件
│   │   │   └── WeightChart.vue  # 体重图表组件
│   │   └── modules/           # 功能模块组件
│   │       ├── exercise-record/  # 运动记录模块
│   │       │   ├── ExerciseForm.vue  # 运动记录表单
│   │       │   └── ExerciseRecordList.vue  # 运动记录列表
│   │       ├── food-record/     # 饮食记录模块
│   │       │   ├── FoodForm.vue  # 饮食记录表单
│   │       │   └── FoodRecordList.vue  # 饮食记录列表
│   │       ├── mood-record/     # 情绪记录模块
│   │       │   ├── MoodForm.vue  # 情绪记录表单
│   │       │   └── MoodRecordList.vue  # 情绪记录列表
│   │       ├── sleep-record/    # 睡眠记录模块
│   │       │   ├── SleepForm.vue  # 睡眠记录表单
│   │       │   └── SleepRecordList.vue  # 睡眠记录列表
│   │       └── weight-record/   # 体重记录模块
│   │           ├── WeightForm.vue  # 体重记录表单
│   │           └── WeightRecordList.vue  # 体重记录列表
│   ├── composables/            # 组合式 API
│   ├── directives/             # 自定义指令
│   │   └── lazyLoad.js        # 图片懒加载指令
│   ├── router/                 # 路由配置
│   │   └── index.js            # 路由配置文件
│   ├── services/               # API 服务
│   │   ├── api.js             # 基础 API 服务
│   │   ├── healthService.js    # 健康数据服务
│   │   └── userService.js      # 用户服务
│   ├── stores/                 # 状态管理
│   │   ├── healthStore.js      # 健康数据状态
│   │   ├── themeStore.js       # 主题状态
│   │   └── userStore.js        # 用户状态
│   ├── styles/                 # 样式文件
│   │   ├── components/         # 组件样式
│   │   ├── layouts/            # 布局样式
│   │   ├── pages/              # 页面样式
│   │   ├── themes/             # 主题样式
│   │   ├── utils/              # 工具样式
│   │   ├── main.css            # 主样式文件
│   │   ├── reset.css           # 重置样式
│   │   └── variables.css       # 变量定义
│   ├── utils/                  # 工具函数
│   │   ├── apiPaths.js         # API 路径管理
│   │   ├── commonUtils.js      # 通用工具函数
│   │   ├── errorHandler.js     # 错误处理工具
│   │   ├── exerciseRecordApi.js  # 运动记录 API
│   │   ├── foodRecordApi.js     # 饮食记录 API
│   │   ├── moodRecordApi.js     # 情绪记录 API
│   │   ├── sleepRecordApi.js    # 睡眠记录 API
│   │   ├── theme.js            # 主题相关工具
│   │   ├── userApi.js          # 用户 API
│   │   └── weightRecordApi.js   # 体重记录 API
│   ├── views/                  # 页面组件
│   │   ├── Analysis.vue        # 数据分析页面
│   │   ├── Dashboard.vue       # 仪表盘页面
│   │   ├── ExerciseRecord.vue  # 运动记录页面
│   │   ├── FoodRecord.vue      # 饮食记录页面
│   │   ├── MoodRecord.vue      # 情绪记录页面
│   │   ├── Profile.vue         # 个人资料页面
│   │   ├── Settings.vue        # 设置页面
│   │   ├── SleepRecord.vue     # 睡眠记录页面
│   │   └── WeightRecord.vue    # 体重记录页面
│   ├── App.vue                 # 根组件
│   └── main.js                 # 应用入口
├── .gitignore                  # Git 忽略文件
├── README.md                   # 项目说明
├── index.html                  # HTML 模板
├── package-lock.json           # 依赖锁定文件
├── package.json                # 项目配置
├── tsconfig.json               # TypeScript 配置
└── vite.config.js              # Vite 配置
```

### 目录结构说明

- **components/**: 包含所有组件，分为公共组件和功能模块组件
- **composables/**: 包含组合式 API，用于封装可复用的逻辑
- **directives/**: 包含自定义指令，如图片懒加载
- **router/**: 包含路由配置，定义应用的路由规则
- **services/**: 包含 API 服务，处理与后端的通信
- **stores/**: 包含状态管理，使用 Pinia 管理应用状态
- **styles/**: 包含样式文件，按功能分类组织
- **utils/**: 包含工具函数，提供通用功能
- **views/**: 包含页面组件，显示完整页面

### 核心文件说明

- **main.js**: 前端应用的主入口文件，负责创建和配置 Vue 应用实例
- **App.vue**: 前端应用的根组件，作为应用的容器
- **router/index.js**: 路由配置文件，定义应用的路由规则和路由守卫
- **stores/userStore.js**: 用户状态管理，管理用户的登录状态和用户信息
- **stores/healthStore.js**: 健康数据状态管理，管理健康记录数据
- **stores/themeStore.js**: 主题状态管理，管理应用的主题设置
- **services/api.js**: 基础 API 服务，封装 HTTP 请求
- **styles/variables.css**: 样式变量定义，管理应用的颜色、间距等变量
- **package.json**: 项目配置文件，管理依赖和脚本

## 核心文件说明

### 1. 应用入口文件

#### main.js
- **功能**：前端应用的主入口文件，负责创建和配置 Vue 应用实例
- **主要组件**：
  - 创建 Pinia 实例
  - 创建 Vue 应用实例
  - 使用插件（Pinia、路由、Element Plus）
  - 注册全局指令（懒加载）
  - 初始化主题
  - 挂载应用
- **使用场景**：应用启动时自动执行

### 2. 路由配置

#### router/index.js
- **功能**：前端路由配置，定义应用的路由规则和路由守卫
- **主要组件**：
  - 定义路由规则，映射路径到组件
  - 配置路由守卫，实现登录验证
- **使用场景**：管理应用的路由导航，确保用户只能访问有权限的页面

### 3. 状态管理

#### stores/userStore.js
- **功能**：用户状态管理，负责管理用户的登录状态、用户信息等
- **主要状态**：
  - `user`：用户信息
  - `token`：JWT 令牌
  - `userId`：用户 ID
  - `username`：用户名
  - `loading`：加载状态
  - `error`：错误信息
- **主要方法**：
  - `login()`：用户登录
  - `register()`：用户注册
  - `getUserInfo()`：获取用户信息
  - `updateUserInfo()`：更新用户信息
  - `changePassword()`：修改密码
  - `logout()`：用户登出
- **使用场景**：管理用户相关的状态和操作

#### stores/healthStore.js
- **功能**：健康数据状态管理，负责管理健康数据的状态，包括饮食、运动、睡眠、体重、情绪记录等
- **主要状态**：
  - `foodRecords`：饮食记录
  - `exerciseRecords`：运动记录
  - `sleepRecords`：睡眠记录
  - `weightRecords`：体重记录
  - `moodRecords`：情绪记录
  - `aiAnalysis`：AI 分析相关
  - `aiAnalysisRecords`：AI 分析记录
  - `healthStats`：健康统计数据
- **主要方法**：
  - 各种记录的增删改查方法
  - AI 分析生成和管理方法
  - 健康统计数据更新方法
- **使用场景**：管理健康数据相关的状态和操作

#### stores/themeStore.js
- **功能**：主题状态管理，负责管理应用的主题状态，如当前主题、主题切换等
- **使用场景**：管理应用的主题设置和切换

### 4. API 服务

#### services/api.js
- **功能**：基础 API 服务，封装 HTTP 请求，提供统一的 API 调用方法
- **使用场景**：所有 API 调用的基础服务

#### services/userService.js
- **功能**：用户服务，提供用户相关的 API 调用方法
- **主要方法**：
  - `login()`：用户登录
  - `register()`：用户注册
  - `getUserInfo()`：获取用户信息
  - `updateUserInfo()`：更新用户信息
  - `changePassword()`：修改密码
  - `getCaptcha()`：获取验证码
- **使用场景**：处理用户相关的 API 请求

#### services/healthService.js
- **功能**：健康数据服务，提供健康数据相关的 API 调用方法
- **主要方法**：
  - 饮食记录相关方法
  - 运动记录相关方法
  - 睡眠记录相关方法
  - 体重记录相关方法
  - 情绪记录相关方法
  - AI 分析相关方法
- **使用场景**：处理健康数据相关的 API 请求

### 5. 工具函数

#### utils/apiPaths.js
- **功能**：API 路径管理，集中管理所有 API 接口的路径
- **使用场景**：统一管理 API 路径，方便维护

#### utils/commonUtils.js
- **功能**：通用工具函数，提供通用的工具函数，如日期格式化、数据处理等
- **使用场景**：提供通用的工具函数

#### utils/errorHandler.js
- **功能**：错误处理工具，提供统一的错误处理逻辑，如 API 错误处理、表单验证等
- **使用场景**：处理应用中的各种错误

#### utils/theme.js
- **功能**：主题相关工具，提供主题相关的工具函数，如主题切换、主题样式管理等
- **使用场景**：管理应用的主题相关功能

### 6. 自定义指令

#### directives/lazyLoad.js
- **功能**：图片懒加载指令，实现图片的懒加载功能
- **使用场景**：优化图片加载性能

### 7. 页面组件

#### views/Dashboard.vue
- **功能**：仪表盘页面，显示用户健康数据的概览和快捷入口
- **使用场景**：用户登录后的首页，提供健康数据的概览

#### views/FoodRecord.vue
- **功能**：饮食记录页面，显示和管理用户的饮食记录
- **使用场景**：管理用户的饮食记录

#### views/ExerciseRecord.vue
- **功能**：运动记录页面，显示和管理用户的运动记录
- **使用场景**：管理用户的运动记录

#### views/SleepRecord.vue
- **功能**：睡眠记录页面，显示和管理用户的睡眠记录
- **使用场景**：管理用户的睡眠记录

#### views/WeightRecord.vue
- **功能**：体重记录页面，显示和管理用户的体重记录
- **使用场景**：管理用户的体重记录

#### views/MoodRecord.vue
- **功能**：情绪记录页面，显示和管理用户的情绪记录
- **使用场景**：管理用户的情绪记录

#### views/Profile.vue
- **功能**：个人资料页面，显示和编辑用户的个人信息
- **使用场景**：管理用户的个人信息

#### views/Settings.vue
- **功能**：设置页面，提供应用的设置选项，如主题、通知等
- **使用场景**：配置应用的设置

#### views/Analysis.vue
- **功能**：数据分析页面，显示用户健康数据的统计分析和可视化图表
- **使用场景**：分析用户的健康数据

### 8. 通用组件

#### components/common/Login.vue
- **功能**：登录组件，提供用户登录、注册和忘记密码功能
- **使用场景**：用户登录和注册

#### components/common/Header.vue
- **功能**：头部组件，显示应用标题、用户信息和主题切换按钮
- **使用场景**：应用的顶部导航栏

#### components/common/Sidebar.vue
- **功能**：侧边栏组件，显示应用的导航菜单，支持路由跳转
- **使用场景**：应用的侧边导航菜单

#### components/common/Layout.vue
- **功能**：布局组件，提供应用的基本布局结构，包含侧边栏和主内容区
- **使用场景**：应用的整体布局

#### components/common/ThemeToggle.vue
- **功能**：主题切换组件，提供明暗主题切换功能
- **使用场景**：切换应用的主题

#### components/common/ImageCropper.vue
- **功能**：图片裁剪组件，提供图片上传和裁剪功能，用于头像和照片上传
- **使用场景**：上传和裁剪用户头像和照片

#### components/common/ImageViewer.vue
- **功能**：图片查看器组件，提供图片查看功能，支持放大、缩小等操作
- **使用场景**：查看用户上传的图片

#### components/common/CustomDatePicker.vue
- **功能**：自定义日期选择器组件，提供日期选择功能，支持自定义格式和样式
- **使用场景**：选择日期

#### components/common/CustomDateTimePicker.vue
- **功能**：自定义日期时间选择器组件，提供日期时间选择功能，支持自定义格式和样式
- **使用场景**：选择日期时间

#### components/common/VirtualList.vue
- **功能**：虚拟列表组件，高效渲染长列表，提高性能
- **使用场景**：显示大量数据的列表

#### components/common/WeightChart.vue
- **功能**：体重图表组件，显示体重变化趋势图表
- **使用场景**：展示用户的体重变化趋势

### 9. 功能模块组件

#### components/modules/food-record/FoodForm.vue
- **功能**：饮食记录表单组件，提供创建和编辑饮食记录的表单
- **使用场景**：创建和编辑饮食记录

#### components/modules/food-record/FoodRecordList.vue
- **功能**：饮食记录列表组件，显示饮食记录列表，支持分页和筛选
- **使用场景**：显示和管理饮食记录列表

#### components/modules/exercise-record/ExerciseForm.vue
- **功能**：运动记录表单组件，提供创建和编辑运动记录的表单
- **使用场景**：创建和编辑运动记录

#### components/modules/exercise-record/ExerciseRecordList.vue
- **功能**：运动记录列表组件，显示运动记录列表，支持分页和筛选
- **使用场景**：显示和管理运动记录列表

#### components/modules/sleep-record/SleepForm.vue
- **功能**：睡眠记录表单组件，提供创建和编辑睡眠记录的表单
- **使用场景**：创建和编辑睡眠记录

#### components/modules/sleep-record/SleepRecordList.vue
- **功能**：睡眠记录列表组件，显示睡眠记录列表，支持分页和筛选
- **使用场景**：显示和管理睡眠记录列表

#### components/modules/weight-record/WeightForm.vue
- **功能**：体重记录表单组件，提供创建和编辑体重记录的表单
- **使用场景**：创建和编辑体重记录

#### components/modules/weight-record/WeightRecordList.vue
- **功能**：体重记录列表组件，显示体重记录列表，支持分页和筛选
- **使用场景**：显示和管理体重记录列表

#### components/modules/mood-record/MoodForm.vue
- **功能**：情绪记录表单组件，提供创建和编辑情绪记录的表单
- **使用场景**：创建和编辑情绪记录

#### components/modules/mood-record/MoodRecordList.vue
- **功能**：情绪记录列表组件，显示情绪记录列表，支持分页和筛选
- **使用场景**：显示和管理情绪记录列表

## 样式系统

### 样式架构概述

本项目采用模块化的 CSS 架构，遵循以下设计原则：

- **BEM 命名规范**：块(Block)、元素(Element)、修饰符(Modifier)
- **CSS 变量驱动**：所有颜色、间距、阴影等使用 CSS 变量
- **主题化设计**：支持日间/夜间模式切换
- **组件化样式**：每个组件有独立的样式文件
- **响应式优先**：移动优先的响应式设计

### 样式文件结构

```
styles/
├── main.css                 # 主入口文件，导入所有样式
├── reset.css               # CSS 重置样式
├── variables.css           # CSS 变量定义
├── themes/
│   └── dark.css           # 夜间模式样式
├── components/             # 组件样式
│   ├── app.css            # 应用容器
│   ├── buttons.css        # 按钮组件
│   ├── cards.css          # 卡片组件
│   ├── dashboard.css      # 仪表盘
│   ├── forms.css          # 表单组件
│   ├── header.css         # 头部导航
│   ├── layout.css         # 布局组件
│   ├── modals.css         # 模态框
│   └── sidebar.css        # 侧边栏
├── pages/                  # 页面样式
│   ├── login.css          # 登录页
│   ├── record.css         # 记录页面
│   └── settings.css       # 设置页面
├── layouts/                # 布局样式
│   ├── grid.css           # 网格系统
│   └── responsive.css     # 响应式断点
└── utils/                  # 工具样式
    └── animations.css     # 动画效果
```

### CSS 变量系统

#### 主题颜色变量

```css
/* 主色调 - 绿色主题 */
--theme-color: #4CAF50;        /* 主题色 */
--theme-dark: #388E3C;         /* 深色主题 */
--theme-light: #81C784;        /* 浅色主题 */
--theme-color-rgb: 76, 175, 80; /* RGB格式，用于透明度 */
--theme-text-color: #ffffff;    /* 主题文字颜色 */
```

#### 功能颜色变量

```css
--success-color: #4CAF50;  /* 成功状态 */
--error-color: #F44336;    /* 错误/危险状态 */
--warning-color: #FF9800;  /* 警告状态 */
--info-color: #2196F3;     /* 信息提示 */
```

#### 背景颜色变量

```css
/* 日间模式 */
--bg-primary: #FFFFFF;     /* 主背景 */
--bg-secondary: #F5F5F5;   /* 次要背景 */
--bg-tertiary: #f9f9f9;    /* 第三层背景 */
--bg-card: #FFFFFF;        /* 卡片背景 */

/* 夜间模式 */
--bg-primary: #121212;
--bg-secondary: #1e1e1e;
--bg-tertiary: #2d2d2d;
--bg-card: #252525;
```

#### 文本颜色变量

```css
/* 日间模式 */
--text-primary: #333333;   /* 主要文字 */
--text-secondary: #666666; /* 次要文字 */
--text-tertiary: #999999;  /* 辅助文字 */

/* 夜间模式 */
--text-primary: #e0e0e0;
--text-secondary: #b0b0b0;
--text-tertiary: #808080;
```

#### 间距系统

```css
--spacing-xs: 4px;   /* 超小间距 */
--spacing-sm: 8px;   /* 小间距 */
--spacing-md: 16px;  /* 中间距 */
--spacing-lg: 24px;  /* 大间距 */
--spacing-xl: 40px;  /* 超大间距 */
```

#### 圆角系统

```css
--border-radius-sm: 4px;   /* 小圆角 - 标签、徽章 */
--border-radius-md: 8px;   /* 中圆角 - 输入框 */
--border-radius-lg: 12px;  /* 大圆角 - 按钮、卡片 */
--border-radius-xl: 16px;  /* 超大圆角 - 模态框 */
--border-radius-full: 50%; /* 完全圆角 - 圆形元素 */
```

#### 阴影系统

```css
/* 日间模式 */
--shadow-sm: 0 2px 4px rgba(0, 0, 0, 0.05);   /* 轻微阴影 */
--shadow-md: 0 4px 12px rgba(0, 0, 0, 0.08);  /* 中等阴影 */
--shadow-lg: 0 8px 24px rgba(0, 0, 0, 0.12);  /* 强烈阴影 */

/* 夜间模式 */
--shadow-sm: 0 2px 4px rgba(0, 0, 0, 0.3);
--shadow-md: 0 4px 12px rgba(0, 0, 0, 0.4);
--shadow-lg: 0 8px 24px rgba(0, 0, 0, 0.5);
```

## 环境要求

- Node.js 18+
- npm 7+

## 安装和运行

### 1. 克隆项目

```bash
git clone <项目地址>
cd AI-HEALTH/frontend
```

### 2. 安装依赖

```bash
npm install
```

### 3. 运行开发服务器

```bash
npm run dev
```

前端服务默认运行在 `http://localhost:5173`。

### 4. 构建生产版本

```bash
npm run build
```

构建后的文件将生成在 `dist` 目录。

## 部署说明

### 生产环境部署

1. **构建项目**：
   ```bash
   npm run build
   ```

2. **部署到 Web 服务器**：
   - 将 `dist` 目录部署到 Nginx、Apache 等 Web 服务器
   - 配置服务器以支持 SPA 应用（处理路由）

### Nginx 配置示例

```nginx
server {
    listen 80;
    server_name example.com;

    root /path/to/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

### Docker 部署（可选）

1. **创建 Dockerfile**：
   ```dockerfile
   FROM nginx:alpine
   COPY dist /usr/share/nginx/html
   COPY nginx.conf /etc/nginx/conf.d/default.conf
   EXPOSE 80
   ```

2. **创建 nginx.conf**：
   ```nginx
   server {
       listen 80;
       server_name localhost;

       root /usr/share/nginx/html;
       index index.html;

       location / {
           try_files $uri $uri/ /index.html;
       }
   }
   ```

3. **构建 Docker 镜像**：
   ```bash
   docker build -t aihealth-frontend .
   ```

4. **运行 Docker 容器**：
   ```bash
   docker run -p 80:80 --name aihealth-frontend aihealth-frontend
   ```

## 开发指南

### 代码风格

项目遵循统一的代码风格规范，详见项目根目录下的 `CODE_STYLE_GUIDE.md` 文件。

### 开发流程

1. 克隆项目
2. 安装依赖
3. 启动开发服务器
4. 编写代码
5. 运行构建命令确保代码可以正常构建
6. 提交代码

### 最佳实践

1. **组件化开发**：将 UI 拆分为可复用的组件
2. **状态管理**：使用 Pinia 管理应用状态
3. **API 调用**：通过服务层封装 API 调用
4. **样式规范**：使用 CSS 变量和 BEM 命名规范
5. **响应式设计**：确保应用在不同设备上都能正常显示
6. **主题支持**：确保应用在明暗主题下都能正常显示

## 浏览器兼容性

- Chrome (最新版本)
- Firefox (最新版本)
- Safari (最新版本)
- Edge (最新版本)

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件
