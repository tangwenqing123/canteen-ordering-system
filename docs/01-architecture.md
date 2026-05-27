# 01 — 系统架构设计

## 1. 架构总览

```
┌─────────────────────────────────────────────────────────┐
│                       客户端层                           │
│  ┌──────────────────┐        ┌──────────────────┐       │
│  │  微信小程序(员工) │        │  Vue3 管理后台   │       │
│  │  WXML/WXSS/JS    │        │  Element Plus    │       │
│  └────────┬─────────┘        └────────┬─────────┘       │
└───────────┼───────────────────────────┼─────────────────┘
            │ HTTPS                    │ HTTPS
            ▼                          ▼
┌─────────────────────────────────────────────────────────┐
│                      网关 / 负载层                       │
│              Nginx 反向代理 + SSL 终结                    │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                    应用服务层                             │
│  ┌─────────────────────────────────────────────────┐    │
│  │           Spring Boot 3 应用服务                 │    │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────────┐     │    │
│  │  │ 认证模块 │ │ 订餐模块 │ │  管理模块    │     │    │
│  │  ├──────────┤ ├──────────┤ ├──────────────┤     │    │
│  │  │ 问卷模块 │ │ 反馈模块 │ │  通知模块    │     │    │
│  │  ├──────────┤ ├──────────┤ ├──────────────┤     │    │
│  │  │ 报表模块 │ │ 菜品模块 │ │  外部对接模块│     │    │
│  │  └──────────┘ └──────────┘ └──────────────┘     │    │
│  └─────────────────────────────────────────────────┘    │
└───────────────────────┬─────────────────────────────────┘
                        │
          ┌─────────────┼─────────────┐
          ▼             ▼             ▼
┌──────────────┐ ┌──────────┐ ┌──────────────┐
│  MySQL 8.0   │ │ Redis 7  │ │ MinIO / OSS  │
│  主数据存储   │ │ 缓存/会话 │ │ 文件/图片存储 │
└──────────────┘ └──────────┘ └──────────────┘
```

## 2. 系统分层

| 层级 | 职责 | 关键约束 |
|------|------|----------|
| **表现层 (Presentation)** | 页面渲染、用户交互、表单校验 | 不含业务逻辑，仅调用 API |
| **网关层 (Gateway)** | 路由转发、SSL、限流、日志 | Nginx 配置，不处理业务 |
| **控制层 (Controller)** | 接口定义、参数校验、权限检查 | 仅做入参校验，不写业务代码 |
| **业务层 (Service)** | 核心业务逻辑、流程编排、事务管理 | 唯一的业务逻辑承载层 |
| **数据访问层 (Repository)** | SQL 执行、数据映射、缓存读写 | 不含业务判断，纯数据操作 |
| **基础设施层 (Infrastructure)** | 消息队列、文件存储、外部系统对接 | 面向接口编程，可替换 |

## 3. 模块划分

### 3.1 认证模块 `auth`

```
auth/
├── controller/   AuthController.java
├── service/      AuthService.java
├── dto/          LoginRequest, LoginResponse, SmsCodeRequest
└── config/       SecurityConfig, JwtTokenProvider
```

- 手机号 + 验证码登录
- JWT Token 签发与刷新
- 员工身份校验（手机号匹配后台人员库）

### 3.2 订餐模块 `order`

```
order/
├── controller/   OrderController.java
├── service/      OrderService.java
├── dto/          CreateOrderRequest, OrderDetailResponse
├── entity/       Order, OrderItem
└── repository/   OrderRepository.java
```

- 菜谱按日期展示
- 购物车管理
- 下单（每人每天一条记录限制）
- 订单状态流转
- 取消订单

### 3.3 菜品模块 `dish`

```
dish/
├── controller/   DishController.java, MenuController.java
├── service/      DishService.java, MenuService.java
├── dto/          DishResponse, MenuResponse
├── entity/       Dish, DishCategory, DishSpec, Menu, MenuItem
└── repository/   DishRepository.java, MenuRepository.java
```

- 菜品 CRUD
- 分类管理
- 规格管理
- 菜谱发布（按日期关联菜品）

### 3.4 问卷模块 `survey`

