# AI-HEALTH 项目代码规范

## 1. 简介

本规范旨在统一 AI-HEALTH 项目的前后端代码风格，确保代码的一致性、可读性和可维护性。所有开发人员在参与项目开发时应遵循本规范。

## 2. 前端代码规范

### 2.1 Vue.js 组件规范

#### 2.1.1 组件命名

- 组件名称使用 PascalCase（大驼峰命名法）
- 文件名与组件名保持一致
- 公共组件放在 `components/common/` 目录
- 模块相关组件放在 `components/modules/` 对应模块目录
- 页面组件放在 `views/` 目录

#### 2.1.2 组件结构

- 使用 `<script setup>` 语法
- 组件模板简洁明了
- 样式单独放在 `styles/` 目录对应文件中
- 组件逻辑清晰，职责单一
- 使用组合式 API 进行状态管理和逻辑复用

#### 2.1.3 示例

```vue
<template>
  <div class="component-name">
    <!-- 组件内容 -->
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

// 组件逻辑
const count = ref(0)
const doubledCount = computed(() => count.value * 2)

function increment() {
  count.value++
}
</script>

<style scoped>
/* 组件样式（如需） */
.component-name {
  /* 样式 */
}
</style>
```

### 2.2 JavaScript/TypeScript 规范

#### 2.2.1 命名约定

- 变量和函数使用 camelCase（小驼峰命名法）
- 常量使用 UPPER\_CASE（全大写，下划线分隔）
- 类使用 PascalCase（大驼峰命名法）
- 文件名使用 kebab-case（短横线分隔）
- 组件名使用 PascalCase
- 状态管理 store 名使用 camelCase，以 `use` 开头

#### 2.2.2 代码风格

- 使用 2 个空格缩进
- 每行代码长度不超过 100 字符
- 适当使用空行分隔代码块
- 使用单引号或反引号
- 大括号使用 ESLint 风格（同行使）
- 箭头函数使用简洁语法
- 避免使用 `var`，优先使用 `const` 和 `let`

#### 2.2.3 示例

```javascript
// 常量定义
const API_BASE_URL = 'http://localhost:8080/api'

// 函数定义
function getUserInfo(userId) {
  // 函数逻辑
  return userService.getUserInfo(userId)
}

// 箭头函数
const fetchData = async () => {
  try {
    const response = await api.get('/data')
    return response.data
  } catch (error) {
    console.error('Error fetching data:', error)
    throw error
  }
}

// 变量定义
let userData = null
const isLoading = ref(false)
```

### 2.3 CSS 规范

#### 2.3.1 命名约定

- 使用 BEM 命名规范（Block, Element, Modifier）
- 类名使用 kebab-case（短横线分隔）
- 避免使用 ID 选择器
- 避免使用内联样式

#### 2.3.2 样式组织

- 全局样式放在 `styles/main.css`
- 组件样式放在 `styles/components/` 目录
- 页面样式放在 `styles/pages/` 目录
- 变量定义放在 `styles/variables.css`
- 主题样式放在 `styles/themes/` 目录
- 布局样式放在 `styles/layouts/` 目录
- 工具样式放在 `styles/utils/` 目录

#### 2.3.3 示例

```css
/* BEM 命名示例 */
.card {
  /* 块样式 */
  background-color: var(--bg-card);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-lg);
}

.card__title {
  /* 元素样式 */
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  margin-bottom: var(--spacing-md);
}

.card--highlight {
  /* 修饰符样式 */
  border: 2px solid var(--theme-color);
  box-shadow: var(--shadow-md);
}
```

### 2.4 状态管理规范

#### 2.4.1 Pinia 规范

- 使用 Pinia 进行状态管理
- 每个 store 职责单一
- 状态命名使用 camelCase
- 动作（actions）使用 camelCase
- 计算属性（getters）使用 camelCase

#### 2.4.2 示例

```javascript
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    token: localStorage.getItem('token') || null,
    loading: false,
    error: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userInfo: (state) => state.user
  },

  actions: {
    async login(credentials) {
      this.loading = true
      this.error = null
      try {
        const response = await userService.login(credentials)
        this.token = response.token
        this.user = response.user
        localStorage.setItem('token', response.token)
        return response
      } catch (error) {
        this.error = error.message
        throw error
      } finally {
        this.loading = false
      }
    }
  }
})
```

### 2.5 API 服务规范

#### 2.5.1 服务结构

- 基础 API 服务放在 `services/api.js`
- 业务服务放在对应的服务文件中（如 `userService.js`、`healthService.js`）
- API 路径统一管理在 `utils/apiPaths.js`

