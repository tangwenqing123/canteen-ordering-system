# 03 — 数据库设计

## 1. ER 关系总览

```
┌─────────┐       ┌──────────┐       ┌──────────┐
│  admin   │       │   user   │       │  dish_   │
│  管理员  │       │  员工     │       │ category │
└─────────┘       └────┬─────┘       │ 菜品分类  │
                       │              └────┬─────┘
                       │ 1                  │ 1
                       │                    │
                       │ N                  │ N
                  ┌────▼─────┐        ┌────▼─────┐
                  │  order   │        │   dish   │
                  │  订单     │        │  菜品     │
                  └────┬─────┘        └────┬─────┘
                       │ 1                 │ 1
                       │                   │
                       │ N                 │ N
                  ┌────▼─────┐        ┌────▼─────┐
                  │order_item│        │dish_spec │
                  │订单明细   │        │菜品规格   │
                  └──────────┘        └──────────┘

┌──────────┐       ┌──────────┐       ┌──────────────┐
│   menu   │──────▶│ menu_item│       │   survey     │
│  菜谱     │ 1:N   │ 菜谱项   │       │   问卷       │
└──────────┘       └──────────┘       └──────┬───────┘
                                             │ 1
                                             │
                                             │ N
                                       ┌─────▼────────┐
                                       │survey_question│
                                       │  问卷题目      │
                                       └──────┬────────┘
                                              │ 1
                                              │
                                              │ N
                                       ┌──────▼────────┐
                                       │survey_answer  │
                                       │  问卷答案      │
                                       └───────────────┘

┌──────────┐       ┌──────────────┐       ┌──────────────┐
│ feedback │       │notification  │       │ consumption  │
│ 意见反馈  │       │ 通知公告      │       │  消费记录    │
└──────────┘       └──────────────┘       └──────────────┘
```

## 2. 表结构定义

### 2.1 `admin` 管理员表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| username | VARCHAR(50) | UNIQUE, NOT NULL | 用户名 |
| password | VARCHAR(255) | NOT NULL | 密码（BCrypt 加密）|
| real_name | VARCHAR(50) | | 真实姓名 |
| role | TINYINT | NOT NULL, DEFAULT 0 | 角色: 0普通管理员 1超级管理员 |
| status | TINYINT | NOT NULL, DEFAULT 1 | 状态: 0禁用 1启用 |
| last_login_at | DATETIME | | 最后登录时间 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

### 2.2 `user` 员工表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| name | VARCHAR(50) | NOT NULL | 姓名 |
| department | VARCHAR(100) | | 部门 |
| employee_no | VARCHAR(50) | UNIQUE | 工号 |
| phone | VARCHAR(20) | UNIQUE, NOT NULL | 手机号 |
| openid | VARCHAR(100) | UNIQUE | 微信 OpenID |
| status | TINYINT | NOT NULL, DEFAULT 1 | 状态: 0禁用 1启用 |
| card_no | VARCHAR(50) | | 饭卡号 |
| created_by | BIGINT | | 添加人(admin.id) |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**索引：**
- `idx_phone` (phone) — 登录查询
- `idx_employee_no` (employee_no) — 工号查询
- `idx_department` (department) — 部门筛选

### 2.3 `dish_category` 菜品分类表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| name | VARCHAR(50) | NOT NULL | 分类名称 |
| sort_order | INT | DEFAULT 0 | 排序号 |
| icon | VARCHAR(255) | | 分类图标 URL |
| status | TINYINT | NOT NULL, DEFAULT 1 | 状态: 0禁用 1启用 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

### 2.4 `dish` 菜品表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| name | VARCHAR(100) | NOT NULL | 菜品名称 |
| category_id | BIGINT | FK, NOT NULL | 分类 ID |
| price | DECIMAL(10,2) | NOT NULL | 基础价格 |
| image | VARCHAR(255) | | 菜品图片 URL |
| description | TEXT | | 菜品描述 |
| status | TINYINT | NOT NULL, DEFAULT 1 | 状态: 0下架 1上架 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**索引：**
- `idx_category` (category_id) — 按分类查询
- `idx_status` (status) — 上架筛选

### 2.5 `dish_spec` 菜品规格表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| dish_id | BIGINT | FK, NOT NULL | 菜品 ID |
| name | VARCHAR(50) | NOT NULL | 规格名称（如：大份、小份）|
| price | DECIMAL(10,2) | NOT NULL | 该规格价格 |
| stock | INT | NOT NULL, DEFAULT 0 | 库存数量 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**索引：**
- `idx_dish_id` (dish_id) — 按菜品查规格

