# 微服务基础设施架构设计文档

## 1. 系统架构总览

### 1.1 整体架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        Client (Web/Mobile)                   │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTPS
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (8080)                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │ Auth Filter  │  │ Rate Limiter │  │  CORS Config     │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└──────────┬─────────────────────┬────────────────────────────┘
           │                     │
    ┌──────▼──────┐      ┌──────▼──────────┐
    │ Auth Service│      │ User Service    │
    │   (8081)    │      │   (8082)        │
    └──────┬──────┘      └──────┬──────────┘
           │                     │
           └──────────┬──────────┘
                      ▼
         ┌────────────────────────┐
         │   Nacos Cluster        │
         │  (Service Discovery)   │
         └────────────────────────┘
                      │
         ┌────────────┼────────────┐
         ▼            ▼            ▼
      ┌──────┐   ┌────────┐   ┌────────┐
      │MySQL │   │ Redis  │   │Sentinel│
      └──────┘   └────────┘   └────────┘
```

### 1.2 技术栈选型理由

| 技术 | 选型理由 |
|------|---------|
| **Spring Cloud Alibaba** | 阿里开源,中文文档完善,社区活跃,与 Spring Cloud 无缝集成 |
| **Nacos** | 同时提供服务注册和配置中心,简化架构,支持动态配置刷新 |
| **Sentinel** | 丰富的流量控制场景,实时监控 Dashboard,规则持久化支持 |
| **Gateway** | 基于 WebFlux,性能优异,过滤器链机制灵活 |
| **JWT** | 无状态认证,适合微服务架构,减轻服务端压力 |
| **Redis** | 高性能 KV 存储,支持 Token 黑名单、限流计数器 |

## 2. 核心模块设计

### 2.1 认证授权模块 (tdd-auth)

#### 2.1.1 认证流程

```
用户登录请求
    ↓
验证用户名密码
    ↓
生成 Access Token (2h) + Refresh Token (7d)
    ↓
存入 Redis (key: token:access:{userId})
    ↓
返回 Token 给客户端
```

#### 2.1.2 Token 刷新机制

```
客户端携带 Refresh Token 请求
    ↓
验证 Refresh Token 有效性
    ↓
检查 Redis 中是否存在
    ↓
生成新的 Access Token
    ↓
更新 Redis 中的 Access Token
    ↓
返回新 Token
```

#### 2.1.3 登出机制

```
客户端请求登出
    ↓
从 Redis 删除 Access/Refresh Token
    ↓
将 Token 加入黑名单 (有效期=剩余时间)
    ↓
返回登出成功
```

### 2.2 API 网关模块 (tdd-gateway)

#### 2.2.1 请求处理流程

```
客户端请求
    ↓
CORS 跨域处理
    ↓
AuthGlobalFilter (JWT 验证)
    ├─ 白名单路径 → 直接放行
    └─ 非白名单 → 验证 Token
        ├─ 有效 → 添加用户信息到 Header → 路由转发
        └─ 无效 → 返回 401
    ↓
Sentinel 限流过滤
    ↓
