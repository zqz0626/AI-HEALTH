# AI-HEALTH 后端项目

## 项目简介

AI-HEALTH 后端服务是一个基于 Spring Boot 的健康管理系统后端，提供用户管理、健康记录（饮食、情绪、睡眠、体重、运动）等功能的 API 接口。

## 技术栈

- **后端框架**：Spring Boot 3.x
- **持久层**：Spring Data JPA
- **数据库**：MySQL
- **认证**：JWT (JSON Web Token)
- **安全框架**：Spring Security
- **API 文档**：Swagger
- **构建工具**：Maven
- **测试框架**：JUnit 5 + Mockito

## 项目结构

### 后端项目结构详解

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/aihealth/            # 主代码目录
│   │   │   ├── config/                    # 配置类
│   │   │   │   ├── AppConfig.java        # 应用配置
│   │   │   │   ├── GlobalExceptionHandler.java  # 全局异常处理器
│   │   │   │   ├── JwtFilter.java        # JWT过滤器
│   │   │   │   ├── JwtUtil.java          # JWT工具类
│   │   │   │   ├── SecurityConfig.java   # 安全配置
│   │   │   │   ├── SwaggerConfig.java    # Swagger配置
│   │   │   │   └── UtilConfig.java       # 工具配置
│   │   │   ├── controller/                # 控制器
│   │   │   │   ├── CaptchaController.java  # 验证码控制器
│   │   │   │   ├── FoodRecordController.java  # 饮食记录控制器
│   │   │   │   ├── FoodRecordSummaryController.java  # 饮食记录统计控制器
│   │   │   │   ├── MoodRecordController.java  # 情绪记录控制器
│   │   │   │   ├── MoodRecordSummaryController.java  # 情绪记录统计控制器
│   │   │   │   ├── SleepRecordController.java  # 睡眠记录控制器
│   │   │   │   ├── SleepRecordSummaryController.java  # 睡眠记录统计控制器
│   │   │   │   ├── UserController.java   # 用户控制器
│   │   │   │   ├── WeightRecordController.java  # 体重记录控制器
│   │   │   │   ├── WeightRecordSummaryController.java  # 体重记录统计控制器
│   │   │   │   ├── WorkoutController.java  # 运动记录控制器
│   │   │   │   └── WorkoutSummaryController.java  # 运动记录统计控制器
│   │   │   ├── dto/                       # 数据传输对象
│   │   │   │   ├── ChangePasswordRequest.java  # 修改密码请求
│   │   │   │   ├── SecurityQuestionRequest.java  # 安全问题请求
│   │   │   │   ├── UserLoginRequest.java  # 用户登录请求
│   │   │   │   ├── UserRegisterRequest.java  # 用户注册请求
│   │   │   │   └── UserResponse.java      # 用户响应
│   │   │   ├── entity/                    # 实体类
│   │   │   │   ├── FoodItem.java          # 食物项
│   │   │   │   ├── FoodPhoto.java         # 食物照片
│   │   │   │   ├── FoodRecord.java       # 饮食记录
│   │   │   │   ├── MoodPhoto.java        # 情绪照片
│   │   │   │   ├── MoodRecord.java        # 情绪记录
│   │   │   │   ├── SleepPhoto.java        # 睡眠照片
│   │   │   │   ├── SleepRecord.java       # 睡眠记录
│   │   │   │   ├── User.java              # 用户
│   │   │   │   ├── UserAvatar.java        # 用户头像
│   │   │   │   ├── UserPhoto.java         # 用户照片
│   │   │   │   ├── WeightRecord.java      # 体重记录
│   │   │   │   ├── Workout.java           # 运动记录
│   │   │   │   ├── WorkoutItem.java       # 运动项
│   │   │   │   └── WorkoutPhoto.java      # 运动照片
│   │   │   ├── exception/                 # 异常类
│   │   │   │   ├── AuthException.java    # 认证异常
│   │   │   │   ├── BaseException.java     # 基础异常
│   │   │   │   ├── FileException.java    # 文件异常
│   │   │   │   └── UserException.java    # 用户异常
│   │   │   ├── repository/                # 数据访问层
│   │   │   │   ├── FoodPhotoRepository.java  # 食物照片仓库
│   │   │   │   ├── FoodRecordRepository.java  # 饮食记录仓库
│   │   │   │   ├── MoodPhotoRepository.java  # 情绪照片仓库
│   │   │   │   ├── MoodRecordRepository.java  # 情绪记录仓库
│   │   │   │   ├── SleepRecordRepository.java  # 睡眠记录仓库
│   │   │   │   ├── UserPhotoRepository.java  # 用户照片仓库
│   │   │   │   ├── UserRepository.java      # 用户仓库
│   │   │   │   ├── WeightRecordRepository.java  # 体重记录仓库
│   │   │   │   ├── WorkoutItemRepository.java  # 运动项仓库
│   │   │   │   ├── WorkoutPhotoRepository.java  # 运动照片仓库
│   │   │   │   └── WorkoutRepository.java     # 运动记录仓库
│   │   │   ├── service/                   # 业务逻辑层
│   │   │   │   ├── FoodRecordService.java  # 饮食记录服务
│   │   │   │   ├── FoodRecordSummaryService.java  # 饮食记录统计服务
│   │   │   │   ├── MoodRecordService.java  # 情绪记录服务
│   │   │   │   ├── MoodRecordSummaryService.java  # 情绪记录统计服务
│   │   │   │   ├── SleepRecordService.java  # 睡眠记录服务
│   │   │   │   ├── SleepRecordSummaryService.java  # 睡眠记录统计服务
│   │   │   │   ├── UserService.java        # 用户服务
│   │   │   │   ├── WeightRecordService.java  # 体重记录服务
│   │   │   │   ├── WeightRecordSummaryService.java  # 体重记录统计服务
│   │   │   │   ├── WorkoutService.java     # 运动记录服务
│   │   │   │   ├── WorkoutSummaryService.java  # 运动记录统计服务
│   │   │   │   └── impl/                  # 服务实现
│   │   │   ├── util/                      # 工具类
│   │   │   │   ├── PhotoConverter.java    # 照片转换工具
│   │   │   │   └── ResponseBuilder.java   # 响应构建器
│   │   │   └── Application.java           # 应用入口
│   │   └── resources/                     # 资源文件
│   │       ├── static/                     # 静态资源
│   │       └── application.properties     # 应用配置文件
│   └── test/                              # 测试目录
│       └── java/com/aihealth/             # 测试代码
├── pom.xml                               # Maven配置文件
└── README.md                             # 项目说明文件
```

### 目录结构说明

- **config/**: 包含应用的配置类，如安全配置、JWT配置、异常处理等
- **controller/**: 包含所有控制器类，处理HTTP请求和响应
- **dto/**: 包含数据传输对象，用于在不同层之间传递数据
- **entity/**: 包含实体类，映射数据库表结构
- **exception/**: 包含自定义异常类，用于处理业务异常
- **repository/**: 包含数据访问层接口，处理数据库操作
- **service/**: 包含业务逻辑层接口和实现，实现核心业务逻辑
- **util/**: 包含工具类，提供通用功能
- **resources/**: 包含配置文件和静态资源
- **test/**: 包含测试代码

### 核心文件说明

- **Application.java**: 应用的主入口类，负责启动Spring Boot应用
- **application.properties**: 应用的配置文件，包含数据库连接、服务器设置等配置
- **pom.xml**: Maven项目配置文件，管理依赖和构建配置

## 核心类说明

### 1. 应用入口类

#### Application.java

- **功能**：应用的主入口类，负责启动 Spring Boot 应用
- **主要组件**：
  - `main()` 方法：启动应用
  - `WebConfig` 内部类：配置静态资源访问路径，用于访问上传的文件
- **使用场景**：应用启动时自动加载

### 2. 配置类

#### AppConfig.java

- **功能**：应用配置类，读取 application.properties 中的配置
- **主要配置项**：
  - `PasswordConfig`：密码相关配置（最小长度、正则表达式）
  - `JwtConfig`：JWT 相关配置（过期时间）
  - `CaptchaConfig`：验证码相关配置（宽度、高度、长度等）
  - `UserConfig`：用户相关配置（默认密码、默认邮箱后缀）
  - `DateConfig`：日期格式配置
  - `ImageConfig`：图片相关配置（Base64 前缀）
- **使用场景**：在整个应用中提供统一的配置管理

#### JwtUtil.java

- **功能**：JWT 工具类，用于生成和验证 JWT 令牌
- **主要方法**：
  - `generateToken()`：生成 JWT 令牌
  - `extractUsername()`：从令牌中提取用户名
  - `validateToken()`：验证令牌是否有效
- **使用场景**：用户登录、API 认证

#### GlobalExceptionHandler.java

- **功能**：全局异常处理器，统一处理应用中的异常
- **使用场景**：捕获并处理应用中的各种异常，返回统一的错误响应格式

#### SecurityConfig.java

- **功能**：安全配置类，配置 Spring Security
- **使用场景**：配置应用的安全策略，包括 CORS 配置、CSRF 保护、请求授权规则等

#### SwaggerConfig.java

- **功能**：Swagger 配置类，配置 API 文档
- **使用场景**：配置 Swagger UI，生成 API 文档

### 3. 控制器类

#### UserController.java

- **功能**：用户控制器，处理用户相关的请求
- **主要方法**：
  - `register()`：用户注册
  - `login()`：用户登录
  - `getUserInfo()`：获取用户信息
  - `updateUserInfo()`：更新用户信息
  - `updateAvatar()`：更新用户头像
  - `changePassword()`：修改密码
  - `deleteAccount()`：删除用户账户
  - `getSecurityQuestion()`：获取安全问题
  - `resetPassword()`：重置密码
  - `setSecurityQuestion()`：设置安全问题
  - `saveFilterPreferences()`：保存过滤偏好
  - `getFilterPreferences()`：获取过滤偏好
  - `updatePhotos()`：更新用户照片
- **使用场景**：处理用户相关的 API 请求

#### FoodRecordController.java

- **功能**：饮食记录控制器，处理饮食记录相关请求
- **使用场景**：提供饮食记录的增删改查功能，以及收藏和批量删除功能

#### MoodRecordController.java

- **功能**：情绪记录控制器，处理情绪记录相关请求
- **使用场景**：提供情绪记录的增删改查功能，以及收藏和批量删除功能

#### SleepRecordController.java

- **功能**：睡眠记录控制器，处理睡眠记录相关请求
- **使用场景**：提供睡眠记录的增删改查功能，以及收藏和批量删除功能

#### WeightRecordController.java

- **功能**：体重记录控制器，处理体重记录相关请求
- **使用场景**：提供体重记录的增删改查功能，以及收藏和批量删除功能

#### WorkoutController.java

- **功能**：运动记录控制器，处理运动记录相关请求
- **使用场景**：提供运动记录的增删改查功能，以及收藏和批量删除功能

#### CaptchaController.java

- **功能**：验证码控制器，生成验证码图片
- **使用场景**：提供验证码生成功能，用于用户登录和注册时的验证

### 4. 服务类

#### UserService.java

- **功能**：用户服务接口，定义用户相关的业务逻辑方法
- **主要方法**：
  - `register()`：用户注册
  - `login()`：用户登录
  - `getUserInfo()`：获取用户信息
  - `getUserInfoById()`：根据 ID 获取用户信息
  - `updateUser()`：更新用户信息
  - `changePassword()`：修改密码
  - `deleteAccount()`：删除用户账户
  - `saveFilterPreferences()`：保存过滤偏好
  - `getFilterPreferences()`：获取过滤偏好
- **使用场景**：实现用户相关的业务逻辑

#### FoodRecordService.java

- **功能**：饮食记录服务接口，定义饮食记录相关的业务逻辑方法
- **使用场景**：实现饮食记录相关的业务逻辑

#### MoodRecordService.java

- **功能**：情绪记录服务接口，定义情绪记录相关的业务逻辑方法
- **使用场景**：实现情绪记录相关的业务逻辑

#### SleepRecordService.java

- **功能**：睡眠记录服务接口，定义睡眠记录相关的业务逻辑方法
- **使用场景**：实现睡眠记录相关的业务逻辑

#### WeightRecordService.java

- **功能**：体重记录服务接口，定义体重记录相关的业务逻辑方法
- **使用场景**：实现体重记录相关的业务逻辑

#### WorkoutService.java

- **功能**：运动记录服务接口，定义运动记录相关的业务逻辑方法
- **使用场景**：实现运动记录相关的业务逻辑

### 5. 实体类

#### User.java

- **功能**：用户实体，表示系统用户
- **主要字段**：
  - `id`：用户 ID
  - `username`：用户名
  - `password`：密码（加密存储）
  - `email`：邮箱
  - `title`：头衔
  - `gender`：性别
  - `height`：身高
  - `weight`：体重
  - `bodyFatPercentage`：体脂率
  - `lifestyle`：生活方式
  - `city`：城市
  - `birthDate`：出生日期
  - `bio`：个人简介
  - `phoneNumber`：电话号码
  - `qq`：QQ号
  - `goal`：目标
  - `registrationDate`：注册日期
  - `filterPreferences`：过滤偏好
  - `securityQuestion`：密保问题
  - `securityAnswer`：密保答案（加密存储）
- **使用场景**：存储用户信息

#### FoodRecord.java

- **功能**：饮食记录实体，表示饮食记录
- **主要字段**：
  - `id`：记录 ID
  - `username`：用户名
  - `mealType`：餐类型
  - `recordTime`：记录时间
  - `calories`：卡路里
  - `notes`：备注
  - `favorited`：是否收藏
- **使用场景**：存储饮食记录信息

#### MoodRecord.java

- **功能**：情绪记录实体，表示情绪记录
- **主要字段**：
  - `id`：记录 ID
  - `username`：用户名
  - `user_id`：用户 ID
  - `mood`：情绪状态
  - `recordTime`：记录时间
  - `notes`：备注
  - `favorited`：是否收藏
- **使用场景**：存储情绪记录信息

#### SleepRecord.java

- **功能**：睡眠记录实体，表示睡眠记录
- **主要字段**：
  - `id`：记录 ID
  - `recordName`：记录名称
  - `sleepTime`：入睡时间
  - `wakeTime`：醒来时间
  - `duration`：睡眠时长
  - `sleepQuality`：睡眠质量
  - `notes`：备注
  - `username`：用户名
  - `favorited`：是否收藏
- **使用场景**：存储睡眠记录信息

#### WeightRecord.java

- **功能**：体重记录实体，表示体重记录
- **主要字段**：
  - `id`：记录 ID
  - `username`：用户名
  - `weight`：体重
  - `recordDate`：记录日期
  - `notes`：备注
  - `favorited`：是否收藏
  - `user_id`：用户 ID
- **使用场景**：存储体重记录信息

#### Workout.java

- **功能**：运动记录实体，表示运动记录
- **主要字段**：
  - `id`：记录 ID
  - `username`：用户名
  - `recordName`：记录名称
  - `recordTime`：记录时间
  - `caloriesBurned`：消耗的卡路里
  - `notes`：备注
  - `favorited`：是否收藏
- **使用场景**：存储运动记录信息

### 6. 数据传输对象 (DTO)

#### UserRegisterRequest.java

- **功能**：用户注册请求对象
- **主要字段**：
  - `username`：用户名
  - `password`：密码
  - `email`：邮箱
  - `captcha`：验证码
- **使用场景**：封装用户注册请求的参数

#### UserLoginRequest.java

- **功能**：用户登录请求对象
- **主要字段**：
  - `username`：用户名
  - `password`：密码
  - `captcha`：验证码
- **使用场景**：封装用户登录请求的参数

#### UserResponse.java

- **功能**：用户响应对象
- **主要字段**：
  - `id`：用户 ID
  - `username`：用户名
  - `email`：邮箱
  - `title`：头衔
  - `gender`：性别
  - `height`：身高
  - `weight`：体重
  - `bodyFatPercentage`：体脂率
  - `lifestyle`：生活方式
  - `city`：城市
  - `birthDate`：出生日期
  - `bio`：个人简介
  - `phoneNumber`：电话号码
  - `qq`：QQ号
  - `goal`：目标
  - `analysisNotes`：分析备注
  - `registrationDate`：注册日期
  - `filterPreferences`：过滤偏好
  - `avatar`：头像信息
  - `photos`：个人照片
  - `token`：JWT 令牌
- **使用场景**：封装用户相关的响应数据

#### ChangePasswordRequest.java

- **功能**：修改密码请求对象
- **主要字段**：
  - `username`：用户名
  - `oldPassword`：旧密码
  - `newPassword`：新密码
- **使用场景**：封装修改密码请求的参数

#### SecurityQuestionRequest.java

- **功能**：安全问题请求对象
- **主要字段**：
  - `username`：用户名
  - `password`：密码
  - `securityQuestion`：安全问题
  - `securityAnswer`：安全答案
- **使用场景**：封装设置安全问题请求的参数

### 7. 异常类

#### BaseException.java

- **功能**：基础异常类，所有自定义异常的基类
- **使用场景**：提供统一的异常处理机制

#### UserException.java

- **功能**：用户相关异常
- **使用场景**：表示用户相关的异常，如用户不存在、用户名已存在等

#### AuthException.java

- **功能**：认证相关异常
- **使用场景**：表示认证相关的异常，如登录失败、令牌无效等

#### FileException.java

- **功能**：文件相关异常
- **使用场景**：表示文件相关的异常，如文件上传失败、文件读取失败等

### 8. 工具类

#### PhotoConverter.java

- **功能**：照片转换工具，提供照片相关的转换功能
- **使用场景**：处理照片的 Base64 编码转换等

#### ResponseBuilder.java

- **功能**：响应构建器，构建统一的 API 响应格式
- **使用场景**：确保所有 API 响应的一致性

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

## 安装和运行

### 1. 克隆项目

```bash
git clone <项目地址>
cd AI-HEALTH/backend
```

### 2. 配置数据库

在 `src/main/resources/application.properties` 文件中配置数据库连接信息：

```properties
# 数据库连接配置
spring.datasource.url=jdbc:mysql://localhost:3306/aihealth?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password