### 2.6 `menu` 菜谱表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| menu_date | DATE | NOT NULL | 菜谱日期 |
| meal_type | TINYINT | NOT NULL | 餐段: 1早餐 2午餐 |
| status | TINYINT | NOT NULL, DEFAULT 0 | 状态: 0草稿 1已发布 |
| published_at | DATETIME | | 发布时间 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**索引：**
- `uk_date_meal` UNIQUE (menu_date, meal_type) — 每日每餐段唯一
- `idx_date` (menu_date) — 按日期查询

### 2.7 `menu_item` 菜谱项表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| menu_id | BIGINT | FK, NOT NULL | 菜谱 ID |
| dish_id | BIGINT | FK, NOT NULL | 菜品 ID |
| sort_order | INT | DEFAULT 0 | 排序号 |
| created_at | DATETIME | NOT NULL | 创建时间 |

**索引：**
- `idx_menu_id` (menu_id) — 按菜谱查菜品

### 2.8 `order` 订单表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| order_no | VARCHAR(32) | UNIQUE, NOT NULL | 订单编号 |
| user_id | BIGINT | FK, NOT NULL | 员工 ID |
| menu_id | BIGINT | FK, NOT NULL | 菜谱 ID |
| menu_date | DATE | NOT NULL | 订餐日期 |
| meal_type | TINYINT | NOT NULL | 餐段: 1早餐 2午餐 |
| total_amount | DECIMAL(10,2) | NOT NULL | 订单总金额 |
| status | TINYINT | NOT NULL, DEFAULT 1 | 状态: 1已预约 2已取餐 3已取消 4已过期 |
| cancel_reason | VARCHAR(255) | | 取消原因 |
| pickup_time | VARCHAR(50) | | 取餐时间段 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**索引：**
- `uk_user_date_meal` UNIQUE (user_id, menu_date, meal_type) — 每人每天每餐段一条
- `idx_menu_date` (menu_date) — 按日期查询
- `idx_status` (status) — 按状态筛选
- `idx_user_id` (user_id) — 按员工查询

### 2.9 `order_item` 订单明细表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| order_id | BIGINT | FK, NOT NULL | 订单 ID |
| dish_id | BIGINT | FK, NOT NULL | 菜品 ID |
| spec_id | BIGINT | FK, NOT NULL | 规格 ID |
| dish_name | VARCHAR(100) | NOT NULL | 菜品名称（冗余）|
| spec_name | VARCHAR(50) | NOT NULL | 规格名称（冗余）|
| price | DECIMAL(10,2) | NOT NULL | 下单时单价（快照）|
| quantity | INT | NOT NULL, DEFAULT 1 | 数量 |
| created_at | DATETIME | NOT NULL | 创建时间 |

**索引：**
- `idx_order_id` (order_id) — 按订单查明细

### 2.10 `feedback` 意见反馈表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| user_id | BIGINT | FK | 员工 ID（匿名时可为 NULL）|
| feedback_type | VARCHAR(50) | NOT NULL | 反馈类型 |
| content | TEXT | NOT NULL | 反馈内容 |
| images | JSON | | 图片 URL 列表 |
| is_anonymous | TINYINT | DEFAULT 0 | 是否匿名: 0否 1是 |
| reply_content | TEXT | | 管理员回复内容 |
| reply_by | BIGINT | | 回复人(admin.id) |
| reply_at | DATETIME | | 回复时间 |
| status | TINYINT | NOT NULL, DEFAULT 0 | 状态: 0待回复 1已回复 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**索引：**
- `idx_user_id` (user_id) — 按员工查反馈
- `idx_status` (status) — 按回复状态筛选

### 2.11 `survey` 问卷表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| title | VARCHAR(200) | NOT NULL | 问卷标题 |
| description | TEXT | | 问卷描述 |
| start_time | DATETIME | | 开始时间 |
| end_time | DATETIME | | 截止时间 |
| status | TINYINT | NOT NULL, DEFAULT 0 | 状态: 0草稿 1进行中 2已结束 |
| created_by | BIGINT | | 创建人(admin.id) |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

### 2.12 `survey_question` 问卷题目表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| survey_id | BIGINT | FK, NOT NULL | 问卷 ID |
| title | VARCHAR(500) | NOT NULL | 题目内容 |
| question_type | TINYINT | NOT NULL | 题型: 1单选 2多选 3填空 |
| options | JSON | | 选项列表（单选/多选时）|
| is_required | TINYINT | DEFAULT 1 | 是否必填 |
| sort_order | INT | DEFAULT 0 | 排序号 |
| created_at | DATETIME | NOT NULL | 创建时间 |

