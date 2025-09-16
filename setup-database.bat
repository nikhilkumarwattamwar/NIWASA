@echo off
REM Database Setup Script for Local Development
echo 🗄️ Setting up local database with sample data...
echo ================================================

REM Check if PostgreSQL is running
echo 🔍 Checking PostgreSQL connection...
netstat -an | findstr ":5432" >nul
if %errorlevel% neq 0 (
    echo ❌ PostgreSQL port 5432 is not listening
    echo Please start PostgreSQL first
    pause
    exit /b 1
)

echo ✅ PostgreSQL port 5432 is listening

REM Check if database exists
echo 🔍 Checking if database 'niwasa_propertyinfo_db' exists...
psql -h localhost -U postgres -lqt | findstr "niwasa_propertyinfo_db" >nul
if %errorlevel% neq 0 (
    echo ⚠️  Database does not exist. Creating...
    createdb -h localhost -U postgres niwasa_propertyinfo_db
    if %errorlevel% equ 0 (
        echo ✅ Database created successfully
    ) else (
        echo ❌ Failed to create database
        pause
        exit /b 1
    )
) else (
    echo ✅ Database exists
)

REM Test database connection
echo 🔍 Testing database connection...
psql -h localhost -U postgres -d niwasa_propertyinfo_db -c "SELECT 1;" >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Cannot connect to database. Please check your PostgreSQL setup.
    pause
    exit /b 1
)

echo ✅ Database connection successful

REM Run the initialization script
echo.
echo 📝 Running database initialization script...
echo This will create sample amenities and properties...

psql -h localhost -U postgres -d niwasa_propertyinfo_db -f init-local-db.sql

if %errorlevel% equ 0 (
    echo.
    echo 🎉 Database setup completed successfully!
    echo.
    echo 📊 Sample data created:
    echo    - 8 amenities (WiFi, Parking, Pool, Gym, Kitchen, AC, Balcony, Garden)
    echo    - 1 sample property (Beach House)
    echo    - Property linked to 3 amenities (WiFi, Parking, Pool)
    echo.
    echo 🚀 You can now test the API endpoints:
    echo    - GET /api/amenities (list all amenities)
    echo    - GET /api/properties/1 (get sample property with amenities)
    echo    - POST /api/properties (create new property with amenity IDs)
) else (
    echo ❌ Database setup failed. Please check the error messages above.
    pause
    exit /b 1
)

pause

