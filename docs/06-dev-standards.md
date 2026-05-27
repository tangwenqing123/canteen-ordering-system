# 06 — 开发规范与工程化

## 1. 项目结构

### 1.1 后端 (Spring Boot)

```
canteen-server/
├── pom.xml
├── src/main/java/com/canteen/
│   ├── CanteenApplication.java          # 启动类
│   │
│   ├── common/                           # 通用模块
│   │   ├── config/                       # 配置类
│   │   │   ├── SecurityConfig.java       # 安全配置
│   │   │   ├── CorsConfig.java           # 跨域配置
│   │   │   ├── RedisConfig.java          # Redis配置
│   │   │   └── MybatisPlusConfig.java    # MyBatis-Plus配置
│   │   ├── exception/                    # 异常处理
│   │   │   ├── BusinessException.java     # 业务异常
│   │   │   ├── AuthException.java         # 认证异常
│   │   │   └── GlobalExceptionHandler.java # 全局异常处理
│   │   ├── response/                     # 统一响应
│   │   │   ├── Result.java               # 响应封装
│   │   │   └── ResultCode.java           # 响应码枚举
│   │   ├── util/                         # 工具类
│   │   │   ├── JwtUtil.java              # JWT工具
│   │   │   ├── RedisUtil.java            # Redis工具
│   │   │   └── FileUtil.java             # 文件工具
│   │   └── annotation/                   # 自定义注解
│   │       └── RequireAuth.java           # 需要认证
│   │
│   ├── auth/                             # 认证模块
│   │   ├── controller/AuthController.java
│   │   ├── service/AuthService.java
│   │   ├── service/impl/AuthServiceImpl.java
│   │   └── dto/
│   │       ├── LoginRequest.java
│   │       ├── LoginResponse.java
│   │       └── SmsCodeRequest.java
│   │
│   ├── user/                             # 用户模块
│   │   ├── controller/
│   │   ├── service/
│   │   ├── dto/
│   │   ├── entity/
│   │   └── mapper/
│   │
│   ├── dish/                             # 菜品模块
│   ├── order/                            # 订单模块
│   ├── survey/                           # 问卷模块
│   ├── feedback/                         # 反馈模块
│   ├── notification/                     # 通知模块
│   ├── report/                           # 报表模块
│   └── integration/                      # 外部对接
│
├── src/main/resources/
│   ├── application.yml                   # 主配置
│   ├── application-dev.yml               # 开发环境
│   ├── application-prod.yml              # 生产环境
│   ├── mapper/                           # MyBatis XML
│   └── db/
│       └── migration/                    # 数据库迁移脚本
│           ├── V1__init_schema.sql
│           └── V2__init_data.sql
│
└── src/test/java/com/canteen/            # 测试
    ├── auth/AuthServiceTest.java
    └── order/OrderServiceTest.java
```

### 1.2 小程序

```
canteen-miniapp/
├── app.js
├── app.json
├── app.wxss
├── project.config.json
├── sitemap.json
│
├── utils/                    # 工具函数
│   ├── request.js            # 网络请求封装
│   ├── auth.js               # 认证工具
│   ├── util.js               # 通用工具
│   └── constants.js          # 常量定义
│
├── components/              # 公共组件
│   ├── dish-card/            # 菜品卡片
│   ├── spec-popup/           # 规格弹窗
│   ├── cart-bar/             # 购物车栏
│   ├── empty-state/          # 空状态
│   └── loading/              # 加载组件
│
├── pages/                    # 页面（见 05-frontend-spec.md）
│   ├── login/
│   ├── home/
│   ├── order/
│   ├── reservation/
│   ├── menu/
│   ├── survey/
│   ├── feedback/
│   └── mine/
│
└── assets/                   # 静态资源
    ├── images/
    └── icons/
```

### 1.3 管理后台

```
canteen-admin/
├── package.json
├── vite.config.js
├── index.html
│
├── src/
│   ├── main.js
│   ├── App.vue
│   ├── router/index.js
│   ├── stores/               # Pinia 状态
│   ├── api/                  # 接口请求
│   │   ├── request.js        # Axios 封装
│   │   ├── auth.js
│   │   ├── user.js
│   │   ├── dish.js
│   │   ├── order.js
│   │   └── ...
│   ├── views/                # 页面
│   ├── components/           # 公共组件
│   ├── utils/                # 工具函数
│   └── assets/               # 静态资源
│
└── public/
```

