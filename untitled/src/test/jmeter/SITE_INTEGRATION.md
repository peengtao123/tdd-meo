# Maven Site 集成 JMeter 报告指南

## 概述

本项目已配置 Maven Site 插件来集成 JMeter 性能测试报告。通过 Maven Site，你可以将所有项目文档、测试报告和性能测试结果整合到一个统一的站点中。

## 配置说明

### 1. pom.xml 配置

已在 `pom.xml` 中添加以下配置:

#### Build 部分 - Maven Site 插件
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-site-plugin</artifactId>
    <version>3.12.1</version>
    <configuration>
        <locales>zh_CN</locales>
    </configuration>
</plugin>
```

#### Reporting 部分 - 报告插件
```xml
<reporting>
    <plugins>
        <!-- JMeter 报告 -->
        <plugin>
            <groupId>com.lazerycode.jmeter</groupId>
            <artifactId>jmeter-maven-plugin</artifactId>
            <version>3.6.1</version>
        </plugin>
        
        <!-- 项目信息报告 -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-project-info-reports-plugin</artifactId>
            <version>3.4.5</version>
        </plugin>
        
        <!-- Surefire 报告（单元测试） -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-report-plugin</artifactId>
            <version>3.2.2</version>
        </plugin>
    </plugins>
</reporting>
```

### 2. 站点配置文件

- **src/site/site.xml**: 定义站点的导航菜单和结构
- **src/site/xdoc/index.xml**: 站点首页内容（使用 xdoc 格式）

## 使用方法

### 步骤 1: 运行 JMeter 测试

在生成站点之前，需要先运行 JMeter 测试以生成报告数据：

```bash
# 确保应用正在运行
mvn jetty:run

# 在另一个终端运行 JMeter 测试
mvn verify
```

这将在以下目录生成报告：
- CSV 结果: `target/jmeter/results/`
- HTML 报告: `target/jmeter/reports/`

### 步骤 2: 生成 Maven Site

```bash
# 生成完整的项目站点
mvn site
```

或者结合测试一起执行：

```bash
# 运行测试并生成站点
mvn clean verify site
```

站点将生成在 `target/site/` 目录。

### 步骤 3: 查看站点

```bash
# Windows
start target\site\index.html

# Mac/Linux
open target/site/index.html
```

## 站点结构

生成的站点包含以下内容：

### 项目信息菜单
- **首页**: 项目介绍和快速开始指南
- **关于**: 项目详细信息（依赖、许可证等）

### 测试报告菜单
- **单元测试报告**: TestNG 单元测试结果
- **JMeter 性能测试报告**: 性能测试结果和分析

### 其他报告
根据配置的插件，还可能包含：
- 项目依赖信息
- 项目团队信息
- 源码仓库信息
- etc.

## 自定义站点

### 修改站点导航

编辑 `src/site/site.xml` 文件来添加或修改菜单项：

```xml
<body>
    <menu name="自定义菜单">
        <item name="链接文本" href="目标页面.html"/>
    </menu>
</body>
```

### 添加新页面

在 `src/site/xdoc/` 目录下创建新的 `.xml` 文件：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<document>
    <properties>
        <title>页面标题</title>
    </properties>
    <body>
        <section name="章节标题">
            <p>内容...</p>
        </section>
    </body>
</document>
```

文件名（不含 .xml 扩展名）将成为页面的 URL。

### 修改站点主题

Maven Site 支持多种皮肤（skin），可以在 `site.xml` 中配置：

```xml
<project>
    <skin>
        <groupId>org.apache.maven.skins</groupId>
        <artifactId>maven-fluido-skin</artifactId>
        <version>1.11.1</version>
    </skin>
</project>
```

## CI/CD 集成

在持续集成环境中，可以自动生成和部署站点：

### Jenkins 示例

```groovy
pipeline {
    agent any
    stages {
        stage('Build and Test') {
            steps {
                sh 'mvn clean verify'
            }
        }
        stage('Generate Site') {
            steps {
                sh 'mvn site'
            }
        }
        stage('Deploy Site') {
            steps {
                // 部署到 Web 服务器或静态站点托管服务
                sh 'scp -r target/site/* user@server:/var/www/html/project-site/'
            }
        }
    }
}
```

### GitLab CI 示例

```yaml
pages:
  stage: deploy
  script:
    - mvn clean verify site
    - mkdir public
    - cp -r target/site/* public/
  artifacts:
    paths:
      - public
  only:
    - main
```

## 注意事项

1. **先运行测试再生成站点**: 确保在执行 `mvn site` 之前已经运行了 JMeter 测试，否则报告中可能没有数据。

2. **站点大小**: 如果 JMeter 测试生成了大量图表和数据，站点可能会比较大。考虑定期清理旧的测试结果。

3. **中文支持**: 已在 `site.xml` 中配置 `zh_CN` locale，确保中文正确显示。

4. **报告更新**: 每次运行 `mvn site` 都会重新生成站点，覆盖旧版本。

## 常见问题

### Q1: 生成的站点中没有 JMeter 报告

**解决方案**:
- 确保已经运行了 `mvn verify` 来执行 JMeter 测试
- 检查 `target/jmeter/reports/` 目录是否存在且包含报告文件
- 确认 `pom.xml` 中的 reporting 配置正确

### Q2: 中文显示乱码

**解决方案**:
- 确保 `site.xml` 中设置了 `<locales>zh_CN</locales>`
- 确保所有 XML 文件使用 UTF-8 编码
- 在浏览器中检查字符集设置

### Q3: 如何只生成特定报告

**解决方案**:
```bash
# 只生成 JMeter 报告
mvn jmeter:report

# 只生成 Surefire 报告
mvn surefire-report:report

# 生成完整站点
mvn site
```

## 参考资料

- [Maven Site Plugin 官方文档](https://maven.apache.org/plugins/maven-site-plugin/)
- [Maven Doxia 文档格式](https://maven.apache.org/doxia/references/index.html)
- [JMeter Maven Plugin](https://github.com/jmeter-maven-plugin/jmeter-maven-plugin)
- [Maven Skins](https://maven.apache.org/skins/)
