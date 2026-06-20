# AI-HEALTH 数据库文档

## 1. 数据库结构概览

本项目使用 MySQL 关系型数据库，基于 Spring Boot JPA 实现数据持久化。数据库主要包含用户信息和健康记录相关的表，采用外键关联实现表之间的关系，确保数据的完整性和一致性。

## 2. 表结构详解

### 2.1 用户相关表

#### 2.1.1 `user`表

| 字段名                   | 数据类型       | 约束                            | 描述         |
| :-------------------- | :--------- | :---------------------------- | :--------- |
| `id`                  | `BIGINT`   | `PRIMARY KEY, AUTO_INCREMENT` | 用户ID       |
| `username`            | `VARCHAR`  | `NOT NULL, UNIQUE`            | 用户名        |
| `password`            | `VARCHAR`  | `NOT NULL`                    | 密码（BCrypt加密存储） |
| `email`               | `VARCHAR`  | `NOT NULL, UNIQUE`            | 邮箱         |
| `title`               | `VARCHAR`  |                               | 头衔         |
| `gender`              | `VARCHAR`  |                               | 性别         |
| `height`              | `DOUBLE`   |                               | 身高         |
| `weight`              | `DOUBLE`   |                               | 体重         |
| `body_fat_percentage` | `DOUBLE`   |                               | 体脂率        |
| `lifestyle`           | `VARCHAR`  |                               | 生活方式       |
| `city`                | `VARCHAR`  |                               | 城市         |
| `birth_date`          | `VARCHAR`  |                               | 出生日期       |
| `bio`                 | `VARCHAR`  |                               | 个人简介       |
| `phone_number`        | `VARCHAR`  |                               | 电话号码       |
| `qq`                  | `VARCHAR`  |                               | QQ号        |
| `goal`                | `VARCHAR`  |                               | 目标         |
| `registration_date`   | `VARCHAR`  |                               | 注册日期       |
| `filter_preferences`  | `LONGTEXT` |                               | 过滤偏好（JSON格式） |
| `security_question`   | `VARCHAR`  |                               | 密保问题       |
| `security_answer`     | `VARCHAR`  |                               | 密保答案（加密存储） |

#### 2.1.2 `user_avatars`表

| 字段名            | 数据类型       | 约束                              | 描述      |
| :------------- | :--------- | :------------------------------ | :------ |
| `id`           | `BIGINT`   | `PRIMARY KEY, AUTO_INCREMENT`   | 头像ID    |
| `user_id`      | `BIGINT`   | `FOREIGN KEY, NOT NULL, UNIQUE` | 关联的用户ID |
| `photo_data`   | `LONGBLOB` | `NOT NULL`                      | 头像数据    |
| `filename`     | `VARCHAR`  | `NOT NULL`                      | 文件名     |
| `content_type` | `VARCHAR`  | `NOT NULL`                      | 内容类型    |

#### 2.1.3 `user_photo`表

| 字段名            | 数据类型       | 约束                            | 描述      |
| :------------- | :--------- | :---------------------------- | :------ |
| `id`           | `BIGINT`   | `PRIMARY KEY, AUTO_INCREMENT` | 照片ID    |
| `user_id`      | `BIGINT`   | `FOREIGN KEY, NOT NULL`       | 关联的用户ID |
| `photo_data`   | `LONGBLOB` | `NOT NULL`                    | 照片数据    |
| `filename`     | `VARCHAR`  | `NOT NULL`                    | 文件名     |
| `content_type` | `VARCHAR`  | `NOT NULL`                    | 内容类型    |

### 2.2 饮食记录相关表

#### 2.2.1 `food_record`表

| 字段名           | 数据类型        | 约束                            | 描述   |
| :------------ | :---------- | :---------------------------- | :--- |
| `id`          | `BIGINT`    | `PRIMARY KEY, AUTO_INCREMENT` | 记录ID |
| `username`    | `VARCHAR`   | `NOT NULL`                    | 用户名  |
| `meal_type`   | `VARCHAR`   | `NOT NULL`                    | 餐类型  |
| `record_time` | `TIMESTAMP` | `NOT NULL`                    | 记录时间 |
| `calories`    | `VARCHAR`   |                               | 卡路里  |
| `notes`       | `VARCHAR`   |                               | 备注   |
| `favorited`   | `BOOLEAN`   | `NOT NULL, DEFAULT FALSE`     | 是否收藏 |