#### 2.5.2 示例

```javascript
// services/api.js
import axios from 'axios'

const api = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default api

// services/userService.js
import api from './api'
import apiPaths from '../utils/apiPaths'

const userService = {
  login: async (credentials) => {
    return api.post(apiPaths.user.login, credentials)
  },
  // 其他方法
}

export default userService
```

## 3. 后端代码规范

### 3.1 Java 代码规范

#### 3.1.1 命名约定

- 包名使用小写字母，多级包名用点分隔
- 类名使用 PascalCase（大驼峰命名法）
- 方法名和变量名使用 camelCase（小驼峰命名法）
- 常量使用 UPPER\_CASE（全大写，下划线分隔）
- 接口名使用 PascalCase，通常以 `Service` 结尾
- 实现类名使用 PascalCase，通常以 `ServiceImpl` 结尾
- 控制器类名使用 PascalCase，通常以 `Controller` 结尾
- 实体类名使用 PascalCase

#### 3.1.2 代码风格

- 使用 4 个空格缩进
- 每行代码长度不超过 120 字符
- 适当使用空行分隔代码块
- 大括号使用 Java 标准风格（新行使）
- 方法之间使用空行分隔
- 变量声明后空一行
- 方法体内逻辑块之间空一行

#### 3.1.3 示例

```java
package com.aihealth.service.impl;

import com.aihealth.entity.User;
import com.aihealth.repository.UserRepository;
import com.aihealth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    private static final int MAX_RETRY_COUNT = 3;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public User getUserById(Long id) {
        // 方法逻辑
        return userRepository.findById(id).orElse(null);
    }
    
    @Override
    public User register(User user) {
        // 方法逻辑
        return userRepository.save(user);
    }
}
```

### 3.2 Spring Boot 规范

#### 3.2.1 项目结构

- 控制器放在 `controller` 包
- 服务接口放在 `service` 包
- 服务实现放在 `service/impl` 包
- 实体类放在 `entity` 包
- 仓库接口放在 `repository` 包
- 配置类放在 `config` 包
- 工具类放在 `util` 包
- 异常类放在 `exception` 包
- 数据传输对象放在 `dto` 包

#### 3.2.2 注解使用

- 控制器使用 `@RestController` 注解
- 服务实现使用 `@Service` 注解
- 仓库接口使用 `@Repository` 注解
- 配置类使用 `@Configuration` 注解
- 实体类使用 `@Entity` 注解
- 请求映射使用 `@RequestMapping` 或更具体的注解（如 `@GetMapping`）
- 依赖注入使用 `@Autowired` 或构造函数注入

#### 3.2.3 异常处理

- 使用全局异常处理器 `GlobalExceptionHandler`
- 自定义异常继承 `BaseException`
- 异常处理逻辑清晰明了
- 统一返回错误响应格式

#### 3.2.4 示例

```java
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody UserRegisterRequest request) {
        // 处理注册逻辑
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        
        User registeredUser = userService.register(user);
        return mapToUserResponse(registeredUser);
    }
    
    @GetMapping("/info")
    public UserResponse getUserInfo(@RequestParam("username") String username) {
        User user = userService.getUserInfo(username);
        return mapToUserResponse(user);
    }
    
    private UserResponse mapToUserResponse(User user) {
        // 映射逻辑
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        return response;
    }
}
```

## 4. 通用规范

### 4.1 注释规范

#### 4.1.1 前端注释

- 组件功能注释：在组件顶部添加组件功能说明
- 复杂逻辑注释：对复杂业务逻辑添加注释
- 关键变量注释：对关键变量的用途添加注释
- 函数注释：对函数的功能、参数和返回值添加注释

#### 4.1.2 后端注释

- 类注释：使用 Javadoc 注释说明类的功能
- 方法注释：使用 Javadoc 注释说明方法的功能、参数和返回值
- 复杂逻辑注释：对复杂业务逻辑添加注释
- 关键变量注释：对关键变量的用途添加注释
- 常量注释：对常量的含义添加注释

#### 4.1.3 示例

**前端注释示例**：

```javascript
/**
 * 用户状态管理
 * 负责管理用户的登录状态、用户信息等
 */
export const useUserStore = defineStore('user', {
  // 状态定义
})

/**
 * 登录函数
 * @param {Object} credentials - 登录凭证
 * @param {string} credentials.username - 用户名
 * @param {string} credentials.password - 密码
 * @returns {Promise<Object>} 登录响应
 */
async function login(credentials) {
  // 登录逻辑
}
```

**后端注释示例**：

