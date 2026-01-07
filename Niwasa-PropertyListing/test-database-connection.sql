-- Test Database Connection and Create Test Amenities
-- Run this script to verify your database is working and create test data

-- Test 1: Check if we can connect and see existing tables
SELECT 'Database connection test:' as test_name;
SELECT current_database() as current_db, current_user as current_user;

-- Test 2: Check existing tables
SELECT 'Existing tables:' as test_name;
SELECT table_name, table_type 
FROM information_schema.tables 
WHERE table_schema = 'public' 
ORDER BY table_name;

-- Test 3: Check if amenities table exists and has data
SELECT 'Amenities table check:' as test_name;
SELECT 
    CASE 
        WHEN EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'amenities') 
        THEN 'Amenities table exists'
        ELSE 'Amenities table does NOT exist'
    END as table_status;

-- Test 4: Create amenities table if it doesn't exist
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'amenities') THEN
        CREATE TABLE amenities (
            id BIGSERIAL PRIMARY KEY,
            name VARCHAR(100) NOT NULL UNIQUE,
            icon BYTEA
        );
        RAISE NOTICE 'Amenities table created successfully!';
    ELSE
        RAISE NOTICE 'Amenities table already exists!';
    END IF;
END $$;

-- Test 5: Insert test amenities
INSERT INTO amenities (name, icon) VALUES 
('WiFi', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Parking', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Pool', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Kitchen', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64'))
ON CONFLICT (name) DO NOTHING;

-- Test 6: Verify amenities were created
SELECT 'Test amenities created:' as test_name;
SELECT id, name FROM amenities ORDER BY id;

-- Test 7: Check properties table
SELECT 'Properties table check:' as test_name;
SELECT 
    CASE 
        WHEN EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'properties') 
        THEN 'Properties table exists'
        ELSE 'Properties table does NOT exist'
    END as table_status;

-- Test 8: Create properties table if it doesn't exist
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'properties') THEN
        CREATE TABLE properties (
            id BIGSERIAL PRIMARY KEY,
            host_id BIGINT NOT NULL,
            title VARCHAR(255) NOT NULL,
            description TEXT,
            full_address VARCHAR(500) NOT NULL,
            latitude DOUBLE PRECISION,
            longitude DOUBLE PRECISION,
            is_active BOOLEAN DEFAULT TRUE,
            inactive_reason VARCHAR(255),
            is_deleted BOOLEAN DEFAULT FALSE
        );
        RAISE NOTICE 'Properties table created successfully!';
    ELSE
        RAISE NOTICE 'Properties table already exists!';
    END IF;
END $$;

-- Test 9: Check property_amenity junction table
SELECT 'Property-amenity junction table check:' as test_name;
SELECT 
    CASE 
        WHEN EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'property_amenity') 
        THEN 'Property-amenity table exists'
        ELSE 'Property-amenity table does NOT exist'
    END as table_status;

-- Test 10: Create property_amenity table if it doesn't exist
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
        RAISE NOTICE 'Property-amenity table created successfully!';
    ELSE
        RAISE NOTICE 'Property-amenity table already exists!';
    END IF;
END $$;

-- Test 11: Final verification
SELECT 'Final database status:' as test_name;
SELECT 'Total amenities:' as info, COUNT(*) as count FROM amenities;
SELECT 'Total properties:' as info, COUNT(*) as count FROM properties;
SELECT 'Total property-amenity links:' as info, COUNT(*) as count FROM property_amenity;

-- Test 12: Show all amenities with their IDs for Postman testing
SELECT 'Use these amenity IDs in Postman:' as instruction;
SELECT id, name FROM amenities ORDER BY id;
