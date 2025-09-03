-- Local Database Initialization Script
-- Run this script to set up your local database for testing

-- Connect to the database first:
-- psql -h localhost -U postgres -d niwasa_propertyinfo_db

-- First, let's check if tables exist and create them if needed
DO $$
BEGIN
    -- Check if amenities table exists
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'amenities') THEN
        RAISE NOTICE 'Creating amenities table...';
        CREATE TABLE amenities (
            id BIGSERIAL PRIMARY KEY,
            name VARCHAR(100) NOT NULL UNIQUE,
            icon BYTEA
        );
    END IF;
    
    -- Check if properties table exists
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'properties') THEN
        RAISE NOTICE 'Creating properties table...';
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
    END IF;
    
    -- Check if property_amenity junction table exists
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'property_amenity') THEN
        RAISE NOTICE 'Creating property_amenity junction table...';
        CREATE TABLE property_amenity (
            property_id BIGINT NOT NULL,
            amenity_id BIGINT NOT NULL,
            PRIMARY KEY (property_id, amenity_id),
            FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
            FOREIGN KEY (amenity_id) REFERENCES amenities(id) ON DELETE CASCADE
        );
    END IF;
    
    RAISE NOTICE 'Database tables checked/created successfully!';
END $$;

-- Clear existing data (if any)
TRUNCATE TABLE property_amenity CASCADE;
TRUNCATE TABLE properties CASCADE;
TRUNCATE TABLE amenities CASCADE;

-- Create sample amenities for testing
INSERT INTO amenities (name, icon) VALUES 
('WiFi', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Parking', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Pool', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Gym', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Kitchen', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Air Conditioning', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Balcony', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')),
('Garden', decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64'))
ON CONFLICT (name) DO NOTHING;

-- Display created amenities
SELECT 'Amenities created:' as status;
SELECT id, name FROM amenities ORDER BY id;

-- Create a sample property for testing
INSERT INTO properties (host_id, title, description, full_address, latitude, longitude, is_active, is_deleted) VALUES 
(123, 'Sample Beach House', 'A beautiful beach house for testing amenity functionality', '123 Beach Road, Test City, CA 90210', 34.0522, -118.2437, true, false)
ON CONFLICT DO NOTHING;

-- Get the property ID
DO $$
DECLARE
    property_id BIGINT;
BEGIN
    SELECT id INTO property_id FROM properties WHERE title = 'Sample Beach House';
    
    -- Link sample property to amenities (WiFi, Parking, Pool)
    INSERT INTO property_amenity (property_id, amenity_id) 
    SELECT property_id, a.id 
    FROM amenities a 
    WHERE a.name IN ('WiFi', 'Parking', 'Pool')
    ON CONFLICT DO NOTHING;
    
    RAISE NOTICE 'Property linked to amenities successfully!';
END $$;

-- Display sample data
SELECT 'Sample data created:' as status;
SELECT 
    p.id as property_id,
    p.title,
    p.description,
    array_agg(a.name) as amenities
FROM properties p
LEFT JOIN property_amenity pa ON p.id = pa.property_id
LEFT JOIN amenities a ON pa.amenity_id = a.id
GROUP BY p.id, p.title, p.description;

-- Verify the setup
SELECT 'Database initialized successfully!' as status;
SELECT 'Total amenities:' as info, COUNT(*) as count FROM amenities;
SELECT 'Total properties:' as info, COUNT(*) as count FROM properties;
SELECT 'Total property-amenity links:' as info, COUNT(*) as count FROM property_amenity;