#### 2.2.2 `food_item`表

| 字段名              | 数据类型      | 约束                            | 描述        |
| :--------------- | :-------- | :---------------------------- | :-------- |
| `id`             | `BIGINT`  | `PRIMARY KEY, AUTO_INCREMENT` | 食物项ID     |
| `name`           | `VARCHAR` | `NOT NULL`                    | 食物名称      |
| `amount`         | `VARCHAR` | `NOT NULL`                    | 食物量       |
| `food_record_id` | `BIGINT`  | `FOREIGN KEY, NOT NULL`       | 关联的食物记录ID |

#### 2.2.3 `food_photo`表

| 字段名              | 数据类型       | 约束                            | 描述        |
| :--------------- | :--------- | :---------------------------- | :-------- |
| `id`             | `BIGINT`   | `PRIMARY KEY, AUTO_INCREMENT` | 照片ID      |
| `food_record_id` | `BIGINT`   | `FOREIGN KEY, NOT NULL`       | 关联的食物记录ID |
| `photo_data`     | `LONGBLOB` | `NOT NULL`                    | 照片数据      |
| `filename`       | `VARCHAR`  | `NOT NULL`                    | 文件名       |
| `content_type`   | `VARCHAR`  | `NOT NULL`                    | 内容类型      |

### 2.3 情绪记录相关表

#### 2.3.1 `mood_records`表

| 字段名           | 数据类型        | 约束                            | 描述   |
| :------------ | :---------- | :---------------------------- | :--- |
| `id`          | `BIGINT`    | `PRIMARY KEY, AUTO_INCREMENT` | 记录ID |
| `username`    | `VARCHAR`   | `NOT NULL`                    | 用户名  |
| `user_id`     | `BIGINT`    | `NOT NULL`                    | 用户ID |
| `mood`        | `VARCHAR`   | `NOT NULL`                    | 心情状态 |
| `record_time` | `TIMESTAMP` | `NOT NULL`                    | 记录时间 |
| `notes`       | `TEXT`      |                               | 备注   |
| `favorited`   | `BOOLEAN`   | `NOT NULL, DEFAULT FALSE`     | 是否收藏 |

#### 2.3.2 `mood_photos`表

| 字段名              | 数据类型       | 约束                            | 描述        |
| :--------------- | :--------- | :---------------------------- | :-------- |
| `id`             | `BIGINT`   | `PRIMARY KEY, AUTO_INCREMENT` | 照片ID      |
| `mood_record_id` | `BIGINT`   | `FOREIGN KEY, NOT NULL`       | 关联的心情记录ID |
| `photo_data`     | `LONGBLOB` | `NOT NULL`                    | 照片数据      |
| `filename`       | `VARCHAR`  | `NOT NULL`                    | 文件名       |
| `content_type`   | `VARCHAR`  | `NOT NULL`                    | 内容类型    |

### 2.4 睡眠记录相关表

#### 2.4.1 `sleep_records`表

| 字段名             | 数据类型        | 约束                            | 描述   |
| :-------------- | :---------- | :---------------------------- | :--- |
| `id`            | `BIGINT`    | `PRIMARY KEY, AUTO_INCREMENT` | 记录ID |
| `record_name`   | `VARCHAR`   | `NOT NULL`                    | 记录名称 |
| `sleep_time`    | `TIMESTAMP` | `NOT NULL`                    | 入睡时间 |
| `wake_time`     | `TIMESTAMP` | `NOT NULL`                    | 醒来时间 |
| `duration`      | `VARCHAR`   | `NOT NULL`                    | 睡眠时长 |
| `sleep_quality` | `VARCHAR`   | `NOT NULL`                    | 睡眠质量 |
| `notes`         | `VARCHAR`   |                               | 备注   |
| `username`      | `VARCHAR`   | `NOT NULL`                    | 用户名  |
| `favorited`     | `BOOLEAN`   | `NOT NULL, DEFAULT FALSE`     | 是否收藏 |

