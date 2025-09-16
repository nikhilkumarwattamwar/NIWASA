@echo off
REM Script to start PropertyListingService with local profile
REM This bypasses AWS Secrets Manager and uses direct database credentials

echo 🚀 Starting PropertyListingService with LOCAL profile...
echo ======================================================
echo Database: PostgreSQL (localhost:5432/niwasa_propertyinfo_db)
echo Username: postgres
echo Password: 1234
echo AWS Secrets Manager: DISABLED
echo Profile: local
echo.

echo 🔍 Checking if PostgreSQL is running...
REM Simple check - you may need to adjust this based on your PostgreSQL installation
netstat -an | findstr ":5432" >nul
if %errorlevel% equ 0 (
    echo ✅ PostgreSQL port 5432 is listening
) else (
    echo ⚠️  PostgreSQL port 5432 is not listening
    echo Please ensure PostgreSQL is running on port 5432
    echo.
)

echo.
echo 🌐 Starting application with local profile...
echo Application will be available at: http://localhost:8082
echo Profile: local
echo AWS Secrets Manager: DISABLED
echo.

REM Set environment variables to ensure local profile
set SPRING_PROFILES_ACTIVE=local
set AWS_SECRETS_ENABLED=false

REM Start the application with local profile
echo Starting with command: mvn spring-boot:run -Dspring-boot.run.profiles=local
mvn spring-boot:run -Dspring-boot.run.profiles=local

echo.
echo 🏁 Application stopped
pause
