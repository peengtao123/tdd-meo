# JMeter 性能测试使用指南

## 目录结构

```
src/test/jmeter/
└── login_test.jmx          # 登录接口性能测试脚本
```

## 快速开始

### 1. 启动应用

在运行 JMeter 测试之前,确保你的 Spring 应用正在运行:

```bash
mvn jetty:run
# 或
mvn tomcat7:run
```

应用应该运行在 `http://localhost:8080`

### 2. 运行 JMeter 测试

#### 方式一: 使用 Maven 命令(推荐)

```bash
# 运行性能测试并生成报告
mvn verify -Djmeter

# 或者指定特定参数
mvn verify -Dthreads=50 -Drampup=10 -Dloopcount=20
```

测试完成后,报告将生成在:
- **CSV 结果**: `target/jmeter/results/`
- **HTML 报告**: `target/jmeter/reports/`

#### 方式二: 使用 JMeter GUI

1. 打开 JMeter GUI
2. 打开 `src/test/jmeter/login_test.jmx`
3. 点击绿色启动按钮运行
4. 查看监听器中的结果

### 3. 查看测试报告

#### 方式一: 直接查看 HTML 报告

打开 HTML 报告:

```bash
# Windows
start target\jmeter\reports\index.html

# Mac/Linux
open target/jmeter/reports/index.html
```

报告包含:
- 响应时间图表
- 吞吐量统计
- 错误率分析
- 百分位值分布

#### 方式二: 通过 Maven Site 查看(推荐)

Maven Site 集成了 JMeter 报告、单元测试报告等项目文档:

```bash
# 生成项目站点
mvn site

# 打开站点首页
# Windows
start target\site\index.html

# Mac/Linux
open target/site/index.html
```

在站点导航中点击 "JMeter 性能测试报告" 即可查看。

## 配置说明

### Maven 插件配置

在 `pom.xml` 中已配置 JMeter 插件:

```xml
<propertiesUser>
    <threads>10</threads>        # 并发用户数
    <rampup>5</rampup>           # 启动时间(秒)
    <loopcount>5</loopcount>     # 循环次数
    <server>localhost</server>   # 服务器地址
    <port>8080</port>            # 服务器端口
</propertiesUser>
```

### 命令行覆盖参数

```bash
# 增加并发用户数
mvn verify -Dthreads=100

# 调整启动时间
mvn verify -Drampup=20

# 修改循环次数
mvn verify -Dloopcount=50

# 组合使用
mvn verify -Dthreads=50 -Drampup=10 -Dloopcount=20
```

## 测试场景示例

### 场景 1: 基准测试(少量用户)

```bash
mvn verify -Dthreads=5 -Drampup=2 -Dloopcount=10
```

**目的**: 验证接口功能正常,获取基线性能数据

### 场景 2: 负载测试(中等并发)

```bash
mvn verify -Dthreads=50 -Drampup=10 -Dloopcount=20
```

**目的**: 模拟正常业务高峰期的负载情况

### 场景 3: 压力测试(高并发)

```bash
mvn verify -Dthreads=200 -Drampup=30 -Dloopcount=50
```

**目的**: 测试系统极限承载能力,发现性能瓶颈

### 场景 4: 稳定性测试(长时间运行)

修改 `login_test.jmx`,启用调度器:
- 设置 Duration: 300 (5分钟)
- 设置 Loop Count: Forever

```bash
mvn verify -Dthreads=20 -Drampup=5
```

## 关键性能指标

在报告中关注以下指标:

| 指标 | 说明 | 优秀标准 | 良好标准 | 需要优化 |
|------|------|----------|----------|----------|
| **平均响应时间** | Average | < 200ms | < 500ms | > 1s |
| **90%响应时间** | 90% Line | < 300ms | < 800ms | > 1.5s |
| **错误率** | Error % | 0% | < 0.5% | > 1% |
| **吞吐量** | Throughput | > 100/s | > 50/s | < 20/s |

## 自定义测试脚本

### 创建新的测试脚本

1. 使用 JMeter GUI 创建 `.jmx` 文件
2. 保存到 `src/test/jmeter/` 目录
3. Maven 会自动执行该目录下的所有 `.jmx` 文件

### 参数化测试数据

创建 CSV 文件 `src/test/jmeter/users.csv`:

```csv
username,password
user1,pass1
user2,pass2
user3,pass3
```

在 JMeter 脚本中添加:
- CSV Data Set Config
- 使用变量 `${username}`, `${password}`

### 添加断言

确保接口返回正确:

1. 添加 **Response Assertion**
2. 检查响应码: 200
3. 检查响应内容: 包含 "success"

## 常见问题

### Q1: Maven 找不到 JMeter 插件

**解决**: 确保已添加插件仓库到 `pom.xml`:

```xml
<pluginRepositories>
    <pluginRepository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </pluginRepository>
</pluginRepositories>
```

### Q2: 测试失败但想继续构建

**解决**: 在 `pom.xml` 中设置:

```xml
<ignoreResultFailures>true</ignoreResultFailures>
```

### Q3: 如何跳过 JMeter 测试

```bash
mvn install -Djmeter.skip=true
```

### Q4: 测试结果在哪里

- **CSV 原始数据**: `target/jmeter/results/*.csv`
- **HTML 报告**: `target/jmeter/reports/index.html`

## 最佳实践

1. ✅ **逐步增加负载**: 从少量用户开始,逐步增加
2. ✅ **监控服务器资源**: 同时监控 CPU、内存、数据库
3. ✅ **多次运行取平均**: 避免单次测试的偶然性
4. ✅ **清理测试数据**: 测试后清理生成的测试账号
5. ❌ **不要在生产环境测试**: 除非有充分准备和监控
6. ❌ **不要只看平均值**: 关注百分位值(P90, P95, P99)

## 进阶配置

### 分布式测试

配置多台机器同时压测,修改 `jmeter.properties`:

```properties
remote_hosts=192.168.1.100:1099,192.168.1.101:1099
```

### 自定义报告模板

修改 JMeter 报告生成配置,添加自定义图表。

### CI/CD 集成

在 Jenkins/GitLab CI 中集成:

```yaml
test:performance:
  script:
    - mvn verify -Dthreads=50 -Drampup=10
  artifacts:
    paths:
      - target/jmeter/reports/
```

## 参考资料

- [JMeter 官方文档](https://jmeter.apache.org/)
- [jmeter-maven-plugin GitHub](https://github.com/jmeter-maven-plugin/jmeter-maven-plugin)
- [性能测试最佳实践](https://jmeter.apache.org/usermanual/best-practices.html)
