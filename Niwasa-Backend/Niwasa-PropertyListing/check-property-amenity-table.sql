-- Check and Create Property-Amenity Junction Table
-- Run this script to ensure the junction table exists for linking properties and amenities

-- Connect to your database first:
-- psql -h localhost -U postgres -d niwasa_propertyinfo_db

-- Check if property_amenity table exists
SELECT 'Checking property_amenity table:' as info;
SELECT CASE 
    WHEN EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'property_amenity') 
    THEN 'Table EXISTS' 
    ELSE 'Table DOES NOT EXIST' 
END as table_status;

-- If table doesn't exist, create it
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'property_amenity') THEN
        CREATE TABLE property_amenity (
            property_id BIGINT NOT NULL,
            amenity_id BIGINT NOT NULL,
            PRIMARY KEY (property_id, amenity_id),
            FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
            FOREIGN KEY (amenity_id) REFERENCES amenities(id) ON DELETE CASCADE
        );
        RAISE NOTICE 'Property-amenity junction table created successfully!';
    ELSE
        RAISE NOTICE 'Property-amenity junction table already exists!';
    END IF;
END $$;

-- Check table structure
SELECT 'Property-amenity table structure:' as info;
SELECT column_name, data_type, is_nullable, column_default 
FROM information_schema.columns 
WHERE table_name = 'property_amenity' 
ORDER BY ordinal_position;

-- Check if there are any existing links
SELECT 'Existing property-amenity links:' as info;
SELECT COUNT(*) as total_links FROM property_amenity;

-- Show sample links if any exist
SELECT 'Sample property-amenity links:' as info;
SELECT 
    pa.property_id,
    p.title as property_title,
    pa.amenity_id,
    a.name as amenity_name
FROM property_amenity pa
JOIN properties p ON pa.property_id = p.id
JOIN amenities a ON pa.amenity_id = a.id
LIMIT 10;