# JPA配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# 服务器配置
server.port=8080
server.servlet.context-path=/

# JWT配置
jwt.secret=your_secret_key
jwt.expiration=86400

# 验证码配置
captcha.width=120
captcha.height=40
captcha.length=4

# 文件上传配置
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

### 3. 构建项目

```bash
mvn clean package
```

### 4. 运行项目

#### 方式一：使用 Java 命令运行

```bash
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

#### 方式二：使用 Maven 运行

```bash
mvn spring-boot:run
```

## API 文档

### Swagger API 文档

后端提供了 Swagger API 文档，可通过以下地址访问：

```
http://localhost:8080/swagger-ui.html
```

### 主要 API 端点

#### 用户管理

- `POST /api/v1/users/register` - 用户注册
- `POST /api/v1/users/login` - 用户登录
- `GET /api/v1/users/info` - 获取用户信息
- `PUT /api/v1/users/update` - 更新用户信息
- `POST /api/v1/users/update-avatar` - 更新用户头像
- `POST /api/v1/users/change-password` - 修改密码
- `DELETE /api/v1/users/delete` - 删除账号
- `GET /api/v1/users/security-question` - 获取密保问题
- `POST /api/v1/users/reset-password` - 重置密码
- `POST /api/v1/users/set-security-question` - 设置密保问题
- `POST /api/v1/users/save-filter-preferences` - 保存过滤偏好
- `GET /api/v1/users/filter-preferences` - 获取过滤偏好
- `POST /api/v1/users/update-photos` - 更新用户照片

#### 验证码

- `GET /api/v1/captcha` - 生成验证码

#### 饮食记录

- `POST /api/v1/food-records` - 添加饮食记录
- `GET /api/v1/food-records` - 获取饮食记录列表
- `PUT /api/v1/food-records` - 更新饮食记录
- `DELETE /api/v1/food-records` - 删除饮食记录
- `POST /api/v1/food-records/favorite` - 收藏/取消收藏饮食记录
- `DELETE /api/v1/food-records/batch` - 批量删除饮食记录
- `GET /api/v1/food-records/summary` - 获取饮食记录统计

#### 情绪记录

- `POST /api/v1/mood-records` - 添加情绪记录
- `GET /api/v1/mood-records` - 获取情绪记录列表
- `PUT /api/v1/mood-records` - 更新情绪记录
- `DELETE /api/v1/mood-records` - 删除情绪记录
- `POST /api/v1/mood-records/favorite` - 收藏/取消收藏情绪记录
- `DELETE /api/v1/mood-records/batch` - 批量删除情绪记录
- `GET /api/v1/mood-records/summary` - 获取情绪记录统计

#### 睡眠记录

- `POST /api/v1/sleep-records` - 添加睡眠记录
- `GET /api/v1/sleep-records` - 获取睡眠记录列表
- `PUT /api/v1/sleep-records` - 更新睡眠记录
- `DELETE /api/v1/sleep-records` - 删除睡眠记录
- `POST /api/v1/sleep-records/favorite` - 收藏/取消收藏睡眠记录
- `DELETE /api/v1/sleep-records/batch` - 批量删除睡眠记录
- `GET /api/v1/sleep-records/summary` - 获取睡眠记录统计

#### 体重记录

- `POST /api/v1/weight-records` - 添加体重记录
- `GET /api/v1/weight-records` - 获取体重记录列表
- `PUT /api/v1/weight-records` - 更新体重记录
- `DELETE /api/v1/weight-records` - 删除体重记录
- `POST /api/v1/weight-records/favorite` - 收藏/取消收藏体重记录
- `DELETE /api/v1/weight-records/batch` - 批量删除体重记录
- `GET /api/v1/weight-records/summary` - 获取体重记录统计

#### 运动记录

- `POST /api/v1/workouts` - 添加运动记录
- `GET /api/v1/workouts` - 获取运动记录列表
- `PUT /api/v1/workouts` - 更新运动记录
- `DELETE /api/v1/workouts` - 删除运动记录
- `POST /api/v1/workouts/favorite` - 收藏/取消收藏运动记录
- `DELETE /api/v1/workouts/batch` - 批量删除运动记录
- `GET /api/v1/workouts/summary` - 获取运动记录统计

#### AI 健康分析

- `POST /api/v1/ai-health-analysis/analyze` - 分析健康数据
- `GET /api/v1/ai-health-analysis/records` - 获取分析记录
- `POST /api/v1/ai-health-analysis/favorite` - 收藏/取消收藏分析记录

## 异常处理

项目使用自定义异常类来处理各种业务异常，主要包括：

- `BaseException` - 基础异常类
- `UserException` - 用户相关异常
- `AuthException` - 认证相关异常
- `FileException` - 文件相关异常

所有异常都会被 `GlobalExceptionHandler` 统一处理，返回标准化的错误响应格式：

```json
{
  "code": "ERROR_CODE",
  "message": "错误信息",
  "timestamp": "2026-04-05T12:00:00Z"
}
```

## 安全性

- **JWT 认证**：使用 JWT 进行身份验证，确保 API 安全
- **密码加密**：密码使用 BCrypt 加密存储
- **验证码功能**：防止暴力破解和恶意注册
- **密保问题**：提供密码重置功能
- **CORS 配置**：支持跨域请求
- **请求验证**：对所有 API 请求进行参数验证

##
