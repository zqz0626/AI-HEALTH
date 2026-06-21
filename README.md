# AI-Health 智能健康追踪系统

AI 驱动的全维度个人健康管理平台，支持记录饮食、运动、睡眠、情绪和体重五大类健康数据，通过 AI 双引擎提供智能健康分析与个性化对话助手。

---

## 技术栈

**后端**: Java 21, Spring Boot 3.2.0, Spring Security, Spring Data JPA, MySQL 8.0+, JWT, Ehcache, SpringDoc OpenAPI

**前端**: Vue 3 (Composition API), Vite 8, Vue Router 5, Pinia 3, Element Plus 2, ECharts 6, Axios

**AI 引擎**: Sophnet API — DeepSeek V4 Pro (健康分析) + Kimi K2.6 (对话与多模态识别)

---

## 功能模块

### 用户系统

完整的账户生命周期管理，支撑所有业务模块的个性化体验。

| 功能 | 说明 |
|------|------|
| 注册/登录 | 验证码保护，注册即返回 JWT 令牌 |
| 个人资料 | 头像、性别、身高、体重、体脂率、城市、生日、简介、QQ、手机号、目标等 20+ 字段 |
| 密码管理 | 修改密码、忘记密码（密保问题验证重置） |
| 安全设置 | 密保问题绑定与验证 |
| 筛选偏好 | JSON 格式持久化用户的筛选条件 |
| 账户删除 | 注销账户（级联清理所有关联数据） |
| 个性相册 | 多张照片上传展示个人风采 |

---

### 饮食记录

记录每日三餐及加餐，支持 AI 图像识别与营养估算。

**数据字段**：餐别（早餐/午餐/晚餐/加餐）、记录时间、卡路里、碳水化合物/蛋白质/脂肪（g）、备注、图片、AI 截图数据

**操作**：新增 / 查看（按日期筛选）/ 编辑 / 单条删除 / 批量删除 / 全部清空 / 收藏切换

**子实体**：
- `FoodItem` — 食物名称 + 份数，一对多级联
- `FoodPhoto` — 照片数据 + 文件名 + 类型，一对多级联

**汇总接口**：返回指定日期范围内的总热量、总碳水/蛋白/脂肪等营养汇总。

**AI 集成**：支持上传食物图片，AI 自动识别食物种类并估算营养成分。

---

### 运动记录

记录日常运动锻炼，支持多项运动组合。

**数据字段**：记录名称、记录时间、总消耗卡路里（自动累算）、备注、图片、AI 截图数据

**子实体**：
- `WorkoutItem` — 运动类型、计量（如 30分钟/5公里）、消耗卡路里，一对多级联
- `WorkoutPhoto` — 照片数据，一对多级联

**操作**：新增 / 查看（按年月筛选）/ 编辑 / 单条删除 / 批量删除 / 收藏切换

**汇总接口**：指定日期范围内的运动总消耗、运动项统计。

---

### 睡眠记录

记录每日睡眠情况，追踪睡眠质量变化。

**数据字段**：记录名称、入睡时间、起床时间、持续时长（自动计算）、质量评分（优秀/良好/一般/较差）、备注、图片、AI 截图数据

**子实体**：`SleepPhoto` — 照片数据，一对多级联

**操作**：新增 / 查看（按年月筛选）/ 编辑 / 单条删除 / 批量删除 / 收藏切换

**汇总接口**：指定日期范围内的平均睡眠时长、质量分布统计。

---

### 体重记录

记录体重变化趋势，提供可视化图表（区别于其他模块的特色功能）。

**数据字段**：体重（kg）、记录日期、备注

**操作**：新增 / 查看 / 编辑 / 单条删除 / 批量删除 / 收藏切换

> 体重模块不涉及图片上传，但列表页提供趋势图查看功能。

**汇总接口**：指定日期范围内的体重均值、变化趋势统计。

---

### 情绪记录

记录每日心情状态，追踪情绪变化模式。

**数据字段**：情绪（开心/平静/焦虑/悲伤/愤怒/疲惫/兴奋/其他 八种）、记录时间、备注、图片

**子实体**：`MoodPhoto` — 照片数据，一对多级联

**操作**：新增 / 查看（按日期筛选）/ 编辑 / 单条删除 / 批量删除 / 全部清空 / 收藏切换

