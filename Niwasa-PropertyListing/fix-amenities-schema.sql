-- Fix Amenities Table Schema
-- Run this script to add missing columns to your existing amenities table

-- Connect to your database first:
-- psql -h localhost -U postgres -d niwasa_propertyinfo_db

-- Step 1: Add missing columns with default values
ALTER TABLE amenities 
ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE,
ADD COLUMN IF NOT EXISTS icon_content_type VARCHAR(100),
ADD COLUMN IF NOT EXISTS icon_file_name VARCHAR(255);

-- Step 2: Update existing records to have proper values
UPDATE amenities 
SET 
    created_at = CURRENT_TIMESTAMP,
    updated_at = CURRENT_TIMESTAMP,
    is_active = TRUE
WHERE created_at IS NULL OR updated_at IS NULL OR is_active IS NULL;

-- Step 3: Make created_at NOT NULL after setting default values
ALTER TABLE amenities ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE amenities ALTER COLUMN is_active SET NOT NULL;

-- Step 4: Verify the schema
SELECT column_name, data_type, is_nullable, column_default 
FROM information_schema.columns 
WHERE table_name = 'amenities' 
ORDER BY ordinal_position;

-- Step 5: Show sample data
SELECT id, name, icon_content_type, is_active, created_at, updated_at 
FROM amenities 
LIMIT 5;
