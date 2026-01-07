#!/bin/bash

# Database Setup Script for Local Development
echo "🗄️ Setting up local database with sample data..."
echo "================================================"

# Check if PostgreSQL is running
echo "🔍 Checking PostgreSQL connection..."
if ! pg_isready -h localhost -p 5432 -U postgres > /dev/null 2>&1; then
    echo "❌ PostgreSQL is not running. Please start it first."
    echo "   Linux: sudo systemctl start postgresql"
    echo "   macOS: brew services start postgresql"
    echo "   Windows: Start via Services or pgAdmin"
    exit 1
fi

# Check if database exists
echo "🔍 Checking if database 'niwasa_propertyinfo_db' exists..."
if ! psql -h localhost -U postgres -lqt | cut -d \| -f 1 | grep -qw niwasa_propertyinfo_db; then
    echo "⚠️  Database does not exist. Creating..."
    createdb -h localhost -U postgres niwasa_propertyinfo_db
    if [ $? -eq 0 ]; then
        echo "✅ Database created successfully"
    else
        echo "❌ Failed to create database"
        exit 1
    fi
else
    echo "✅ Database exists"
fi

# Test database connection
echo "🔍 Testing database connection..."
if ! psql -h localhost -U postgres -d niwasa_propertyinfo_db -c "SELECT 1;" > /dev/null 2>&1; then
    echo "❌ Cannot connect to database. Please check your PostgreSQL setup."
    exit 1
fi

echo "✅ Database connection successful"

# Run the initialization script
echo ""
echo "📝 Running database initialization script..."
echo "This will create sample amenities and properties..."

psql -h localhost -U postgres -d niwasa_propertyinfo_db -f init-local-db.sql

if [ $? -eq 0 ]; then
    echo ""
    echo "🎉 Database setup completed successfully!"
    echo ""
    echo "📊 Sample data created:"
    echo "   - 8 amenities (WiFi, Parking, Pool, Gym, Kitchen, AC, Balcony, Garden)"
    echo "   - 1 sample property (Beach House)"
    echo "   - Property linked to 3 amenities (WiFi, Parking, Pool)"
    echo ""
    echo "🚀 You can now test the API endpoints:"
    echo "   - GET /api/amenities (list all amenities)"
    echo "   - GET /api/properties/1 (get sample property with amenities)"
    echo "   - POST /api/properties (create new property with amenity IDs)"
else
    echo "❌ Database setup failed. Please check the error messages above."
    exit 1
fi

