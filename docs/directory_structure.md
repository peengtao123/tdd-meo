# 项目目录结构说明

## ✅ 正确的目录结构

```
tdd-meo/
├── tdd-common/              # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/tdd/meo/common/
│       ├── result/          # 统一响应封装
│       ├── exception/       # 异常处理
│       ├── util/            # 工具类
│       ├── constant/        # 常量定义
│       └── dto/             # 数据传输对象
│
├── tdd-auth/                # 认证授权服务
│   ├── pom.xml
│   └── src/main/java/com/tdd/meo/auth/
│       ├── controller/      # 控制器层
│       ├── service/         # 服务层
│       ├── entity/          # 实体类
│       ├── mapper/          # 数据访问层
│       └── dto/             # 数据传输对象
│
├── tdd-gateway/             # API 网关服务
│   ├── pom.xml
│   └── src/main/java/com/tdd/meo/gateway/
│       ├── filter/          # 过滤器
│       └── config/          # 配置类
│
├── tdd-user-service/        # 用户服务示例
│   ├── pom.xml
│   └── src/main/java/com/tdd/meo/userservice/
│       ├── controller/      # 控制器层
│       └── entity/          # 实体类
│
├── docker-compose.yml       # Docker 编排
├── README.md                # 项目说明
├── postman_collection.json  # Postman 测试
└── docs/                    # 文档目录
    ├── architecture_design.md
    ├── quick_start.md
    ├── implementation_summary.md
    └── delivery_checklist.md
```

## 🧹 已清理的问题

之前由于 `mkdir -p` 命令在 Windows PowerShell 中路径解析问题,产生了一些错误的空目录(如 `tdd-authsrcmainjavacomtddmeoauth`),这些目录已经被全部清理。

**当前状态:** ✅ 所有空目录已清理,目录结构正常

## 📂 各模块文件清单

### tdd-common (公共模块)
```
tdd-common/src/main/java/com/tdd/meo/common/
├── result/
│   ├── Result.java              # 统一响应结果
│   └── ResultCode.java          # 响应码枚举
├── exception/
│   ├── BusinessException.java   # 业务异常
│   └── GlobalExceptionHandler.java # 全局异常处理器
├── util/
│   └── JwtUtil.java             # JWT 工具类
├── constant/
│   └── Constants.java           # 常量定义
└── dto/
    └── PageResult.java          # 分页结果封装
```

### tdd-auth (认证服务)
```
tdd-auth/src/main/java/com/tdd/meo/auth/
├── AuthApplication.java         # 启动类
├── controller/
│   └── AuthController.java      # 认证控制器
├── service/
│   └── AuthService.java         # 认证服务
├── entity/
│   └── User.java                # 用户实体
├── mapper/
│   └── UserMapper.java          # 用户 Mapper
└── dto/
    ├── LoginRequest.java        # 登录请求
    └── LoginResponse.java       # 登录响应
```

### tdd-gateway (网关服务)
```
tdd-gateway/src/main/java/com/tdd/meo/gateway/
├── GatewayApplication.java      # 启动类
├── filter/
│   └── AuthGlobalFilter.java    # JWT 验证过滤器
└── config/
    └── CorsConfig.java          # 跨域配置
```

### tdd-user-service (用户服务)
```
tdd-user-service/src/main/java/com/tdd/meo/userservice/
├── UserServiceApplication.java  # 启动类
├── controller/
│   └── UserController.java      # 用户控制器
└── entity/
    └── UserInfo.java            # 用户信息实体
```

## 🎯 总结

- ✅ **空目录已全部清理**
- ✅ **目录结构符合 Maven 标准规范**
- ✅ **所有源代码文件均在正确位置**
- ✅ **可以正常编译和运行**

如有任何目录结构问题,请参考本文档。