**汇总接口**：指定日期范围内的情绪分布统计。

---

### AI 健康分析

对用户指定时间段内五大类健康数据进行综合分析，生成评分与改进建议。

**数据实体**：`HealthAnalysisRecord` — 分析内容（LONGTEXT）、健康等级、起止日期、收藏状态

**分析流程**：
1. 获取用户基础信息（身高/体重/年龄等）
2. 收集日期范围内饮食、运动、睡眠、体重、情绪五大类汇总数据
3. 构建综合 Prompt 调用 DeepSeek V4 Pro
4. 返回结构化分析结果（健康等级 + 各维度评分 + 建议）

**操作**：生成分析 / 保存 / 查看记录列表 / 收藏 / 删除 / 批量删除 / 编辑

**前端页面**（Analysis.vue）展示健康评分、各维度得分雷达图、详细分析文本和建议。

---

### AI 小助手

多轮对话式健康咨询助手，支持图片理解和个性化配置。

**核心技术**：
- 对话模型：Kimi K2.6（纯文本）/ Kimi K2.6 视觉版（含图片）
- 对话上下文包含用户信息、生活习惯、近期健康数据
- 对话历史持久化存储

**可自定义配置**：
- AI 助手名称（默认"小健"）
- 头像类型（内置角色头像 / 自定义上传）
- 性格设定（影响回复风格）

**API**：
- 对话（文本 + 多图片多模态）
- 对话历史列表查询与会话详情
- 会话删除与标题修改

**前端组件**（AiAssistant.vue）：浮动聊天窗口，支持切换历史会话、发送图片、流式对话展示。

---

### 定时报告推送

系统自动为所有注册用户定期生成健康报告并通过通知推送。

| 任务 | 执行时间 | 报告类型 | 覆盖周期 |
|------|----------|----------|----------|
| 日报 | 每日 09:50 | daily | 前一天 |
| 周报 | 每周一 10:00 | weekly | 上一周 |
| 月报 | 每月 1 日 10:00 | monthly | 上个月 |

**流程**：遍历所有用户 → AI 分析 → 保存分析记录 → 创建系统通知 → 用户登录后看到"您的日报/周报/月报已生成"。

---

### 消息通知

系统内通知管理，支撑报告推送和其他消息交互。

**数据字段**：标题、内容（TEXT）、类型（daily/weekly/monthly/system）、关联报告 ID、已读状态、上锁保护、创建时间

**操作**：通知列表 / 未读数查询 / 标记已读（单条/全部）/ 删除（上锁的保护不可删）/ 上锁切换 / 创建通知

**前端集成**：Header 组件显示未读角标，下拉预览最近通知，点击跳转通知中心或分析页面。

---

### 图片验证码

注册与登录时的安全校验，防止自动化攻击。

- 随机字符 + 干扰线生成
- Token 机制验证（`ConcurrentHashMap` 存储）
- 支持 Session 和 Token 双模式
- 注册/登录时需传入验证码 token + 验证码文本

---

## 项目结构

```
aihealth-system/
├── backend/                  # Spring Boot 后端
│   ├── pom.xml
│   ├── src/main/java/com/aihealth/
│   │   ├── Application.java           # 入口
│   │   ├── config/                    # 配置（Security/JWT/OpenAPI/异常处理）
│   │   ├── controller/                # REST 控制器（15 个）
│   │   ├── dto/                       # 数据传输对象
│   │   ├── entity/                    # JPA 实体（18 个）
│   │   ├── exception/                 # 自定义异常
│   │   ├── repository/                # 数据仓库（15 个）
│   │   ├── scheduler/                 # 定时任务（日报/周报/月报）
│   │   ├── service/                   # 服务接口 + 实现（19 组）
│   │   └── util/                      # 工具类
│   └── src/main/resources/
│       ├── application.properties     # 应用配置
│       └── logback-spring.xml         # 日志配置
│
├── frontend/                 # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js / App.vue
│       ├── components/       # 通用组件 + 业务模块组件
│       ├── views/            # 页面（12 个）
│       ├── router/           # 路由
│       ├── stores/           # Pinia 状态管理
│       ├── services/         # Axios 封装
│       ├── utils/            # API 调用工具
│       ├── styles/           # 样式系统（主题/组件/布局/页面）
│       └── directives/       # 自定义指令
│
└── database/
    └── aihealth.sql          # 数据库参考脚本
```

