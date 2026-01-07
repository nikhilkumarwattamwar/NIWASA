-- Check Current Database Schema
-- Run this to see what columns currently exist in your amenities table

-- Connect to your database first:
-- psql -h localhost -U postgres -d niwasa_propertyinfo_db

-- Check current amenities table structure
SELECT 'Current amenities table structure:' as info;
SELECT column_name, data_type, is_nullable, column_default 
FROM information_schema.columns 
WHERE table_name = 'amenities' 
ORDER BY ordinal_position;

-- Check if amenities table exists
SELECT 'Amenities table exists:' as info,
    CASE 
        WHEN EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'amenities') 
        THEN 'YES' 
        ELSE 'NO' 
    END as table_status;

-- Show sample data (if any)
SELECT 'Sample amenities data:' as info;
SELECT * FROM amenities LIMIT 5;
