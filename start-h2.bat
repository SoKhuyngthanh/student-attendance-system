@echo off
echo ============================================================
echo   CHAY UNIATTEND VOI H2 FILE DB (DU PHONG KHI KHONG CO MYSQL)
echo ============================================================
cd /d "%~dp0backend"
mvn spring-boot:run -Dspring-boot.run.profiles=h2
pause
