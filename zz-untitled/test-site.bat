@echo off
echo ========================================
echo Maven Site 集成 JMeter 报告测试脚本
echo ========================================
echo.

echo 步骤 1: 清理项目...
call mvn clean
echo.

echo 步骤 2: 编译项目...
call mvn compile
echo.

echo 步骤 3: 运行单元测试...
call mvn test
echo.

echo 步骤 4: 生成项目站点（包含 JMeter 报告）...
call mvn site
echo.

echo ========================================
echo 完成！
echo ========================================
echo.
echo 站点已生成在: target\site\
echo.
echo 打开站点: start target\site\index.html
echo.
pause
