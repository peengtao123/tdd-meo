# 快速开始指南

## 🎯 5分钟快速体验

### 第一步: 启动基础设施 (1分钟)

```bash
# 在项目根目录执行
docker-compose up -d

# 等待所有服务启动完成(约30秒)
docker-compose ps
```

**验证服务状态:**
- ✅ Nacos: http://localhost:8848/nacos (账号: nacos/nacos)
- ✅ MySQL: `mysql -h localhost -u root -proot`
- ✅ Redis: `redis-cli ping` → PONG
- ✅ Sentinel: http://localhost:8080 (账号: sentinel/sentinel)

### 第二步: 初始化数据库 (1分钟)

```bash
# Windows PowerShell
Get-Content tdd-auth\src\main\resources\schema.sql | mysql -h localhost -u root -proot

# Linux/Mac
mysql -h localhost -u root -proot < tdd-auth/src/main/resources/schema.sql
```

**验证数据:**
```sql
USE tdd_auth;
SELECT * FROM sys_user;
-- 应该看到 admin 和 user 两条记录
```

### 第三步: 编译项目 (2分钟)

```bash
# 在项目根目录执行
mvn clean install -DskipTests

# 预计耗时: 1-2分钟(首次需要下载依赖)
```

### 第四步: 启动微服务 (1分钟)

**方式一: 使用 Maven 命令**

打开 **3个终端窗口**,分别执行:

```bash
# 终端1: 启动认证服务
cd tdd-auth
mvn spring-boot:run

# 终端2: 启动网关服务
cd tdd-gateway
mvn spring-boot:run

# 终端3: 启动用户服务
cd tdd-user-service
mvn spring-boot:run
```

**方式二: 使用 IDE**

在 IntelliJ IDEA 中:
1. 打开项目
2. 找到三个 Application 主类
3. 依次运行:
   - `AuthApplication` (端口 8081)
   - `GatewayApplication` (端口 8080)
   - `UserServiceApplication` (端口 8082)

### 第五步: 测试接口 (1分钟)

#### 方法一: 使用 curl

```bash
# 1. 登录获取 Token
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 响应示例:
# {
#   "code": 200,
#   "message": "登录成功",
#   "data": {
#     "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
#     "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
#     ...
#   }
# }

# 2. 复制 accessToken,访问受保护接口
curl -X GET http://localhost:8080/api/user/current \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"

# 响应示例:
# {
#   "code": 200,
#   "data": {
#     "userId": 1,
#     "username": "admin",
#     "nickname": "测试用户",
#     ...
#   }
# }
```

#### 方法二: 使用 Postman

1. 导入 `postman_collection.json` 文件
2. 执行 "用户登录" 请求
3. 复制响应中的 `accessToken` 和 `refreshToken`
4. 设置环境变量:
   - `accessToken`: 粘贴 Access Token
   - `refreshToken`: 粘贴 Refresh Token
5. 执行其他请求

#### 方法三: 使用浏览器插件

推荐安装 **Talend API Tester** 或 **Restlet Client**

## 🔍 验证清单

完成以上步骤后,检查以下项:

- [ ] Docker 容器全部运行中 (`docker-compose ps`)
- [ ] Nacos 控制台可访问,看到 3 个服务注册
- [ ] 登录接口返回 200 状态码
- [ ] 获取用户信息接口返回用户数据
- [ ] 不带 Token 访问接口返回 401

## 🐛 常见问题排查

### 问题1: Docker 容器启动失败

```bash
# 查看日志
docker-compose logs nacos
docker-compose logs mysql

# 重新启动
docker-compose restart nacos
```

### 问题2: Maven 编译失败

```bash
# 清理缓存重新构建
mvn clean
mvn dependency:purge-local-repository
mvn install -DskipTests
```

### 问题3: 服务注册失败

**检查项:**
1. Nacos 是否正常运行?
2. 配置文件中的 `server-addr` 是否正确?
3. 防火墙是否阻止了 8848 端口?

```bash
# 测试 Nacos 连通性
telnet localhost 8848
```

### 问题4: Token 验证失败

**可能原因:**
- Token 已过期(2小时)
- Redis 连接失败
- JWT 密钥不一致

**解决方案:**
```bash
# 检查 Redis 连接
redis-cli ping

# 重新登录获取新 Token
curl -X POST http://localhost:8081/auth/login ...
```

## 📊 监控面板

启动后可访问以下监控页面:

| 服务 | 地址 | 说明 |
|------|------|------|
| Nacos | http://localhost:8848/nacos | 服务注册与配置管理 |
| Sentinel | http://localhost:8080 | 流量监控与限流规则 |
| Gateway Actuator | http://localhost:8080/actuator/gateway/routes | 路由信息 |

## 🎓 下一步学习

1. **阅读架构文档**: `docs/architecture_design.md`
2. **查看 API 文档**: README.md 中的接口说明
3. **修改配置**: 尝试在 Nacos 控制台修改配置
4. **配置限流**: 在 Sentinel 控制台添加限流规则
5. **扩展服务**: 参考 `tdd-user-service` 创建新服务

## 💡 进阶玩法

### 动态配置刷新

1. 在 Nacos 控制台修改 `tdd-gateway-dev.yaml`
2. 添加新的路由规则
3. Gateway 自动生效,无需重启

### 限流测试

1. 访问 Sentinel 控制台
2. 为 `/api/user/current` 添加 QPS=1 的限流规则
3. 快速刷新浏览器,观察限流效果

### 服务熔断

1. 停止 `tdd-user-service`
2. 通过网关访问用户接口
3. 观察熔断降级响应

---

**恭喜!** 🎉 您已成功搭建微服务基础设施!

如有问题,请查阅:
- 📖 完整文档: `README.md`
- 🏗️ 架构设计: `docs/architecture_design.md`
- 🧪 测试集合: `postman_collection.json`
