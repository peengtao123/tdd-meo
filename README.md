# TDD-MEO 微服务基础设施

## 📋 项目简介

基于 **Spring Cloud Alibaba** 构建的微服务基础设施平台,提供完整的微服务核心能力:
- 🔐 **认证授权**: JWT Token + Spring Security + Redis
- 🚪 **API 网关**: Spring Cloud Gateway + 全局过滤器
- 🛡️ **限流熔断**: Sentinel 流量控制与服务降级
- 📝 **服务注册发现**: Nacos 配置中心与服务治理
- 🔍 **链路追踪**: Sleuth + Zipkin(可选)

## 🏗️ 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.0 | 核心框架 |
| Spring Cloud | 2023.0.0 | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.0 | 阿里微服务套件 |
| JDK | 17+ | Java 运行环境 |
| Nacos | 2.3.0 | 服务注册与配置中心 |
| Sentinel | 1.8.6 | 限流熔断降级 |
| Gateway | - | API 网关 |
| Redis | 7.x | 缓存与 Token 存储 |
| MySQL | 8.0 | 关系型数据库 |
| MyBatis Plus | 3.5.5 | ORM 框架 |
| JWT (JJWT) | 0.12.3 | Token 生成与验证 |

## 📦 模块结构

```
tdd-meo/
├── tdd-common/              # 公共模块(工具类、异常处理、响应封装)
│   ├── result/              # 统一响应封装
│   ├── exception/           # 全局异常处理
│   ├── util/                # 工具类(JWT、Redis等)
│   └── constant/            # 常量定义
├── tdd-auth/                # 认证授权服务(端口: 8081)
│   ├── controller/          # 登录、登出、Token刷新接口
│   ├── service/             # 认证业务逻辑
│   ├── entity/              # 用户实体
│   └── mapper/              # 数据访问层
├── tdd-gateway/             # API 网关服务(端口: 8080)
│   ├── filter/              # 全局过滤器(JWT验证)
│   └── config/              # 跨域配置
├── tdd-user-service/        # 用户服务示例(端口: 8082)
│   └── controller/          # 业务接口示例
└── docker-compose.yml       # 基础设施编排文件
```

## 🚀 快速开始

### 前置要求

- ✅ JDK 17+
- ✅ Maven 3.6+
- ✅ Docker & Docker Compose
- ✅ IDE (IntelliJ IDEA / Eclipse)

### 1. 启动基础设施

```bash
# 启动 Nacos、MySQL、Redis、Sentinel
docker-compose up -d

# 查看服务状态
docker-compose ps
```

**访问地址:**
- Nacos 控制台: http://localhost:8848/nacos (nacos/nacos)
- Sentinel 控制台: http://localhost:8080 (sentinel/sentinel)
- MySQL: localhost:3306 (root/root)
- Redis: localhost:6379

### 2. 初始化数据库

```bash
# 连接 MySQL 并执行初始化脚本
mysql -h localhost -u root -proot < tdd-auth/src/main/resources/schema.sql
```

### 3. 编译项目

```bash
# 在项目根目录执行
mvn clean install -DskipTests
```

### 4. 启动微服务

**按顺序启动以下服务:**

```bash
# 1. 启动认证服务
cd tdd-auth
mvn spring-boot:run

# 2. 启动网关服务
cd tdd-gateway
mvn spring-boot:run

# 3. 启动用户服务(示例)
cd tdd-user-service
mvn spring-boot:run
```

或使用 IDE 直接运行各模块的 `Application` 主类。

## 📡 API 接口说明

### 认证服务 (http://localhost:8081)

#### 1. 用户登录
```http
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**响应:**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 7200,
    "userId": 1,
    "username": "admin"
  }
}
```

#### 2. 刷新 Token
```http
POST /auth/refresh?refreshToken={your_refresh_token}
```

#### 3. 用户登出
```http
POST /auth/logout
Authorization: Bearer {access_token}
```

#### 4. 验证 Token
```http
GET /auth/validate
Authorization: Bearer {access_token}
```

### 网关服务 (http://localhost:8080)

网关会自动转发请求到后端服务,所有请求需携带 Token(白名单除外)。

#### 访问用户服务
```http
GET /api/user/current
Authorization: Bearer {access_token}
```

