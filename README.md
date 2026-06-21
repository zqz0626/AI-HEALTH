# AI-Health 智能健康追踪系统

AI 驱动的全维度个人健康管理平台，支持记录饮食、运动、睡眠、情绪和体重五大类健康数据，通过 AI 双引擎提供智能健康分析与个性化对话助手。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端语言 | Java 21 |
| 后端框架 | Spring Boot 3.2.0, Spring Security, Spring Data JPA |
| 数据库 | MySQL 8.0+ (JPA 自动建表) |
| 认证 | JWT (jjwt 0.11.5) |
| 缓存 | Ehcache |
| API 文档 | SpringDoc OpenAPI 2.0.2 (Swagger UI) |
| 前端框架 | Vue 3 (Composition API), Vue Router 5, Pinia 3 |
| 构建工具 | Vite 8 |
| UI 组件 | Element Plus 2 |
| 图表 | ECharts 6, Chart.js 4 |
| HTTP 客户端 | Axios |
| AI 分析引擎 | Sophnet API — DeepSeek V4 Pro |
| AI 对话引擎 | Sophnet API — Kimi K2.6 (文本+多模态) |

---

## 功能模块

### 用户系统

完整的账户生命周期管理，支撑所有业务模块的个性化体验。

| 功能 | 说明 |
|------|------|
| 注册/登录 | 验证码保护，注册即返回 JWT 令牌 |
| 个人资料管理 | 头像、性别、身高、体重、体脂率、城市、生日、简介、QQ、手机号、目标等 20+ 字段 |
| 密码管理 | 修改密码（需旧密码验证）、忘记密码（密保问题验证后重置） |
| 安全设置 | 绑定与验证密保问题 |
| 筛选偏好 | JSON 格式持久化用户的筛选条件 |
| 账户删除 | 注销账户并级联清理所有关联数据 |
| 个性相册 | 多张照片上传展示个人风采 |

---

### 饮食记录

记录每日三餐及加餐，支持 AI 图像识别与营养估算。

| 项目 | 说明 |
|------|------|
| 数据字段 | 餐别（早餐/午餐/晚餐/加餐）、记录时间、卡路里、碳水化合物/蛋白质/脂肪（g）、备注、图片、AI 截图数据 |
| 子实体 | `FoodItem`（食物名称+份数，一对多级联）、`FoodPhoto`（照片数据，一对多级联） |
| 操作类型 | 新增、查看（按日期筛选）、编辑、单条删除、批量删除、全部清空、收藏切换 |
| 汇总接口 | 返回指定日期范围内的总热量、总碳水/蛋白/脂肪等营养汇总 |
| AI 集成 | 支持上传食物图片，AI 自动识别食物种类并估算营养成分 |

---

### 运动记录

记录日常运动锻炼，支持多项运动组合，自动累算总消耗热量。

| 项目 | 说明 |
|------|------|
| 数据字段 | 记录名称、记录时间、总消耗卡路里（自动累算）、备注、图片、AI 截图数据 |
| 子实体 | `WorkoutItem`（运动类型+计量+消耗卡路里，一对多级联）、`WorkoutPhoto`（照片数据，一对多级联） |
| 操作类型 | 新增、查看（按年月筛选）、编辑、单条删除、批量删除、收藏切换 |
| 汇总接口 | 指定日期范围内的运动总消耗、运动项统计 |

---

### 睡眠记录

记录每日睡眠情况，自动计算时长，追踪睡眠质量变化。

| 项目 | 说明 |
|------|------|
| 数据字段 | 记录名称、入睡时间、起床时间、持续时长（自动计算）、质量评分（优秀/良好/一般/较差）、备注、图片、AI 截图数据 |
| 子实体 | `SleepPhoto`（照片数据，一对多级联） |
| 操作类型 | 新增、查看（按年月筛选）、编辑、单条删除、批量删除、收藏切换 |
| 汇总接口 | 指定日期范围内的平均睡眠时长、质量分布统计 |

