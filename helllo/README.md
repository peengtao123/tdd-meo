# tdd-meo

基于 Spring Boot 4.0.6 构建的演示项目，展示 TDD（测试驱动开发）实践、分布式锁实现及基础 CRUD 业务逻辑。

## 📋 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [核心功能](#核心功能)
- [快速开始](#快速开始)
- [API 接口说明](#api-接口说明)
- [架构设计](#架构设计)
- [测试指南](#测试指南)
- [环境配置](#环境配置)
- [常见问题](#常见问题)

## 🎯 项目简介

**tdd-meo** 是一个基于 Spring Boot 框架构建的演示项目，旨在展示：

- ✅ **TDD 实践**：通过单元测试驱动开发流程
- 🔒 **分布式锁**：基于 ZooKeeper + Curator 的分布式协调方案
- 💾 **数据持久化**：MyBatis + H2 数据库集成
- 📄 **分页查询**：PageHelper 插件支持
- 🚀 **缓存机制**：Spring Cache 集成

### 适用场景

- 学习 Spring Boot 分层架构设计
- 理解分布式锁的实现原理
- 掌握 MyBatis 数据访问层开发
- 实践 TDD 开发模式

## 🛠️ 技术栈

### 核心技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 4.0.6 | 应用框架 |
| Maven | 3.x+ | 构建工具 |

### 数据层

| 技术 | 版本 | 说明 |
|------|------|------|
| MyBatis | 4.0.1 | ORM 框架 |
| H2 Database | Latest | 内存数据库（开发环境） |
| PageHelper | 2.1.0 | 分页插件 |

### 分布式协调

| 技术 | 版本 | 说明 |
|------|------|------|
| ZooKeeper | 3.9.2 | 分布式协调服务 |
| Curator Framework | 5.6.0 | ZooKeeper 客户端 |

### 其他组件

| 技术 | 说明 |
|------|------|
| Lombok | 简化 Java 代码 |
| Spring Cache | 缓存抽象层 |
| Docker Compose | 容器编排 |

## ✨ 核心功能

### 1. 用户管理模块

提供完整的用户 CRUD 操作：

- ➕ 创建用户
- 🔍 查询用户（支持分页）
- ✏️ 更新用户信息
- ❌ 删除用户

### 2. 分布式锁

基于 ZooKeeper 实现的分布式锁：

- 🔐 互斥锁保证资源安全访问
- ⏱️ 支持超时自动释放
- 🔄 可重入锁机制
- 📝 提供使用示例

### 3. 分页查询

集成 PageHelper 实现高效分页：

- 📊 支持多数据库方言
- 🔢 智能分页参数处理
- 📦 统一分页结果封装

### 4. 缓存支持

Spring Cache 集成：

- 💨 提升查询性能
- 🔄 自动缓存失效
- 🔧 灵活的缓存策略

## 🚀 快速开始

### 前置要求

确保已安装以下软件：

- ☕ JDK 17 或更高版本
- 🏗️ Maven 3.6+
- 🐳 Docker & Docker Compose（可选，用于运行 ZooKeeper）
- 💻 IDE（推荐 IntelliJ IDEA）

### 步骤 1：克隆项目

```bash
git clone <repository-url>
cd tdd-meo
```

### 步骤 2：启动依赖服务（可选）

如需使用分布式锁功能，需启动 ZooKeeper：

```bash
docker-compose up -d
```

### 步骤 3：构建项目

```bash
mvn clean package -DskipTests
```

### 步骤 4：运行应用

**方式一：使用 Maven**

```bash
mvn spring-boot:run
```

**方式二：运行 JAR 包**

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**方式三：IDE 直接运行**

在 IDE 中打开 `DemoApplication.java`，点击运行按钮。

### 步骤 5：验证服务

应用启动后，访问以下地址：

- 🌐 API 服务：`http://localhost:8080`
- 💾 H2 控制台：`http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:testdb`
  - 用户名: `sa`
  - 密码: （留空）

## 📡 API 接口说明

### 用户管理接口

#### 1. 创建用户

```http
POST /api/users
Content-Type: application/json

{
  "name": "张三",
  "email": "zhangsan@example.com",
  "age": 25
}
```

**响应：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "张三",
    "email": "zhangsan@example.com",
    "age": 25
  }
}
```

#### 2. 查询用户列表（分页）

```http
GET /api/users?pageNum=1&pageSize=10
```

**响应：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "pageNum": 1,
    "pageSize": 10,
    "total": 100,
    "pages": 10,
    "list": [...]
  }
}
```

#### 3. 查询单个用户

```http
GET /api/users/{id}
```

#### 4. 更新用户

```http
PUT /api/users/{id}
Content-Type: application/json

{
  "name": "李四",
  "email": "lisi@example.com",
  "age": 30
}
```

#### 5. 删除用户

```http
DELETE /api/users/{id}
```

## 🏗️ 架构设计

### 项目结构

```
tdd-meo/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── controller/          # 控制层
│   │   │   │   └── UserController.java
│   │   │   ├── service/             # 业务层
│   │   │   │   └── UserService.java
│   │   │   ├── mapper/              # 数据访问层
│   │   │   │   └── UserMapper.java
│   │   │   ├── entity/              # 实体类
│   │   │   │   └── User.java
│   │   │   ├── dto/                 # 数据传输对象
│   │   │   │   └── PageResult.java
│   │   │   ├── zookeeper/           # 分布式锁模块
│   │   │   │   ├── DistributedLock.java
│   │   │   │   ├── CuratorDistributedLock.java
│   │   │   │   └── DistributedLockExample.java
│   │   │   └── DemoApplication.java # 启动类
│   │   └── resources/
│   │       ├── mapper/              # MyBatis XML 映射文件
│   │       │   └── UserMapper.xml
│   │       ├── application.properties # 应用配置
│   │       └── schema.sql           # 数据库初始化脚本
│   └── test/                        # 测试代码
│       └── java/com/example/demo/
│           ├── controller/
│           │   └── UserControllerTest.java
│           └── service/
│               ├── UserServiceCacheTest.java
│               └── UserServicePageTest.java
├── docker-compose.yml               # Docker 编排文件
├── pom.xml                          # Maven 配置文件
└── README.md                        # 项目文档
```

### 分层架构

```
┌─────────────────────────────────────┐
│         Controller Layer            │  ← HTTP 请求入口
│      (UserController)               │
├─────────────────────────────────────┤
│          Service Layer              │  ← 业务逻辑处理
│       (UserService)                 │     + 缓存管理
├─────────────────────────────────────┤
│         Mapper Layer                │  ← 数据访问
│        (UserMapper)                 │
├─────────────────────────────────────┤
│        Database / Cache             │  ← 数据存储
│     (H2 / Spring Cache)            │
└─────────────────────────────────────┘
         ↕
┌─────────────────────────────────────┐
│      ZooKeeper Cluster              │  ← 分布式协调
│    (Distributed Lock)               │
└─────────────────────────────────────┘
```

## 🧪 测试指南

### 运行所有测试

```bash
mvn test
```

### 运行特定测试类

```bash
mvn test -Dtest=UserControllerTest
```

### 测试覆盖模块

| 测试类 | 测试内容 |
|--------|----------|
| `UserControllerTest` | 控制器层接口测试 |
| `UserServiceCacheTest` | 缓存功能测试 |
| `UserServicePageTest` | 分页查询测试 |

### 测试最佳实践

本项目遵循 TDD（测试驱动开发）原则：

1. **先写测试**：在实现功能前编写测试用例
2. **最小实现**：仅实现使测试通过的代码
3. **重构优化**：在保证测试通过的前提下优化代码

## ⚙️ 环境配置

### 应用配置

主要配置文件：`src/main/resources/application.properties`

```properties
# 应用名称
spring.application.name=demo

# H2 数据库配置
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 控制台
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# MyBatis 配置
mybatis.mapper-locations=classpath:mapper/*.xml
mybatis.type-aliases-package=com.example.demo.entity

# 缓存配置
spring.cache.type=simple

# PageHelper 配置
pagehelper.helper-dialect=h2
pagehelper.reasonable=true
pagehelper.support-methods-arguments=true
pagehelper.params=count=countSql
```

### 切换生产数据库

如需切换到 MySQL/PostgreSQL，修改 `application.properties`：

```properties
# MySQL 示例
spring.datasource.url=jdbc:mysql://localhost:3306/your_database
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=your_password

# 修改 PageHelper 方言
pagehelper.helper-dialect=mysql
```

并在 `pom.xml` 中添加对应驱动依赖。

### Docker Compose 配置

当前 `docker-compose.yml` 包含 ZooKeeper 服务：

```yaml
version: "3.8"
services:
    zookeeper:
        image: confluentinc/cp-zookeeper:7.0.0
        container_name: zookeeper-service
```

可根据需要扩展其他服务（如 MySQL、Redis 等）。

## ❓ 常见问题

### 1. 启动时端口被占用

**问题**：`Port 8080 was already in use`

**解决**：

```properties
# 修改 application.properties
server.port=8081
```

### 2. H2 控制台无法访问

**检查**：

- 确认 `spring.h2.console.enabled=true`
- 访问路径：`http://localhost:8080/h2-console`
- JDBC URL 填写：`jdbc:h2:mem:testdb`

### 3. 分布式锁连接失败

**问题**：无法连接 ZooKeeper

**解决**：

```bash
# 启动 ZooKeeper
docker-compose up -d

# 检查容器状态
docker ps | grep zookeeper
```

### 4. MyBatis Mapper 未找到

**检查**：

- 确认 `UserMapper.xml` 位于 `src/main/resources/mapper/` 目录
- 确认配置：`mybatis.mapper-locations=classpath:mapper/*.xml`
- Mapper 接口添加 `@Mapper` 注解或在启动类添加 `@MapperScan`

### 5. 缓存不生效

**检查**：

- 确认启动类或配置类添加 `@EnableCaching`
- 确认 Service 方法添加 `@Cacheable`、`@CachePut` 或 `@CacheEvict`
- 确认调用的是 Spring 代理对象（非同类内部调用）

## 📝 开发规范

### 代码风格

- 使用 **Lombok** 简化 getter/setter/constructor
- 遵循 **Spring Boot** 标准命名规范
- 使用 **驼峰命名法**（camelCase）

### Git 提交规范

```
feat: 新功能
fix: 修复 Bug
docs: 文档更新
style: 代码格式调整
refactor: 代码重构
test: 测试相关
chore: 构建过程或辅助工具变动
```

### 分支管理

- `main`：主分支，保持稳定
- `develop`：开发分支
- `feature/*`：功能分支
- `hotfix/*`：紧急修复分支

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 📧 联系方式

如有问题或建议，请通过以下方式联系：

- 📮 提交 Issue
- 💬 发送邮件至：[your-email@example.com]

## 🙏 致谢

感谢以下开源项目：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [MyBatis](https://mybatis.org/mybatis-3/)
- [ZooKeeper](https://zookeeper.apache.org/)
- [Curator](https://curator.apache.org/)
- [PageHelper](https://github.com/pagehelper/Mybatis-PageHelper)

---

**⭐ 如果这个项目对你有帮助，请给个 Star！**
