# 04 — API 接口规范

## 1. 通用规范

### 1.1 Base URL

```
开发环境: http://localhost:8080/api/v1
生产环境: https://api.canteen.example.com/api/v1
```

### 1.2 请求头

| Header | 值 | 说明 |
|--------|------|------|
| Authorization | Bearer \<token\> | JWT 认证（登录接口除外）|
| Content-Type | application/json | 请求体格式 |
| X-Request-Id | UUID | 请求追踪 ID |

### 1.3 统一响应格式

**成功：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

**失败：**
```json
{
  "code": 400,
  "message": "参数校验失败",
  "data": {
    "field": "phone",
    "detail": "手机号格式不正确"
  }
}
```

**分页：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "list": [ ... ],
    "total": 100,
    "page": 1,
    "pageSize": 20
  }
}
```

### 1.4 错误码

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证 / Token 过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 409 | 业务冲突 |
| 429 | 请求过于频繁 |
| 500 | 服务器内部错误 |

---

## 2. 认证模块

### POST `/auth/sms/send` 发送验证码

**请求：**
```json
{
  "phone": "13800138000"
}
```
**响应：**
```json
{
  "code": 200,
  "message": "验证码发送成功",
  "data": {
    "expireIn": 300
  }
}
```
**业务规则：** 60s 内不可重复发送

### POST `/auth/login` 登录

**请求：**
```json
{
  "phone": "13800138000",
  "code": "123456",
  "openid": "wx_openid_xxx"
}
```
**响应：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOi...",
    "refreshToken": "eyJhbGciOi...",
    "expireIn": 604800,
    "user": {
      "id": 1,
      "name": "张三",
      "department": "技术部",
      "phone": "13800138000"
    }
  }
}
```
**业务规则：** 手机号不在人员库 → code=403, message="非内部员工无法登录"

### POST `/auth/refresh` 刷新 Token

**请求：**
```json
{
  "refreshToken": "eyJhbGciOi..."
}
```
**响应：** 同登录响应

### POST `/auth/admin/login` 管理员登录

**请求：**
```json
{
  "username": "admin",
  "password": "password123"
}
```
**响应：** 同登录响应

---

## 3. 菜品模块

### GET `/dishes` 菜品列表（小程序端）

**参数：** `categoryId`, `menuDate`, `mealType`

**响应：**
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": 1,
        "name": "红烧排骨",
        "categoryId": 1,
        "categoryName": "热菜",
        "price": 15.00,
        "image": "https://oss.example.com/dish/1.jpg",
        "description": "经典红烧排骨",
        "specs": [
          { "id": 1, "name": "大份", "price": 15.00, "stock": 50 },
          { "id": 2, "name": "小份", "price": 10.00, "stock": 80 }
        ]
      }
    ]
  }
}
```

### GET `/dishes/categories` 菜品分类列表

**响应：**
```json
{
  "code": 200,
  "data": {
    "list": [
      { "id": 1, "name": "热菜", "icon": "url", "sortOrder": 1 }
    ]
  }
}
```

### POST `/admin/dishes` 新增菜品（管理端）

**请求：**
```json
{
  "name": "红烧排骨",
  "categoryId": 1,
  "price": 15.00,
  "image": "https://oss.example.com/dish/1.jpg",
  "description": "经典红烧排骨",
  "specs": [
    { "name": "大份", "price": 15.00, "stock": 50 },
    { "name": "小份", "price": 10.00, "stock": 80 }
  ]
}
```

### PUT `/admin/dishes/{id}` 编辑菜品

### DELETE `/admin/dishes/{id}` 删除菜品（软删除）

---

## 4. 菜谱模块

### GET `/menus` 获取菜谱（小程序端）

**参数：** `menuDate`, `mealType`

**响应：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "menuDate": "2026-05-27",
    "mealType": 2,
    "mealTypeName": "午餐",
    "items": [
      {
        "dishId": 1,
        "dishName": "红烧排骨",
        "categoryId": 1,
        "categoryName": "热菜",
        "price": 15.00,
        "image": "url",
        "specs": [ ... ]
      }
    ]
  }
}
```

### GET `/menus/weekly` 获取周菜谱

**参数：** `weekStart` (日期，如 2026-05-25)

**响应：** 按日期分组的菜谱列表

### POST `/admin/menus` 发布菜谱（管理端）

**请求：**
```json
{
  "menuDate": "2026-05-27",
  "mealType": 2,
  "items": [
    { "dishId": 1, "sortOrder": 1 },
    { "dishId": 2, "sortOrder": 2 }
  ]
}
```

### PUT `/admin/menus/{id}` 修改菜谱

---

## 5. 订单模块

### POST `/orders` 创建订单（小程序端）

**请求：**
```json
{
  "menuDate": "2026-05-27",
  "mealType": 2,
  "pickupTime": "12:00-12:30",
  "items": [
    { "dishId": 1, "specId": 1, "quantity": 1 },
    { "dishId": 2, "specId": 3, "quantity": 2 }
  ]
}
```
**响应：**
```json
{
  "code": 200,
  "message": "下单成功",
  "data": {
    "orderId": 1001,
    "orderNo": "ORD20260527123456",
    "status": 1,
    "statusName": "已预约",
    "totalAmount": 40.00
  }
}
```
**业务规则：**
- 同一用户同一日期同一餐段仅可下单一次
- 下单时扣减库存

### GET `/orders` 我的订单列表（小程序端）

**参数：** `status`, `page`, `pageSize`

**响应：** 分页订单列表（过期订单不展示）

### GET `/orders/{id}` 订单详情

### PUT `/orders/{id}/cancel` 取消订单

**业务规则：** 仅"已预约"状态可取消，取消后释放库存

