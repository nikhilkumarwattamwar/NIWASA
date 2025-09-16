#!/bin/bash

# Script to start PropertyListingService with local profile
# This bypasses AWS Secrets Manager and uses direct database credentials

echo "🚀 Starting PropertyListingService with LOCAL profile..."
echo "======================================================"
echo "Database: PostgreSQL (localhost:5432/niwasa_propertyinfo_db)"
echo "Username: postgres"
echo "Password: 1234"
echo "AWS Secrets Manager: DISABLED"
echo "Profile: local"
echo ""

# Check if PostgreSQL is running
echo "🔍 Checking PostgreSQL connection..."
if pg_isready -h localhost -p 5432 -U postgres > /dev/null 2>&1; then
    echo "✅ PostgreSQL is running and accessible"
else
    echo "❌ PostgreSQL is not running or not accessible"
    echo "Please start PostgreSQL and ensure it's accessible at localhost:5432"
    echo "You can start it with: sudo systemctl start postgresql"
    exit 1
fi

# Check if database exists
echo "🔍 Checking if database 'niwasa_propertyinfo_db' exists..."
if psql -h localhost -U postgres -lqt | cut -d \| -f 1 | grep -qw niwasa_propertyinfo_db; then
    echo "✅ Database 'niwasa_propertyinfo_db' exists"
else
    echo "⚠️  Database 'niwasa_propertyinfo_db' does not exist"
    echo "Creating database..."
    createdb -h localhost -U postgres niwasa_propertyinfo_db
    if [ $? -eq 0 ]; then
        echo "✅ Database created successfully"
    else
        echo "❌ Failed to create database"
        exit 1
    fi
fi

echo ""
echo "🌐 Starting application with local profile..."
echo "Application will be available at: http://localhost:8082"
echo "Profile: local"
echo "AWS Secrets Manager: DISABLED"
echo ""

# Set environment variables to ensure local profile
export SPRING_PROFILES_ACTIVE=local
export AWS_SECRETS_ENABLED=false

# Start the application with local profile
echo "Starting with command: mvn spring-boot:run -Dspring-boot.run.profiles=local"
mvn spring-boot:run -Dspring-boot.run.profiles=local

echo ""
echo "🏁 Application stopped"