负载均衡转发到下游服务
```

#### 2.2.2 路由配置策略

**动态路由:** 从 Nacos 配置中心读取路由规则,支持热更新

**路由示例:**
```yaml
routes:
  - id: tdd-auth
    uri: lb://tdd-auth
    predicates:
      - Path=/auth/**
  
  - id: tdd-user-service
    uri: lb://tdd-user-service
    predicates:
      - Path=/api/user/**
    filters:
      - StripPrefix=1
```

### 2.3 限流熔断模块 (Sentinel)

#### 2.3.1 限流策略

| 策略 | 说明 | 应用场景 |
|------|------|---------|
| **QPS 限流** | 限制每秒请求数 | 防止接口被刷 |
| **线程数限流** | 限制并发线程数 | 保护慢接口 |
| **热点参数限流** | 针对特定参数限流 | 防止热点数据冲击 |
| **系统自适应限流** | 根据系统负载自动调整 | 整体保护 |

#### 2.3.2 熔断降级规则

```
异常比例 > 50% 且 最小请求数 >= 10
    ↓
触发熔断 (打开状态)
    ↓
等待 10s (半开状态)
    ↓
尝试放行少量请求
    ├─ 成功 → 关闭熔断
    └─ 失败 → 继续熔断
```

## 3. 数据库设计

### 3.1 RBAC 权限模型 ER 图

```
sys_user (1) ────── (N) sys_user_role (N) ────── (1) sys_role
                                                 (1) ────── (N) sys_role_permission (N) ────── (1) sys_permission
```

### 3.2 表结构设计

#### sys_user (用户表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名(唯一) |
| password | VARCHAR(100) | BCrypt 加密密码 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| status | TINYINT | 状态(0禁用 1启用) |

#### sys_role (角色表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| role_code | VARCHAR(50) | 角色编码(唯一) |
| role_name | VARCHAR(100) | 角色名称 |

#### sys_permission (权限表)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| permission_code | VARCHAR(100) | 权限编码(唯一) |
| permission_name | VARCHAR(100) | 权限名称 |
| resource_type | VARCHAR(20) | 资源类型(MENU/BUTTON/API) |

## 4. 安全设计

### 4.1 JWT Token 安全

**密钥管理:**
- 使用 HMAC-SHA256 算法
- 密钥长度 >= 256 bits
- 生产环境通过环境变量注入

**Token 结构:**
```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "userId": 1,
    "username": "admin",
    "tokenType": "access",
    "iat": 1704067200,
    "exp": 1704074400
  }
}
```

### 4.2 防护措施

| 攻击类型 | 防护方案 |
|---------|---------|
| **SQL 注入** | MyBatis 预编译语句 |
| **XSS 攻击** | 输入参数校验 + 输出转义 |
| **CSRF 攻击** | JWT 无状态认证天然免疫 |
| **重放攻击** | Token 时效性 + 黑名单机制 |
| **暴力破解** | Sentinel 限流 + 账户锁定 |

## 5. 高可用设计

### 5.1 服务冗余

- **Nacos 集群**: 至少 3 节点,保证注册中心高可用
- **MySQL 主从**: 读写分离,故障自动切换
- **Redis 哨兵**: 主从复制,自动故障转移
- **Gateway 多实例**: Nginx 负载均衡

### 5.2 容错机制

**服务降级:**
```java
@SentinelResource(value = "getUser", fallback = "getUserFallback")
public Result<User> getUser(Long id) {
    // 正常逻辑
}

public Result<User> getUserFallback(Long id, Throwable ex) {
    return Result.fail("服务繁忙,请稍后重试");
}
```

**超时控制:**
```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 3000
        readTimeout: 5000
```

## 6. 监控与运维

### 6.1 监控指标

| 指标 | 工具 | 说明 |
|------|------|------|
| **JVM 监控** | Actuator + Prometheus | 堆内存、GC 次数 |
| **接口 QPS** | Sentinel Dashboard | 实时流量统计 |
| **响应时间** | Sleuth + Zipkin | P95/P99 延迟 |
| **错误率** | ELK Stack | 异常日志聚合 |

### 6.2 日志规范

**统一日志格式:**
```
%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

**关键日志点:**
- 用户登录/登出
- Token 刷新
- 权限校验失败
- 业务异常

## 7. 性能优化

### 7.1 缓存策略

| 数据类型 | 缓存方案 | TTL |
|---------|---------|-----|
| **用户信息** | Redis String | 30min |
| **权限列表** | Redis Hash | 1h |
| **Token** | Redis String | 2h/7d |
| **限流计数** | Redis String | 1s |

### 7.2 数据库优化

- 索引优化: 高频查询字段建立索引
- 分页查询: 使用 MyBatis Plus 分页插件
- 连接池: HikariCP (最大连接数 20)

## 8. 部署架构

### 8.1 开发环境

```
本地开发 → Docker Compose (单机)
```

### 8.2 生产环境

```
Kubernetes Cluster
├── Ingress Controller (Nginx)
├── Gateway (3 replicas)
├── Auth Service (2 replicas)
├── User Service (2 replicas)
├── Nacos Cluster (3 nodes)
├── MySQL Master-Slave
└── Redis Sentinel (3 nodes)
```

## 9. 扩展性设计

### 9.1 新增业务服务

**步骤:**
1. 创建新模块,继承父 POM
2. 引入 `tdd-common` 依赖
3. 配置 Nacos 注册发现
4. 在 Gateway 配置路由规则
5. 实现业务逻辑

**示例:**
```yaml
# Gateway 新增路由
- id: tdd-order-service
  uri: lb://tdd-order-service
  predicates:
    - Path=/api/order/**
```

### 9.2 第三方集成

**消息队列:** 引入 Spring Cloud Stream + RocketMQ
**搜索引擎:** 集成 Elasticsearch + Logstash
**对象存储:** 接入 MinIO / OSS

## 10. 总结

本架构设计实现了:
- ✅ 统一的认证授权机制
- ✅ 灵活的 API 网关路由
- ✅ 完善的限流熔断保护
- ✅ 可扩展的微服务治理体系

**下一步优化方向:**
- 分布式事务 (Seata)
- 服务网格 (Istio)
- AIOps 智能运维