#### 获取用户详情
```http
GET /api/user/1
Authorization: Bearer {access_token}
```

### 白名单路径(无需 Token)
- `/auth/login` - 登录接口
- `/auth/refresh` - 刷新 Token
- `/actuator/health` - 健康检查

## 🔧 核心功能说明

### 1. JWT Token 管理

**Token 类型:**
- **Access Token**: 有效期 2 小时,用于接口访问
- **Refresh Token**: 有效期 7 天,用于刷新 Access Token

**存储机制:**
- Token 存储在 Redis 中,支持主动失效
- 登出时将 Token 加入黑名单,防止重用

### 2. 网关鉴权流程

```
客户端请求 → Gateway → AuthGlobalFilter
                    ↓
            检查白名单?
            ├─ 是 → 直接放行
            └─ 否 → 验证 JWT Token
                    ├─ 有效 → 添加用户信息到 Header → 转发到下游服务
                    └─ 无效 → 返回 401 未认证
```

### 3. 限流配置(Sentinel)

在 Sentinel 控制台配置限流规则:
- **QPS 限流**: 限制每秒请求数
- **线程数限流**: 限制并发线程数
- **热点参数限流**: 针对特定参数限流

### 4. 服务发现与配置

所有服务自动注册到 Nacos,支持:
- 动态路由配置
- 配置实时更新
- 服务健康检查

## 🗄️ 数据库设计

### RBAC 权限模型

```sql
sys_user          -- 用户表
sys_role          -- 角色表
sys_permission    -- 权限表
sys_user_role     -- 用户-角色关联
sys_role_permission -- 角色-权限关联
```

## 🧪 测试指南

### 单元测试

```bash
# 运行所有测试
mvn test

# 运行指定模块测试
mvn test -pl tdd-auth
```

### Postman 测试集合

导入 Postman 集合文件(待生成),包含所有接口测试用例。

## 📊 监控与运维

### Sentinel 监控

访问 http://localhost:8080 查看:
- 实时流量监控
- 限流规则管理
- 熔断降级状态

### 日志收集

所有服务统一日志格式:
```
2024-01-01 12:00:00 [main] INFO  c.t.m.a.AuthService - 用户登录成功: userId=1
```

### 链路追踪(可选)

集成 Sleuth + Zipkin:
```yaml
spring.zipkin.base-url: http://localhost:9411
spring.sleuth.sampler.probability: 1.0
```

## ⚙️ 配置说明

### Nacos 配置中心

在 Nacos 控制台创建配置文件:
- `tdd-auth-dev.yaml` - 认证服务配置
- `tdd-gateway-dev.yaml` - 网关配置
- `tdd-user-service-dev.yaml` - 用户服务配置

### 环境变量

```bash
# JWT 密钥(生产环境建议使用环境变量)
export JWT_SECRET="your-secret-key-here"

# Nacos 地址
export NACOS_SERVER_ADDR="localhost:8848"
```

## 🐛 常见问题

### 1. Nacos 连接失败
```bash
# 检查 Nacos 是否启动
docker-compose ps nacos

# 查看日志
docker-compose logs nacos
```

### 2. Token 验证失败
- 检查 Redis 是否正常运行
- 确认 Token 未过期
- 验证 JWT 密钥配置一致

### 3. 服务注册失败
- 检查 Nacos 地址配置
- 确认网络连通性
- 查看服务启动日志

## 📝 开发规范

### 代码规范
- 使用 Lombok 简化代码
- 统一异常处理(`GlobalExceptionHandler`)
- 统一响应格式(`Result<T>`)

### Git 提交规范
```
feat: 新功能
fix: 修复 Bug
docs: 文档更新
style: 代码格式调整
refactor: 重构
test: 测试相关
chore: 构建/工具链变更
```

## 🔮 后续规划

- [ ] 集成 Seata 分布式事务
- [ ] 集成 Prometheus + Grafana 监控
- [ ] 实现 OAuth2.0 第三方登录
- [ ] 添加消息队列(RocketMQ/Kafka)
- [ ] 完善单元测试覆盖率
- [ ] 集成 Elasticsearch 日志检索

## 📄 License

MIT License

## 👥 贡献指南

欢迎提交 Issue 和 Pull Request!

---

**技术支持**: tdd-meo 团队  
**更新时间**: 2024-01-01