---

## 2. 编码规范

### 2.1 Java 后端

| 规范 | 说明 |
|------|------|
| 命名 | 类 PascalCase, 方法/变量 camelCase, 常量 UPPER_SNAKE |
| Controller | 仅做参数校验和调用 Service，不写业务逻辑 |
| Service | 业务逻辑唯一承载层，事务注解在 Service 方法上 |
| DTO | 入参用 XxxRequest，出参用 XxxResponse，不直接返回 Entity |
| 异常 | 业务异常抛 BusinessException，统一由 GlobalExceptionHandler 处理 |
| 日志 | 关键操作记录 info 日志，异常记录 error 日志（不含敏感信息）|
| 注释 | 类和 public 方法必须有 Javadoc，业务逻辑关键分支加行注释 |
| SQL | 禁止 SELECT *，禁止在代码中拼接 SQL |

#### Controller 模板

```java
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<OrderResponse> create(@RequestBody @Valid CreateOrderRequest request,
                                         @AuthUser UserContext user) {
        return Result.success(orderService.createOrder(user.getId(), request));
    }

    @GetMapping
    public Result<PageResult<OrderResponse>> list(@Valid OrderQueryRequest request,
                                                   @AuthUser UserContext user) {
        return Result.success(orderService.listOrders(user.getId(), request));
    }
}
```

#### Service 模板

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishSpecMapper dishSpecMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        // 1. 校验：是否已有当日订单
        // 2. 校验：菜品/规格是否存在且库存充足
        // 3. 扣减库存
        // 4. 创建订单 + 明细
        // 5. 返回
    }
}
```

### 2.2 小程序前端

| 规范 | 说明 |
|------|------|
| 命名 | 页面目录 kebab-case，组件 PascalCase，JS 变量 camelCase |
| 请求 | 统一使用 utils/request.js 封装，自动带 Token 和错误处理 |
| 样式 | 使用 rpx 单位，全局颜色变量定义在 app.wxss |
| 组件 | 可复用 UI 抽为 components，仅当前页面使用的写在页面目录 |
| 数据 | 页面数据统一在 data 中定义，修改用 setData |

### 2.3 Vue3 管理后台

| 规范 | 说明 |
|------|------|
| 组件 | SFC (script setup) |
| 状态 | Pinia，按模块分 store |
| 请求 | 统一 Axios 封装，拦截器处理 Token 和错误 |
| 样式 | SCSS，BEM 命名 |
| 类型 | TypeScript，接口返回类型必须定义 |

---

## 3. Git 工作流

### 3.1 分支策略

```
main ──────────────────────────────────────▶ 生产
  │
  ├── develop ────────────────────────────▶ 开发主分支
  │     │
  │     ├── feature/order-module ─────────▶ 功能分支
  │     ├── feature/dish-module
  │     └── feature/survey-module
  │
  ├── hotfix/fix-login-bug ───────────────▶ 紧急修复
  │
  └── release/v1.0.0 ─────────────────────▶ 发版分支
```

### 3.2 提交规范

```
<type>(<scope>): <subject>

type:
  feat:     新功能
  fix:      修复 bug
  docs:     文档变更
  style:    格式调整（不影响逻辑）
  refactor: 重构（不新增功能/不修复bug）
  test:     测试相关
  chore:    构建/工具变更

scope: auth | order | dish | survey | feedback | notification | report | user | admin

示例:
  feat(order): 实现下单接口
  fix(auth): 修复验证码校验逻辑
  docs(api): 更新接口文档