---

### 体重记录

记录体重变化趋势，提供可视化图表展示。

| 项目 | 说明 |
|------|------|
| 数据字段 | 体重（kg）、记录日期、备注 |
| 操作类型 | 新增、查看、编辑、单条删除、批量删除、收藏切换 |
| 特色功能 | 不涉及图片上传，列表页提供趋势图查看 |
| 汇总接口 | 指定日期范围内的体重均值、变化趋势统计 |

---

### 情绪记录

记录每日心情状态，追踪情绪变化模式。

| 项目 | 说明 |
|------|------|
| 数据字段 | 情绪（开心/平静/焦虑/悲伤/愤怒/疲惫/兴奋/其他 八种）、记录时间、备注、图片 |
| 子实体 | `MoodPhoto`（照片数据，一对多级联） |
| 操作类型 | 新增、查看（按日期筛选）、编辑、单条删除、批量删除、全部清空、收藏切换 |
| 汇总接口 | 指定日期范围内的情绪分布统计 |

---

### AI 健康分析

对用户指定时间段内五大类健康数据进行综合分析，生成评分与改进建议。

| 项目 | 说明 |
|------|------|
| 数据实体 | `HealthAnalysisRecord` — 分析内容（LONGTEXT）、健康等级、起止日期、收藏状态 |
| 操作类型 | 生成分析、保存、查看记录列表、收藏、删除、批量删除、编辑 |
| 前端展示 | Analysis.vue 页面，展示健康评分、各维度得分雷达图、详细分析文本和建议 |

```mermaid
flowchart LR
    A[用户信息] --> E[构建 Prompt]
    B[饮食汇总] --> E
    C[运动汇总] --> E
    D[睡眠/体重/情绪汇总] --> E
    E --> F[DeepSeek V4 Pro API]
    F --> G[解析 JSON 结果]
    G --> H[健康等级 + 各维度评分 + 建议]
```

---

### AI 小助手

多轮对话式健康咨询助手，支持图片理解和个性化角色配置。

| 项目 | 说明 |
|------|------|
| 对话模型 | Kimi K2.6（纯文本）/ Kimi K2.6 视觉版（含图片） |
| 上下文构建 | 包含用户信息、生活习惯、近期健康数据 |
| 历史存储 | 对话历史持久化到 `AiChatHistory` 表 |
| 可自定义配置 | AI 助手名称（默认"小健"）、头像类型（内置角色/自定义上传）、性格设定 |
| 前端组件 | AiAssistant.vue — 浮动聊天窗口，支持切换历史会话、发送图片、流式对话展示 |

```mermaid
flowchart LR
    A[用户输入] --> B{含图片?}
    B -->|否| C[Kimi K2.6]
    B -->|是| D[Kimi K2.6 视觉版]
    C --> E[AI 响应]
    D --> E
    E --> F[持久化到 AiChatHistory]
    E --> G[前端流式展示]
```

---

### 定时报告推送

系统自动为所有注册用户定期生成健康报告并通过通知推送。

| 任务 | 执行时间 | 通知类型 | 覆盖周期 |
|------|----------|----------|----------|
| 日报 | 每日 09:50 | daily | 前一天 |
| 周报 | 每周一 10:00 | weekly | 上一周（周一到周日） |
| 月报 | 每月 1 日 10:00 | monthly | 上个月（1 日到月末） |

```mermaid
flowchart TD
    S[Cron 触发] --> T[遍历所有用户]
    T --> A[调用 AI 健康分析]
    A --> B[保存分析记录]
    B --> C[创建通知 / 带 reportId]
    C --> D[用户登录看到通知提醒]
```

---

### 消息通知

系统内通知管理，支撑报告推送和 AI 助手等消息交互。

| 项目 | 说明 |
|------|------|
| 数据字段 | id、用户名、标题、内容（TEXT）、类型、关联报告 ID、是否已读、是否上锁、创建时间 |
| 通知类型 | `daily`（日报）、`weekly`（周报）、`monthly`（月报）、`report`（手动分析）、`system`（系统/AI 助手） |

