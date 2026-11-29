@echo off
echo ====================================================
echo   KHOI DONG UNIATTEND (SPRING BOOT + MYSQL)
echo ====================================================
echo Dang kiem tra va giai phong cong 8080 cu (neu co)...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8080 " ^| findstr "LISTENING"') do (
    echo Tat tien trinh cu dang giu cong 8080 ^(PID: %%a^)...
    taskkill /F /PID %%a >nul 2>&1
)
cd /d "%~dp0backend"
mvn spring-boot:run
pause
