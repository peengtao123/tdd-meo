# Maven Site 集成 JMeter 报告测试脚本 (PowerShell)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Maven Site 集成 JMeter 报告测试脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "步骤 1: 清理项目..." -ForegroundColor Yellow
mvn clean
Write-Host ""

Write-Host "步骤 2: 编译项目..." -ForegroundColor Yellow
mvn compile
Write-Host ""

Write-Host "步骤 3: 运行单元测试..." -ForegroundColor Yellow
mvn test
Write-Host ""

Write-Host "步骤 4: 生成项目站点（包含 JMeter 报告）..." -ForegroundColor Yellow
mvn site
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host "完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "站点已生成在: target\site\" -ForegroundColor White
Write-Host ""
Write-Host "打开站点命令: start target\site\index.html" -ForegroundColor White
Write-Host ""
