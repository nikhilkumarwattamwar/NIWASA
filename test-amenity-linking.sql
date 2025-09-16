-- Test Amenity Linking Functionality
-- This script helps verify that amenities are properly linked to properties

-- Connect to your database first:
-- psql -h localhost -U postgres -d niwasa_propertyinfo_db

-- Step 1: Check current state
SELECT '=== CURRENT STATE ===' as info;

-- Check amenities table
SELECT 'Amenities:' as table_name, COUNT(*) as count FROM amenities;

-- Check properties table
SELECT 'Properties:' as table_name, COUNT(*) as count FROM properties;

-- Check property_amenity junction table
SELECT 'Property-Amenity Links:' as table_name, COUNT(*) as count FROM property_amenity;

-- Step 2: Show existing amenities with IDs
SELECT 'Available Amenities (use these IDs in Postman):' as instruction;
SELECT id, name, 
       CASE WHEN icon IS NOT NULL THEN 'Has Icon' ELSE 'No Icon' END as icon_status
FROM amenities 
ORDER BY id;

-- Step 3: Show existing properties
SELECT 'Existing Properties:' as info;
SELECT id, title, host_id, is_active, is_deleted
FROM properties 
ORDER BY id;

-- Step 4: Show current property-amenity relationships
SELECT 'Current Property-Amenity Relationships:' as info;
SELECT 
    p.id as property_id,
    p.title as property_title,
    p.host_id,
    COUNT(pa.amenity_id) as amenity_count,
    STRING_AGG(a.name, ', ') as amenity_names
FROM properties p
LEFT JOIN property_amenity pa ON p.id = pa.property_id
LEFT JOIN amenities a ON pa.amenity_id = a.id
GROUP BY p.id, p.title, p.host_id
ORDER BY p.id;

-- Step 5: Test data insertion (if needed)
-- Uncomment and modify these lines if you want to test with sample data

/*
-- Insert test property if none exists
INSERT INTO properties (host_id, title, description, full_address, latitude, longitude, is_active, is_deleted) 
VALUES (1, 'Test Property for Amenities', 'Testing amenity linking', '123 Test St, Test City', 40.7128, -74.0060, true, false)
ON CONFLICT DO NOTHING;

-- Get the test property ID
DO $$
DECLARE
    test_property_id BIGINT;
BEGIN
    SELECT id INTO test_property_id FROM properties WHERE title = 'Test Property for Amenities';
    
    -- Link to first 3 amenities
    INSERT INTO property_amenity (property_id, amenity_id)
    SELECT test_property_id, a.id
    FROM amenities a
    ORDER BY a.id
    LIMIT 3
    ON CONFLICT DO NOTHING;
    
    RAISE NOTICE 'Test property % linked to amenities', test_property_id;
END $$;
*/

-- Step 6: Verification queries
SELECT '=== VERIFICATION ===' as info;

-- Check if any properties have amenities
SELECT 'Properties with Amenities:' as info;
SELECT 
    p.id,
    p.title,
    COUNT(pa.amenity_id) as amenity_count
FROM properties p
INNER JOIN property_amenity pa ON p.id = pa.property_id
GROUP BY p.id, p.title
HAVING COUNT(pa.amenity_id) > 0
ORDER BY p.id;

-- Check if any properties have no amenities
SELECT 'Properties without Amenities:' as info;
SELECT 
    p.id,
    p.title
FROM properties p
LEFT JOIN property_amenity pa ON p.id = pa.property_id
WHERE pa.amenity_id IS NULL
ORDER BY p.id;

-- Step 7: Manual linking test (if needed)
-- Uncomment and modify to manually link a property to amenities

/*
-- Example: Link property ID 1 to amenities 1, 2, 3
-- Replace the IDs with actual values from your database

DO $$
DECLARE
    property_id_to_link BIGINT := 1; -- Replace with actual property ID
    amenity_ids_to_link BIGINT[] := ARRAY[1, 2, 3]; -- Replace with actual amenity IDs
    amenity_id BIGINT;
BEGIN
    -- Clear existing links for this property
    DELETE FROM property_amenity WHERE property_id = property_id_to_link;
    
    -- Add new links
    FOREACH amenity_id IN ARRAY amenity_ids_to_link
    LOOP
        INSERT INTO property_amenity (property_id, amenity_id)
        VALUES (property_id_to_link, amenity_id)
        ON CONFLICT DO NOTHING;
    END LOOP;
    
    RAISE NOTICE 'Property % linked to amenities %', property_id_to_link, amenity_ids_to_link;
END $$;
*/