#### 2.4.2 `sleep_photos`表

| 字段名               | 数据类型       | 约束                            | 描述        |
| :---------------- | :--------- | :---------------------------- | :-------- |
| `id`              | `BIGINT`   | `PRIMARY KEY, AUTO_INCREMENT` | 照片ID      |
| `sleep_record_id` | `BIGINT`   | `FOREIGN KEY, NOT NULL`       | 关联的睡眠记录ID |
| `photo_data`      | `LONGBLOB` | `NOT NULL`                    | 照片数据      |
| `filename`        | `VARCHAR`  | `NOT NULL`                    | 文件名       |
| `content_type`    | `VARCHAR`  | `NOT NULL`                    | 内容类型      |

### 2.5 体重记录相关表

#### 2.5.1 `weight_records`表

| 字段名           | 数据类型        | 约束                            | 描述   |
| :------------ | :---------- | :---------------------------- | :--- |
| `id`          | `BIGINT`    | `PRIMARY KEY, AUTO_INCREMENT` | 记录ID |
| `username`    | `VARCHAR`   | `NOT NULL`                    | 用户名  |
| `weight`      | `DOUBLE`    | `NOT NULL`                    | 体重   |
| `record_date` | `TIMESTAMP` | `NOT NULL`                    | 记录日期 |
| `notes`       | `VARCHAR`   |                               | 备注   |
| `favorited`   | `BOOLEAN`   | `NOT NULL, DEFAULT FALSE`     | 是否收藏 |
| `user_id`     | `BIGINT`    | `NOT NULL`                    | 用户ID |

### 2.6 运动记录相关表

#### 2.6.1 `workout`表

| 字段名               | 数据类型        | 约束                            | 描述     |
| :---------------- | :---------- | :---------------------------- | :----- |
| `id`              | `BIGINT`    | `PRIMARY KEY, AUTO_INCREMENT` | 记录ID   |
| `username`        | `VARCHAR`   | `NOT NULL`                    | 用户名    |
| `record_name`     | `VARCHAR`   | `NOT NULL`                    | 记录名称   |
| `record_time`     | `TIMESTAMP` | `NOT NULL`                    | 记录时间   |
| `calories_burned` | `VARCHAR`   |                               | 消耗的卡路里 |
| `notes`           | `VARCHAR`   |                               | 备注     |
| `favorited`       | `BOOLEAN`   | `NOT NULL, DEFAULT FALSE`     | 是否收藏   |

#### 2.6.2 `workout_item`表

| 字段名             | 数据类型      | 约束                            | 描述        |
| :-------------- | :-------- | :---------------------------- | :-------- |
| `id`            | `BIGINT`  | `PRIMARY KEY, AUTO_INCREMENT` | 锻炼项ID     |
| `exercise_type` | `VARCHAR` | `NOT NULL`                    | 锻炼类型      |
| `measurement`   | `VARCHAR` | `NOT NULL`                    | 测量值       |
| `calories`      | `VARCHAR` |                               | 卡路里       |
| `workout_id`    | `BIGINT`  | `FOREIGN KEY, NOT NULL`       | 关联的锻炼记录ID |

#### 2.6.3 `workout_photo`表

| 字段名            | 数据类型       | 约束                            | 描述        |
| :------------- | :--------- | :---------------------------- | :-------- |
| `id`           | `BIGINT`   | `PRIMARY KEY, AUTO_INCREMENT` | 照片ID      |
| `workout_id`   | `BIGINT`   | `FOREIGN KEY, NOT NULL`       | 关联的锻炼记录ID |
| `photo_data`   | `LONGBLOB` | `NOT NULL`                    | 照片数据      |
| `filename`     | `VARCHAR`  | `NOT NULL`                    | 文件名       |
| `content_type` | `VARCHAR`  | `NOT NULL`                    | 内容类型      |