```mermaid
stateDiagram-v2
    [*] --> 未读且上锁 : 创建通知
    未读且上锁 --> 已读且解锁 : 标记已读
    已读且解锁 --> 已读且上锁 : 手动上锁
    已读且上锁 --> 已读且解锁 : 手动解锁
    未读且上锁 --> [*] : 不可删除
    已读且解锁 --> [*] : 可删除
    已读且上锁 --> [*] : 不可删除
```

| 操作 | 接口 | 说明 |
|------|------|------|
| 获取通知列表 | `GET /api/v1/notifications?username=` | 按创建时间倒序 |
| 查询未读数 | `GET /api/v1/notifications/unread-count?username=` | Header 轮询（每 5 秒） |
| 标记已读 | `PUT /api/v1/notifications/{id}/read` | 同时自动解锁 |
| 全部已读 | `PUT /api/v1/notifications/read-all?username=` | 同时全部自动解锁 |
| 删除单条 | `DELETE /api/v1/notifications/{id}?username=` | 已上锁的返回 LOCKED 错误 |
| 一键删除 | `DELETE /api/v1/notifications/all?username=` | 仅删除未上锁的通知 |
| 上锁/解锁 | `PUT /api/v1/notifications/{id}/lock?locked=` | 已读后才可操作 |
| 创建通知 | `POST /api/v1/notifications` | 自动上锁 |

**前端交互**：

- Header 组件：铃铛图标显示未读角标（>99 显示 "99+"），点击展开下拉预览最近 5 条
- 通知页面（`/notifications`）：卡片式列表，每条通知左侧有类型图标
  - 点击通知 → 自动标记已读并解锁 → 弹出详情模态框，展示完整内容
  - 详情模态框底部提供上锁/解锁按钮，若关联 `reportId` 则显示"查看分析报告"链接
  - 未读通知的锁按钮禁用，hover 提示"未读通知自动上锁，请先标记已读"
  - 已上锁的通知删除按钮禁用，带黄色左边框标识

---

### 图片验证码

注册与登录时的安全校验，防止自动化攻击。

| 项目 | 说明 |
|------|------|
| 生成方式 | 随机字符 + 干扰线 |
| 验证机制 | Token 机制（ConcurrentHashMap 存储），支持 Session 和 Token 双模式 |
| 使用场景 | 注册和登录时需传入 captchaToken + captcha 文本进行校验 |

---

## 项目结构

```
aihealth-system/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/aihealth/
│       ├── Application.java          # 应用入口
│       ├── config/                   # 配置层（Security/JWT/Swagger/异常处理/Bean 装配）
│       ├── controller/               # REST 控制器（15 个）
│       ├── dto/                      # 数据传输对象
│       ├── entity/                   # JPA 实体（18 个）
│       ├── exception/                # 自定义异常
│       ├── repository/               # 数据仓库（15 个）
│       ├── scheduler/                # 定时任务（日报/周报/月报）
│       ├── service/                  # 服务接口
│       │   └── impl/                 # 服务实现（19 组）
│       └── util/                     # 工具类
│
├── frontend/                         # Vue 3 前端
│   ├── package.json / vite.config.js / index.html
│   └── src/
│       ├── main.js / App.vue
│       ├── components/common/        # 通用组件（Header/Sidebar/Layout/Login/Onboarding 等 12 个）
│       ├── components/modules/       # 业务模块组件（饮食/运动/睡眠/体重/情绪/AI 等 10 个）
│       ├── views/                    # 页面组件（12 个页面）
│       ├── router/                   # 路由配置
│       ├── stores/                   # Pinia 状态管理（health/user/theme）
│       ├── services/                 # Axios 封装 + 健康服务 + 用户服务
│       ├── utils/                    # API 路径 + 各模块 API 调用 + 工具函数
│       ├── styles/                   # 样式系统（主题/组件/布局/页面/动画）
│       ├── directives/               # 自定义指令（图片懒加载）
│       └── composables/              # 组合式函数（useHealth/useTheme）
│
└── database/
    └── aihealth.sql                  # 数据库参考脚本
```