```

### 3.3 版本号

遵循 SemVer: `MAJOR.MINOR.PATCH`
- MAJOR: 不兼容变更
- MINOR: 新增功能（向下兼容）
- PATCH: Bug 修复

---

## 4. 数据库迁移

使用 Flyway 管理：

```
db/migration/
├── V1__init_schema.sql          # 初始化表结构
├── V2__init_data.sql            # 初始化数据
├── V3__add_survey_module.sql    # 新增问卷模块
└── V4__add_notification_read.sql # 新增已读记录表
```

**规则：**
- 已执行的迁移脚本不可修改
- 新变更必须新建迁移脚本
- 命名：`V{序号}__{描述}.sql`，双下划线

---

## 5. 测试策略

### 5.1 后端测试

| 层级 | 类型 | 覆盖范围 | 框架 |
|------|------|----------|------|
| Unit | 单元测试 | Service 业务逻辑 | JUnit 5 + Mockito |
| Integration | 集成测试 | Controller + DB | Spring Boot Test + H2 |
| API | 接口测试 | 完整请求链路 | Postman / Newman |

**覆盖率要求：** Service 层 ≥ 80%

#### 测试模板

```java
@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Test
    @DisplayName("创建订单 - 正常流程")
    void createOrder_success() {
        // given
        CreateOrderRequest request = new CreateOrderRequest();
        request.setMenuDate(LocalDate.of(2026, 5, 27));
        request.setMealType(2);
        request.setItems(List.of(new OrderItemRequest(1L, 1L, 1)));

        // when
        OrderResponse response = orderService.createOrder(1L, request);

        // then
        assertNotNull(response.getOrderNo());
        assertEquals(1, response.getStatus());
    }

    @Test
    @DisplayName("创建订单 - 重复下单抛异常")
    void createOrder_duplicate_throwsException() {
        // 已有当日订单 → 再次下单 → 抛 BusinessException
    }
}
```

### 5.2 前端测试

| 层级 | 类型 | 框架 |
|------|------|------|
| Unit | 组件逻辑 | Vitest |
| E2E | 关键流程 | 微信开发者工具自动化 |

---

## 6. CI/CD

### 6.1 流水线

```yaml
# .github/workflows/ci.yml 示意
stages:
  - lint          # 代码检查
  - test          # 单元测试
  - build         # 构建
  - deploy        # 部署

lint:
  - 后端: checkstyle + spotbugs
  - 前端: ESLint + Prettier

test:
  - 后端: mvn test
  - 前端: npm run test

build:
  - 后端: mvn package -DskipTests
  - 小程序: npm run build
  - 管理后台: npm run build

deploy:
  - 开发: merge to develop → 自动部署到 dev 环境
  - 生产: merge to main → 手动审批 → 部署到 prod
```

### 6.2 环境配置

| 环境 | 后端 | 管理后台 | 数据库 |
|------|------|----------|--------|
| dev | localhost:8080 | localhost:5173 | 本地 MySQL |
| staging | dev.canteen.internal | staging.canteen.internal | 测试库 |
| prod | api.canteen.com | admin.canteen.com | 生产库 |

---

## 7. 开发里程碑

| 阶段 | 内容 | 交付物 |
|------|------|--------|
| **P0 基础架构** | 项目搭建 + 数据库 + 认证 + 基础CRUD | 可运行的空壳项目 |
| **P1 核心订餐** | 菜品管理 + 菜谱 + 订餐全流程 + 预定记录 | 核心可用 |
| **P2 互动功能** | 问卷 + 反馈 + 通知 | 功能完整 |
| **P3 管理后台** | 人员管理 + 订单管理 + 消费记录 | 管理闭环 |
| **P4 数据分析** | 报表统计 + 外部对接 | 增值功能 |
| **P5 上线准备** | 性能优化 + 安全加固 + 部署 | 生产就绪 |

---

## 8. Claude Code 开发指引

### 8.1 如何使用本规范驱动开发

```
1. 读取 CLAUDE.md → 了解项目全局
2. 按 P0→P5 顺序开发，每个阶段：
   a. 参考 01-architecture.md 确认模块边界
   b. 参考 03-database-design.md 创建/修改表
   c. 参考 04-api-spec.md 实现接口
   d. 参考 05-frontend-spec.md 实现页面
   e. 按 06-dev-standards.md 规范编码
3. 每完成一个模块 → 写测试 → 提交（遵循提交规范）
```

### 8.2 Prompt 模板

```
请根据 docs/04-api-spec.md 中 [模块名] 的接口规范，
实现对应的 Controller + Service + Mapper + DTO，
遵循 docs/06-dev-standards.md 中的编码规范，
数据库表结构参考 docs/03-database-design.md。
```

### 8.3 检查清单

每个模块开发完成前，确认：

- [ ] Controller 仅做参数校验，不含业务逻辑
- [ ] Service 层有事务注解
- [ ] DTO 入参出参与 API 规范一致
- [ ] 异常使用 BusinessException
- [ ] 关键操作有日志
- [ ] 单元测试覆盖核心逻辑
- [ ] SQL 无 SELECT *，参数化查询
- [ ] 接口有权限校验