### 2.7 健康分析记录相关表

#### 2.7.1 `health_analysis_record`表

| 字段名           | 数据类型        | 约束                            | 描述     |
| :------------ | :---------- | :---------------------------- | :----- |
| `id`          | `BIGINT`    | `PRIMARY KEY, AUTO_INCREMENT` | 记录ID   |
| `username`    | `VARCHAR`   | `NOT NULL`                    | 用户名    |
| `analysis_type` | `VARCHAR`  | `NOT NULL`                    | 分析类型   |
| `analysis_result` | `TEXT`    | `NOT NULL`                    | 分析结果   |
| `analysis_time` | `TIMESTAMP` | `NOT NULL`                    | 分析时间   |
| `favorited`   | `BOOLEAN`   | `NOT NULL, DEFAULT FALSE`     | 是否收藏   |

## 3. 表关系图

```
+------------------+       +------------------+       +------------------+
|      user        |       |  user_avatars    |       |    user_photo    |
+------------------+       +------------------+       +------------------+
| id (PK)          |<----->| id (PK)          |       | id (PK)          |
| username         |       | user_id (FK)     |       | user_id (FK)     |
| password         |       | photo_data       |       | photo_data       |
| email            |       | filename         |       | filename         |
| ...              |       | content_type     |       | content_type     |
+------------------+       +------------------+       +------------------+
        |
        |
        v
+------------------+       +------------------+       +------------------+
|    food_record   |       |    food_item     |       |    food_photo    |
+------------------+       +------------------+       +------------------+
| id (PK)          |<----->| id (PK)          |       | id (PK)          |
| username         |       | name             |       | food_record_id   |
| meal_type        |       | amount           |       | photo_data       |
| record_time      |       | food_record_id   |       | filename         |
| ...              |       +------------------+       | content_type     |
+------------------+                                 +------------------+
        |
        |
        v
+------------------+       +------------------+
|   mood_records   |       |   mood_photos    |
+------------------+       +------------------+
| id (PK)          |<----->| id (PK)          |
| username         |       | mood_record_id   |
| user_id          |       | photo_data       |
| mood             |       | filename         |
| ...              |       | content_type     |
+------------------+       +------------------+
        |
        |
        v
+------------------+       +------------------+
|   sleep_records  |       |   sleep_photos   |
+------------------+       +------------------+
| id (PK)          |<----->| id (PK)          |
| record_name      |       | sleep_record_id  |
| sleep_time       |       | photo_data       |
| wake_time        |       | filename         |
| ...              |       | content_type     |
+------------------+       +------------------+
        |
        |
        v
+------------------+
|  weight_records  |
+------------------+
| id (PK)          |
| username         |
| weight           |
| record_date      |
| ...              |
+------------------+
        |
        |
        v
+------------------+       +------------------+       +------------------+
|     workout      |       |   workout_item   |       |   workout_photo  |
+------------------+       +------------------+       +------------------+
| id (PK)          |<----->| id (PK)          |       | id (PK)          |
| username         |       | exercise_type    |       | workout_id       |
| record_name      |       | measurement      |       | photo_data       |
| record_time      |       | calories         |       | filename         |
| ...              |       | workout_id       |       | content_type     |
+------------------+       +------------------+       +------------------+
        |
        |
        v
+------------------+
| health_analysis_ |
|     record       |
+------------------+
| id (PK)          |
| username         |
| analysis_type    |
| analysis_result  |
| ...              |
+------------------+
```

## 4. 关系说明

### 4.1 一对一关系

- `user` 与 `user_avatars`：一个用户只能有一个头像，一个头像只属于一个用户。

### 4.2 一对多关系