---

## 快速开始

### 环境要求

| 工具 | 版本 |
|------|------|
| JDK | 21+ |
| Maven | 3.8+ |
| Node.js | 20+ |
| npm | 9+ |
| MySQL | 8.0+ |

### 步骤

| 步骤 | 操作 |
|------|------|
| 1. 创建数据库 | `CREATE DATABASE aihealth CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;` |
| 2. 克隆项目 | `git clone https://github.com/your-org/aihealth-system.git && cd aihealth-system` |
| 3. 配置密钥 | 编辑 `backend/src/main/resources/application.properties`，修改数据库用户名/密码和 `ai.api.key` |
| 4. 启动后端 | `cd backend && mvn clean install && mvn spring-boot:run` → `http://localhost:8080` |
| 5. 启动前端 | `cd frontend && npm install && npm run dev` → `http://localhost:5173`（`/api` 自动代理到 8080） |

> 数据库表结构由 JPA 的 `ddl-auto=update` 自动创建，也可参考 `database/aihealth.sql`。

### 关键配置

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/aihealth` | 数据库连接地址 |
| `spring.datasource.username` | `root` | 数据库用户名 |
| `spring.datasource.password` | `root` | 数据库密码 |
| `ai.api.key` | — | Sophnet API 密钥（**必填**） |
| `ai.api.url` | `https://www.sophnet.com/api/open-apis/v1` | AI API 地址 |
| `ai.analysis.model` | `DeepSeek-V4-Pro` | 健康分析模型 |
| `ai.assistant.model` | `Kimi-K2.6` | 助手对话模型 |
| `ai.vision.model` | `Kimi-K2.6` | 视觉识别模型 |
| `app.jwt.expiration` | `86400000` (24h) | JWT 过期时间 |
| `server.port` | `8080` | 服务端口 |
| `spring.servlet.multipart.max-file-size` | `50MB` | 文件上传大小限制 |

---

## API 总览

