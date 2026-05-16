# JMeter 报告集成到 Maven Site - 快速开始

## ✅ 已完成的配置

### 1. pom.xml 更新
- ✅ 添加 Maven Site 插件 (maven-site-plugin 3.12.1)
- ✅ 配置 Reporting 部分包含 JMeter 报告插件
- ✅ 添加项目信息报告插件
- ✅ 添加 Surefire 单元测试报告插件

### 2. 站点配置文件
- ✅ 创建 `src/site/site.xml` - 站点导航结构
- ✅ 创建 `src/site/xdoc/index.xml` - 站点首页

### 3. 文档更新
- ✅ 更新 `src/test/jmeter/README.md` - 添加 Maven Site 查看方式
- ✅ 创建 `src/test/jmeter/SITE_INTEGRATION.md` - 详细集成指南
- ✅ 创建测试脚本 `test-site.bat` 和 `test-site.ps1`

## 🚀 快速使用

### 方法一: 使用测试脚本（推荐）

**Windows Batch:**
```bash
test-site.bat
```

**PowerShell:**
```powershell
.\test-site.ps1
```

### 方法二: 手动执行命令

```bash
# 1. 清理并编译
mvn clean compile

# 2. 运行测试（包括 JMeter）
mvn verify

# 3. 生成站点
mvn site

# 4. 打开站点
start target\site\index.html
```

## 📊 生成的站点内容

站点将包含以下报告：

1. **项目信息**
   - 项目介绍
   - 依赖信息
   - 团队信息

2. **测试报告**
   - 单元测试报告 (TestNG)
   - JMeter 性能测试报告 ⭐

3. **其他报告**
   - 项目许可证
   - 源码仓库
   - 问题追踪系统

## 📁 文件位置

- **站点输出**: `target/site/`
- **JMeter 原始结果**: `target/jmeter/results/`
- **JMeter HTML 报告**: `target/jmeter/reports/`

## 🔧 自定义配置

### 修改站点导航
编辑 `src/site/site.xml`:
```xml
<menu name="我的菜单">
    <item name="页面名称" href="页面.html"/>
</menu>
```

### 添加新页面
在 `src/site/xdoc/` 创建新的 `.xml` 文件

### 更改主题
在 `pom.xml` 中添加 skin 配置

## ⚠️ 注意事项

1. **先生成测试数据**: 运行 `mvn verify` 确保 JMeter 测试已执行
2. **中文支持**: 已配置 zh_CN locale
3. **编码**: 所有文件使用 UTF-8 编码
4. **IDE 缓存**: 如果看到错误，尝试刷新 Maven 项目

## 📖 更多文档

- [详细集成指南](src/test/jmeter/SITE_INTEGRATION.md)
- [JMeter 使用指南](src/test/jmeter/README.md)
- [Maven Site 官方文档](https://maven.apache.org/plugins/maven-site-plugin/)

## 🎯 下一步

1. 运行测试脚本生成站点
2. 查看生成的报告
3. 根据需要自定义站点内容和样式
4. 集成到 CI/CD 流程中自动部署