```
survey/
├── controller/   SurveyController.java
├── service/      SurveyService.java
├── dto/          SurveySubmitRequest, SurveyStatResponse
├── entity/       Survey, SurveyQuestion, SurveyAnswer
└── repository/   SurveyRepository.java
```

- 问卷配置（题目、选项类型）
- 员工填写提交
- 统计分析（图表数据）

### 3.5 反馈模块 `feedback`

```
feedback/
├── controller/   FeedbackController.java
├── service/      FeedbackService.java
├── dto/          FeedbackSubmitRequest, FeedbackReplyRequest
├── entity/       Feedback
└── repository/   FeedbackRepository.java
```

- 员工提交反馈（支持图片上传、匿名）
- 管理员回复

### 3.6 通知模块 `notification`

```
notification/
├── controller/   NotificationController.java
├── service/      NotificationService.java
├── dto/          NotificationResponse
├── entity/       Notification
└── repository/   NotificationRepository.java
```

- 系统公告管理
- 消息推送（微信模板消息）
- 触发点：问卷推送、库存变动、菜单修改

### 3.7 报表模块 `report`

```
report/
├── controller/   ReportController.java
├── service/      ReportService.java
├── dto/          DailyReport, WeeklyReport, CustomReport
└── repository/   ReportRepository.java
```

- 日/周/自定义周期汇总
- 渠道贡献、品类占比、ROI 核算
- 目标达成率、风险研判

### 3.8 人员管理模块 `user`

```
user/
├── controller/   UserController.java, AdminController.java
├── service/      UserService.java
├── dto/          UserResponse, UserCreateRequest
├── entity/       User, Admin
└── repository/   UserRepository.java
```

- 员工 CRUD（姓名、部门、工号、手机号、启用状态）
- 管理员权限管理
- 消费记录查看

### 3.9 外部对接模块 `integration`

```
integration/
├── service/      KoaIntegrationService.java
├── config/       KoaConfig.java
└── dto/          KoaPushRequest, KoaCallbackRequest
```

- KOA 系统数据推送
- 执行建议下发
- 操作日志留存
- 跨系统消息协同

## 4. 部署架构

```
                  ┌──────────┐
                  │ 微信服务器 │
                  └─────┬────┘
                        │
              ┌─────────▼─────────┐
              │    云服务器 / K8s   │
              │  ┌──────────────┐  │
              │  │   Nginx     │  │
              │  │  :80/:443   │  │
              │  └──────┬───────┘  │
              │         │         │
              │  ┌──────▼───────┐  │
              │  │ Spring Boot  │  │
              │  │   :8080      │  │
              │  └──┬────┬────┬─┘  │
              │     │    │    │    │
              │ ┌───▼┐ ┌▼──┐ ┌▼──┐ │
              │ │MySQL│ │Redis│ │MinIO│ │
              │ │3306 │ │6379│ │9000│ │
              │ └────┘ └───┘ └───┘ │
              └─────────────────────┘
```

**最低部署配置：**
- CPU: 2 核
- 内存: 4 GB
- 磁盘: 50 GB SSD
- 带宽: 5 Mbps

## 5. 安全架构

| 环节 | 策略 |
|------|------|
| 传输 | HTTPS + TLS 1.2+ |
| 认证 | JWT + 微信 OpenID 双因子 |
| 授权 | RBAC 角色权限模型 |
| 数据 | 敏感字段加密存储、SQL 参数化 |
| 接口 | 限流（令牌桶）、签名校验 |
| 日志 | 操作审计日志、异常告警 |

## 6. 技术选型决策记录

| 决策 | 选择 | 理由 |
|------|------|------|
| 小程序框架 | 微信原生 | 性能最优，无需跨端适配 |
| 管理后台 | Vue 3 + Element Plus | 生态成熟，表格/表单组件丰富 |
| 后端框架 | Spring Boot 3 | Java 生态主流，团队熟悉 |
| ORM | MyBatis-Plus | 灵活 SQL，复杂查询友好 |
| 缓存 | Redis | 会话管理 + 热数据缓存 |
| 文件存储 | MinIO | 兼容 S3，可后续迁 OSS |
| API 风格 | RESTful | 简洁，前后端分离友好 |