启动后端后访问 Swagger UI：`http://localhost:8080/swagger-ui.html`

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户 | POST | `/api/v1/users/register` | 注册 |
| 用户 | POST | `/api/v1/users/login` | 登录 |
| 用户 | GET | `/api/v1/users/info` | 获取个人信息 |
| 用户 | PUT | `/api/v1/users/update` | 更新信息 |
| 用户 | POST | `/api/v1/users/update-avatar` | 上传头像 |
| 用户 | POST | `/api/v1/users/change-password` | 修改密码 |
| 用户 | POST | `/api/v1/users/reset-password` | 重置密码 |
| 用户 | GET/POST | `/api/v1/users/filter-preferences` | 获取/保存筛选偏好 |
| 用户 | GET/POST | `/api/v1/users/ai-assistant-settings` | 获取/保存 AI 助手设置 |
| 验证码 | GET | `/api/v1/captcha/generate` | 生成验证码 |
| 饮食 | POST | `/api/v1/food-records` | 新增饮食记录 |
| 饮食 | GET | `/api/v1/food-records` | 查询饮食记录 |
| 饮食 | PUT | `/api/v1/food-records/{id}` | 编辑饮食记录 |
| 饮食 | DELETE | `/api/v1/food-records/{id}` | 删除饮食记录 |
| 饮食 | DELETE | `/api/v1/food-records/batch-delete` | 批量删除 |
| 饮食 | POST | `/api/v1/food-records/{id}/favorite` | 切换收藏 |
| 饮食 | GET | `/api/v1/food-record/summary` | 饮食汇总 |
| 运动 | POST | `/api/v1/workouts` | 新增运动记录 |
| 运动 | GET | `/api/v1/workouts` | 查询运动记录 |
| 运动 | PUT | `/api/v1/workouts/{id}` | 编辑运动记录 |
| 运动 | DELETE | `/api/v1/workouts/{id}` | 删除运动记录 |
| 运动 | DELETE | `/api/v1/workouts/batch-delete` | 批量删除 |
| 运动 | POST | `/api/v1/workouts/{id}/favorite` | 切换收藏 |
| 运动 | GET | `/api/v1/workout/summary` | 运动汇总 |
| 睡眠 | POST | `/api/v1/sleep-records` | 新增睡眠记录 |
| 睡眠 | GET | `/api/v1/sleep-records` | 查询睡眠记录 |
| 睡眠 | PUT | `/api/v1/sleep-records/{id}` | 编辑睡眠记录 |
| 睡眠 | DELETE | `/api/v1/sleep-records/{id}` | 删除睡眠记录 |
| 睡眠 | DELETE | `/api/v1/sleep-records/batch-delete` | 批量删除 |
| 睡眠 | POST | `/api/v1/sleep-records/{id}/favorite` | 切换收藏 |
| 睡眠 | GET | `/api/v1/sleep-record/summary` | 睡眠汇总 |
| 体重 | POST | `/api/v1/weight-records` | 新增体重记录 |
| 体重 | GET | `/api/v1/weight-records` | 查询体重记录 |
| 体重 | PUT | `/api/v1/weight-records` | 编辑体重记录 |
| 体重 | DELETE | `/api/v1/weight-records/{id}` | 删除体重记录 |
| 体重 | DELETE | `/api/v1/weight-records/batch-delete` | 批量删除 |
| 体重 | POST | `/api/v1/weight-records/{id}/favorite` | 切换收藏 |
| 体重 | GET | `/api/v1/weight/summary` | 体重汇总 |
| 情绪 | POST | `/api/v1/mood-records` | 新增情绪记录 |
| 情绪 | GET | `/api/v1/mood-records` | 查询情绪记录 |
| 情绪 | PUT | `/api/v1/mood-records` | 编辑情绪记录 |
| 情绪 | DELETE | `/api/v1/mood-records/{id}` | 删除情绪记录 |
| 情绪 | DELETE | `/api/v1/mood-records/batch-delete` | 批量删除 |
| 情绪 | POST | `/api/v1/mood-records/{id}/favorite` | 切换收藏 |
| 情绪 | GET | `/api/v1/mood/summary` | 情绪汇总 |
| AI 分析 | POST | `/api/v1/ai-analysis/generate` | 生成健康分析 |
| AI 分析 | POST | `/api/v1/ai-analysis/save` | 保存分析报告 |
| AI 分析 | GET | `/api/v1/ai-analysis` | 获取分析记录 |
| AI 分析 | DELETE | `/api/v1/ai-analysis/{id}` | 删除分析记录 |
| AI 分析 | POST | `/api/v1/ai-analysis/{id}/favorite` | 切换收藏 |
| AI 助手 | POST | `/api/v1/ai-assistant/chat` | AI 对话 |
| AI 助手 | GET | `/api/v1/ai-assistant/history/{username}` | 历史列表 |
| AI 助手 | GET | `/api/v1/ai-assistant/history/{username}/{sessionId}` | 会话详情 |
| 通知 | GET | `/api/v1/notifications?username=` | 通知列表 |
| 通知 | GET | `/api/v1/notifications/unread-count` | 未读数 |
| 通知 | PUT | `/api/v1/notifications/{id}/read` | 标记已读 |
| 通知 | PUT | `/api/v1/notifications/read-all` | 全部已读 |
| 通知 | DELETE | `/api/v1/notifications/{id}` | 删除通知 |
| 通知 | DELETE | `/api/v1/notifications/all` | 一键删除 |
| 通知 | PUT | `/api/v1/notifications/{id}/lock` | 上锁/解锁 |
| 通知 | POST | `/api/v1/notifications` | 创建通知 |

> 大部分 API 需在请求头携带 `Authorization: Bearer <token>`。