**索引：**
- `idx_survey_id` (survey_id) — 按问卷查题目

### 2.13 `survey_answer` 问卷答案表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| survey_id | BIGINT | FK, NOT NULL | 问卷 ID |
| question_id | BIGINT | FK, NOT NULL | 题目 ID |
| user_id | BIGINT | FK, NOT NULL | 填写人 ID |
| answer | TEXT | | 答案内容（选中的选项/填空的文本）|
| created_at | DATETIME | NOT NULL | 创建时间 |

**索引：**
- `idx_survey_user` (survey_id, user_id) — 查某用户对某问卷的答案
- `idx_question_id` (question_id) — 统计某题答案分布

### 2.14 `notification` 通知公告表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| title | VARCHAR(200) | NOT NULL | 标题 |
| type | TINYINT | NOT NULL | 类型: 1系统公告 2菜品变动 3问卷推送 |
| content | TEXT | NOT NULL | 内容 |
| image | VARCHAR(255) | | 封面图 URL |
| is_push | TINYINT | DEFAULT 0 | 是否推送: 0否 1是 |
| published_by | BIGINT | | 发布人(admin.id) |
| published_at | DATETIME | | 发布时间 |
| status | TINYINT | NOT NULL, DEFAULT 0 | 状态: 0草稿 1已发布 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**索引：**
- `idx_type` (type) — 按类型筛选
- `idx_status` (status) — 已发布筛选

### 2.15 `notification_read` 通知已读记录表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| notification_id | BIGINT | FK, NOT NULL | 通知 ID |
| user_id | BIGINT | FK, NOT NULL | 员工 ID |
| read_at | DATETIME | NOT NULL | 已读时间 |

**索引：**
- `uk_notification_user` UNIQUE (notification_id, user_id) — 去重

### 2.16 `consumption_record` 消费记录表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| user_id | BIGINT | FK | 员工 ID |
| employee_no | VARCHAR(50) | | 工号 |
| card_no | VARCHAR(50) | | 卡号 |
| amount | DECIMAL(10,2) | NOT NULL | 消费金额 |
| balance | DECIMAL(10,2) | | 卡余额 |
| card_serial | VARCHAR(50) | | 卡流水号 |
| machine_no | VARCHAR(50) | | 机号 |
| consumed_at | DATETIME | NOT NULL | 消费时间 |
| created_at | DATETIME | NOT NULL | 记录创建时间 |

**索引：**
- `idx_user_id` (user_id) — 按员工查消费
- `idx_consumed_at` (consumed_at) — 按时间查询

### 2.17 `operation_log` 操作日志表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INC | 主键 |
| operator_id | BIGINT | | 操作人 ID |
| operator_type | TINYINT | | 操作人类型: 1管理员 2员工 |
| module | VARCHAR(50) | | 模块名 |
| action | VARCHAR(50) | | 操作类型(CREATE/UPDATE/DELETE) |
| target_id | BIGINT | | 操作目标 ID |
| detail | JSON | | 操作详情 |
| ip | VARCHAR(50) | | 操作 IP |
| created_at | DATETIME | NOT NULL | 操作时间 |

**索引：**
- `idx_operator` (operator_id, operator_type) — 按操作人查询
- `idx_module` (module) — 按模块查询
- `idx_created_at` (created_at) — 按时间查询

## 3. 设计原则

1. **软删除**：核心业务表（user、dish、order）使用 status 字段标记，不物理删除
2. **数据快照**：order_item 冗余 dish_name、spec_name、price，防止菜品修改影响历史订单
3. **JSON 字段**：图片列表（feedback.images）、问卷选项（survey_question.options）使用 JSON 存储
4. **时区**：所有时间字段统一使用 Asia/Shanghai，DATETIME 类型
5. **字符集**：utf8mb4，支持 emoji 和生僻字
6. **金额**：统一 DECIMAL(10,2)，避免浮点误差

## 4. 初始化数据

```sql
-- 默认管理员
INSERT INTO admin (username, password, real_name, role, status)
VALUES ('admin', '$2a$10$...BCryptHash...', '系统管理员', 1, 1);

-- 默认菜品分类
INSERT INTO dish_category (name, sort_order, status) VALUES
('热菜', 1, 1),
('凉菜', 2, 1),
('主食', 3, 1),
('汤品', 4, 1),
('饮品', 5, 1);
```