- `user` 与 `user_photo`：一个用户可以有多个照片，一个照片只属于一个用户。
- `user` 与 `food_record`：一个用户可以有多个饮食记录，一个饮食记录只属于一个用户。
- `user` 与 `mood_records`：一个用户可以有多个情绪记录，一个情绪记录只属于一个用户。
- `user` 与 `sleep_records`：一个用户可以有多个睡眠记录，一个睡眠记录只属于一个用户。
- `user` 与 `weight_records`：一个用户可以有多个体重记录，一个体重记录只属于一个用户。
- `user` 与 `workout`：一个用户可以有多个运动记录，一个运动记录只属于一个用户。
- `user` 与 `health_analysis_record`：一个用户可以有多个健康分析记录，一个健康分析记录只属于一个用户。
- `food_record` 与 `food_item`：一个食物记录可以包含多个食物项，一个食物项只属于一个食物记录。
- `food_record` 与 `food_photo`：一个食物记录可以有多个照片，一个照片只属于一个食物记录。
- `mood_records` 与 `mood_photos`：一个情绪记录可以有多个照片，一个照片只属于一个情绪记录。
- `sleep_records` 与 `sleep_photos`：一个睡眠记录可以有多个照片，一个照片只属于一个睡眠记录。
- `workout` 与 `workout_item`：一个运动记录可以包含多个运动项，一个运动项只属于一个运动记录。
- `workout` 与 `workout_photo`：一个运动记录可以有多个照片，一个照片只属于一个运动记录。

### 4.3 外键关系

- `user_avatars.user_id` → `user.id`
- `user_photo.user_id` → `user.id`
- `food_item.food_record_id` → `food_record.id`
- `food_photo.food_record_id` → `food_record.id`
- `mood_photos.mood_record_id` → `mood_records.id`
- `sleep_photos.sleep_record_id` → `sleep_records.id`
- `workout_item.workout_id` → `workout.id`
- `workout_photo.workout_id` → `workout.id`

## 5. 数据流向

1. **用户管理**：
   - 用户注册/登录：操作 `user` 表
   - 用户信息管理：操作 `user`、`user_avatars`、`user_photo` 表

2. **健康记录管理**：
   - 饮食记录：操作 `food_record`、`food_item`、`food_photo` 表
   - 情绪记录：操作 `mood_records`、`mood_photos` 表
   - 睡眠记录：操作 `sleep_records`、`sleep_photos` 表
   - 体重记录：操作 `weight_records` 表
   - 运动记录：操作 `workout`、`workout_item`、`workout_photo` 表

3. **健康分析**：
   - 健康分析记录：操作 `health_analysis_record` 表

## 6. 数据库优化

### 6.1 索引优化

- 在 `user` 表的 `username` 和 `email` 字段上创建唯一索引，提高查询效率
- 在各记录表的 `username` 字段上创建索引，加速按用户查询记录
- 在各记录表的时间字段（如 `record_time`、`record_date`）上创建索引，加速时间范围查询

### 6.2 存储优化

- 照片数据使用 `LONGBLOB` 类型存储，适用于中等大小的图片
- 对于大量照片的场景，考虑使用文件系统存储，数据库只存储文件路径
- 使用 `TEXT` 类型存储较长的文本数据，如健康分析结果

### 6.3 性能优化

- 使用 JPA 的批处理功能，减少数据库操作次数
- 合理使用缓存，减少重复查询
- 优化查询语句，避免全表扫描

## 7. 数据库迁移

### 7.1 初始化脚本

使用 Spring Boot JPA 的 `ddl-auto=update` 配置，自动创建和更新表结构。

### 7.2 数据备份

定期备份数据库，确保数据安全。

### 7.3 数据恢复

在数据丢失或损坏时，使用备份恢复数据。

## 8. 总结

AI-HEALTH 数据库设计合理，表结构清晰，关系明确，能够满足健康管理系统的各种功能需求。通过合理的索引设计和存储优化，确保了系统的性能和可扩展性。

数据库的设计遵循了以下原则：
- **数据完整性**：通过外键关联确保数据的一致性
- **可扩展性**：模块化设计，易于添加新的功能和表
- **性能优化**：合理的索引和存储设计，提高查询效率
- **安全性**：敏感数据加密存储，保护用户隐私

通过本数据库设计，AI-HEALTH 系统能够高效地存储和管理用户的健康数据，为用户提供全面的健康管理功能。