```java
/**
 * 用户服务接口
 * 定义用户相关的业务逻辑方法
 */
public interface UserService {
    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册后的用户信息
     */
    User register(User user);
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录后的用户信息
     */
    User login(String username, String password);
}
```

### 4.2 版本控制规范

#### 4.2.1 Git 分支管理

- `main` 分支：主分支，用于发布生产版本
- `develop` 分支：开发分支，用于集成开发
- `feature/` 分支：功能分支，用于开发新功能
- `bugfix/` 分支：修复分支，用于修复 bug
- `hotfix/` 分支：紧急修复分支，用于生产环境的紧急修复

#### 4.2.2 提交规范

- 提交信息清晰明了
- 提交信息格式：`[类型] 描述`
- 类型包括：
  - `feat`（新功能）
  - `fix`（修复）
  - `docs`（文档）
  - `style`（样式）
  - `refactor`（重构）
  - `test`（测试）
  - `chore`（构建/依赖）
- 提交信息应简洁明了，描述具体变更内容

#### 4.2.3 示例

- `[feat] 添加用户注册功能`
- `[fix] 修复登录验证逻辑`
- `[docs] 更新API文档`
- `[refactor] 重构用户服务实现`
- `[test] 添加单元测试`

### 4.3 代码质量

#### 4.3.1 前端

- 使用 ESLint 进行代码检查
- 使用 Prettier 进行代码格式化
- 避免使用 `any` 类型（TypeScript）
- 合理使用类型定义
- 避免使用魔法数字和硬编码字符串
- 保持组件和函数的职责单一
- 合理使用组合式 API 进行逻辑复用

#### 4.3.2 后端

- 使用 IDE 的代码检查工具
- 避免使用魔法数字
- 合理使用设计模式
- 保持方法职责单一
- 避免长方法和长类
- 合理使用异常处理
- 避免 SQL 注入和其他安全问题

### 4.4 安全规范

#### 4.4.1 前端安全

- 避免在前端存储敏感信息
- 对用户输入进行验证
- 避免使用 eval() 和其他危险函数
- 合理使用 HTTPS
- 避免 XSS 攻击

#### 4.4.2 后端安全

- 使用 JWT 进行身份验证
- 对密码进行加密存储
- 对用户输入进行验证
- 避免 SQL 注入
- 合理使用 HTTPS
- 配置 CORS 策略
- 避免 CSRF 攻击

## 5. 项目结构规范

### 5.1 前端结构

```
frontend/
├── src/
│   ├── components/             # 组件
│   │   ├── common/            # 公共组件
│   │   └── modules/           # 功能模块组件
│   ├── composables/            # 组合式 API
│   ├── directives/             # 自定义指令
│   ├── router/                 # 路由配置
│   ├── services/               # API 服务
│   ├── stores/                 # 状态管理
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
│   ├── views/                  # 页面组件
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

### 5.2 后端结构

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/aihealth/
│   │   │   ├── config/           # 配置类
│   │   │   ├── controller/       # 控制器
│   │   │   ├── dto/              # 数据传输对象
│   │   │   ├── entity/           # 实体类
│   │   │   ├── exception/        # 异常类
│   │   │   ├── repository/       # 数据访问层
│   │   │   ├── service/          # 业务逻辑层
│   │   │   │   └── impl/         # 服务实现
│   │   │   ├── util/             # 工具类
│   │   │   └── Application.java  # 应用入口
│   │   └── resources/            # 资源文件
│   │       ├── static/            # 静态资源
│   │       └── application.properties    # 应用配置
│   └── test/                    # 测试代码
├── pom.xml                     # Maven 配置
└── README.md                   # 项目说明
```

## 6. 开发流程规范

### 6.1 开发流程

1. **需求分析**：理解需求，确定开发范围
2. **设计**：设计代码结构和实现方案
3. **编码**：按照规范编写代码
4. **测试**：编写和运行测试
5. **代码审查**：进行代码审查
6. **提交**：提交代码到版本控制系统
7. **部署**：部署到测试或生产环境

### 6.2 代码审查

- 代码审查应关注代码质量、安全性和性能
- 审查者应检查代码是否符合规范
- 审查者应提供建设性的反馈
- 开发者应根据反馈进行修改

<br />

## 7. 总结

本规范旨在为 AI-HEALTH 项目提供统一的代码风格和最佳实践，确保代码的一致性、可读性和可维护性。所有开发人员在参与项目开发时应严格遵循本规范，以提高代码质量和开发效率。

规范将根据项目的发展和技术的进步不断更新和完善，确保其与项目的实际需求保持一致。