---

## 快速开始

### 环境要求

JDK 21+, Maven 3.8+, Node.js 20+, npm 9+, MySQL 8.0+

### 步骤

```sql
-- 1. 创建数据库
CREATE DATABASE aihealth CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

```bash
# 2. 克隆项目
git clone https://github.com/your-org/aihealth-system.git
cd aihealth-system

# 3. 配置数据库与 AI 密钥
# 编辑 backend/src/main/resources/application.properties
# 修改 spring.datasource.username/password 和 ai.api.key

# 4. 启动后端
cd backend
mvn clean install
mvn spring-boot:run
# → http://localhost:8080

# 5. 启动前端（新终端）
cd frontend
npm install
npm run dev
# → http://localhost:5173（/api 自动代理到 8080）
```

### 关键配置

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/aihealth` | 数据库连接 |
| `spring.datasource.username` | `root` | 数据库用户名 |
| `spring.datasource.password` | `root` | 数据库密码 |
| `ai.api.key` | — | Sophnet API 密钥（必填） |
| `ai.api.url` | `https://www.sophnet.com/api/open-apis/v1` | AI API 地址 |
| `ai.analysis.model` | `DeepSeek-V4-Pro` | 健康分析模型 |
| `ai.assistant.model` | `Kimi-K2.6` | 助手对话模型 |
| `ai.vision.model` | `Kimi-K2.6` | 视觉识别模型 |
| `app.jwt.expiration` | `86400000` (24h) | JWT 过期时间 |
| `server.port` | `8080` | 服务端口 |

---

## API 总览

启动后端后可访问 Swagger UI：`http://localhost:8080/swagger-ui.html`

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户 | POST | `/api/v1/users/register` | 注册 |
| 用户 | POST | `/api/v1/users/login` | 登录 |
| 用户 | GET | `/api/v1/users/info` | 获取个人信息 |
| 用户 | PUT | `/api/v1/users/update` | 更新信息 |
| 用户 | POST | `/api/v1/users/update-avatar` | 上传头像 |
| 用户 | POST | `/api/v1/users/change-password` | 修改密码 |
| 用户 | POST | `/api/v1/users/reset-password` | 重置密码 |
| 验证码 | GET | `/api/v1/captcha/generate` | 生成验证码 |
| 饮食 | POST/GET | `/api/v1/food-records` | 新增/查询饮食记录 |
| 饮食 | GET | `/api/v1/food-record/summary` | 饮食汇总 |
| 运动 | POST/GET | `/api/v1/workouts` | 新增/查询运动记录 |
| 运动 | GET | `/api/v1/workout/summary` | 运动汇总 |
| 睡眠 | POST/GET | `/api/v1/sleep-records` | 新增/查询睡眠记录 |
| 睡眠 | GET | `/api/v1/sleep-record/summary` | 睡眠汇总 |
| 体重 | POST/GET | `/api/v1/weight-records` | 新增/查询体重记录 |
| 体重 | GET | `/api/v1/weight/summary` | 体重汇总 |
| 情绪 | POST/GET | `/api/v1/mood-records` | 新增/查询情绪记录 |
| 情绪 | GET | `/api/v1/mood/summary` | 情绪汇总 |
| AI 分析 | POST | `/api/v1/ai-analysis/generate` | 生成健康分析 |
| AI 分析 | POST | `/api/v1/ai-analysis/save` | 保存分析报告 |
| AI 助手 | POST | `/api/v1/ai-assistant/chat` | AI 对话 |
| 通知 | GET | `/api/v1/notifications` | 通知列表 |
| 通知 | GET | `/api/v1/notifications/unread-count` | 未读数 |
| 报告 | GET | `/api/v1/report-html/generate` | HTML 报告 |

> 大部分 API 需在请求头携带 `Authorization: Bearer <token>`。

---

## 开发命令

**后端**

```bash
mvn clean compile              # 编译
mvn test                       # 测试
mvn clean package -DskipTests  # 打包
java -jar target/backend-0.0.1-SNAPSHOT.jar  # 运行
```

**前端**

```bash
npm run dev                    # 开发模式（热重载）
npm run build                  # 生产构建
npm run test                   # 单元测试
npm run test:e2e               # E2E 测试
```