---

## 6. 预约管理（管理端）

### GET `/admin/orders` 订单管理列表

**参数：** `menuDate`, `mealType`, `status`, `department`, `keyword`, `page`, `pageSize`

**响应：** 分页订单列表，含员工信息

### GET `/admin/orders/statistics` 今日预定统计

**响应：**
```json
{
  "code": 200,
  "data": {
    "breakfastCount": 120,
    "lunchCount": 256,
    "totalCount": 376,
    "byDepartment": [
      { "department": "技术部", "count": 50 },
      { "department": "市场部", "count": 30 }
    ]
  }
}
```

### PUT `/admin/orders/{id}/pickup` 标记已取餐

### GET `/admin/orders/date-config` 预约日期配置

### PUT `/admin/orders/date-config` 更新预约日期配置

---

## 7. 人员管理（管理端）

### GET `/admin/users` 员工列表

**参数：** `keyword`, `department`, `status`, `page`, `pageSize`

### POST `/admin/users` 新增员工

**请求：**
```json
{
  "name": "张三",
  "department": "技术部",
  "employeeNo": "EMP001",
  "phone": "13800138000",
  "cardNo": "CARD001"
}
```

### PUT `/admin/users/{id}` 编辑员工

### PUT `/admin/users/{id}/status` 启用/禁用

**请求：** `{ "status": 0 }`

### DELETE `/admin/users/{id}` 删除员工（软删除）

---

## 8. 问卷模块

### GET `/surveys` 问卷列表（小程序端）

**响应：** 进行中的问卷列表

### GET `/surveys/{id}` 问卷详情

**响应：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "title": "食堂满意度调查",
    "description": "...",
    "questions": [
      {
        "id": 1,
        "title": "您对菜品质量满意吗？",
        "questionType": 1,
        "options": ["非常满意", "满意", "一般", "不满意"],
        "isRequired": true
      }
    ]
  }
}
```

### POST `/surveys/{id}/submit` 提交问卷

**请求：**
```json
{
  "answers": [
    { "questionId": 1, "answer": "满意" },
    { "questionId": 2, "answer": "希望增加更多素菜" }
  ]
}
```

### GET `/admin/surveys` 问卷列表（管理端）

### POST `/admin/surveys` 创建问卷

### PUT `/admin/surveys/{id}` 编辑问卷

### PUT `/admin/surveys/{id}/publish` 发布问卷

### GET `/admin/surveys/{id}/statistics` 问卷统计

**响应：**
```json
{
  "code": 200,
  "data": {
    "totalCount": 156,
    "questions": [
      {
        "questionId": 1,
        "title": "您对菜品质量满意吗？",
        "distribution": {
          "非常满意": 30,
          "满意": 80,
          "一般": 36,
          "不满意": 10
        }
      }
    ]
  }
}
```

---

## 9. 反馈模块

### POST `/feedbacks` 提交反馈（小程序端）

**请求：**
```json
{
  "feedbackType": "菜品质量",
  "content": "今天的菜有点咸",
  "images": ["https://oss.example.com/feedback/1.jpg"],
  "isAnonymous": false
}
```

### GET `/feedbacks` 我的反馈列表

### GET `/admin/feedbacks` 反馈列表（管理端）

**参数：** `status`, `feedbackType`, `keyword`, `page`, `pageSize`

### PUT `/admin/feedbacks/{id}/reply` 回复反馈

**请求：** `{ "replyContent": "感谢反馈，我们会改进" }`

---

## 10. 通知模块

### GET `/notifications` 通知列表（小程序端）

**参数：** `type`, `page`, `pageSize`

### PUT `/notifications/{id}/read` 标记已读

### GET `/notifications/unread-count` 未读数量

### POST `/admin/notifications` 创建公告（管理端）

### PUT `/admin/notifications/{id}/publish` 发布公告

### DELETE `/admin/notifications/{id}` 删除公告

---

## 11. 消费记录模块

### GET `/consumptions` 我的消费记录（小程序端）

**参数：** `startDate`, `endDate`, `page`, `pageSize`

### GET `/admin/consumptions` 消费记录列表（管理端）

**参数：** `employeeNo`, `department`, `startDate`, `endDate`, `page`, `pageSize`

---

## 12. 报表模块（管理端）

### GET `/admin/reports/daily` 日报表

**参数：** `date`

### GET `/admin/reports/weekly` 周报表

**参数：** `weekStart`

### GET `/admin/reports/custom` 自定义周期报表

**参数：** `startDate`, `endDate`

**响应：**
```json
{
  "code": 200,
  "data": {
    "period": { "start": "2026-05-20", "end": "2026-05-27" },
    "totalOrders": 1560,
    "totalAmount": 23400.00,
    "categoryBreakdown": [
      { "categoryName": "热菜", "count": 800, "percentage": 51.3 },
      { "categoryName": "凉菜", "count": 300, "percentage": 19.2 }
    ],
    "dailyTrend": [
      { "date": "2026-05-20", "orderCount": 220, "amount": 3300.00 },
      { "date": "2026-05-21", "orderCount": 235, "amount": 3525.00 }
    ],
    "departmentContribution": [
      { "department": "技术部", "count": 400, "percentage": 25.6 }
    ]
  }
}
```

---

## 13. 文件上传

### POST `/files/upload` 上传文件

**请求：** `multipart/form-data`, field: `file`

**响应：**
```json
{
  "code": 200,
  "data": {
    "url": "https://oss.example.com/uploads/2026/05/27/abc.jpg",
    "filename": "abc.jpg",
    "size": 102400
  }
}
```

**限制：** 单文件 ≤ 5MB，支持 jpg/png/gif
