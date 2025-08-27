@echo off
echo ========================================
echo Alumni LinkedIn Profile Searcher Setup
echo ========================================
echo.

echo Starting PostgreSQL database...
docker-compose up -d postgres
echo.

echo Waiting for database to be ready...
timeout /t 10 /nobreak >nul
echo.

echo Building the application...
call mvn clean install
echo.

echo Starting the application...
call mvn spring-boot:run
echo.

pause 