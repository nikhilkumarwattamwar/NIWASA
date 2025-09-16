-- Amenities Database Initialization Script
-- Run this script to set up your database for the amenities system

-- Connect to the database first:
-- psql -h localhost -U postgres -d niwasa_propertyinfo_db

-- Check and create amenities table
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'amenities') THEN
        CREATE TABLE amenities (
            id BIGSERIAL PRIMARY KEY,
            name VARCHAR(100) NOT NULL UNIQUE,
            icon BYTEA,
            icon_content_type VARCHAR(100),
            icon_file_name VARCHAR(255),
            is_active BOOLEAN NOT NULL DEFAULT TRUE,
            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        );
        RAISE NOTICE 'Amenities table created successfully!';
    ELSE
        RAISE NOTICE 'Amenities table already exists!';
    END IF;
END $$;

-- Check and create properties table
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
            is_deleted BOOLEAN DEFAULT FALSE,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        );
        RAISE NOTICE 'Properties table created successfully!';
    ELSE
        RAISE NOTICE 'Properties table already exists!';
    END IF;
END $$;

-- Check and create property_amenity junction table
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

-- Clear existing data (if any)
TRUNCATE TABLE property_amenity CASCADE;
TRUNCATE TABLE properties CASCADE;
TRUNCATE TABLE amenities CASCADE;

-- Create sample amenities for testing
INSERT INTO amenities (name, icon, icon_content_type, icon_file_name, is_active) VALUES 
('WiFi', NULL, 'image/png', 'wifi-icon.png', true),
('Parking', NULL, 'image/png', 'parking-icon.png', true),
('Pool', NULL, 'image/png', 'pool-icon.png', true),
('Kitchen', NULL, 'image/png', 'kitchen-icon.png', true),
('Air Conditioning', NULL, 'image/png', 'ac-icon.png', true),
('Balcony', NULL, 'image/png', 'balcony-icon.png', true),
('Garden', NULL, 'image/png', 'garden-icon.png', true),
('Gym', NULL, 'image/png', 'gym-icon.png', true),
('Security', NULL, 'image/png', 'security-icon.png', true),
('Elevator', NULL, 'image/png', 'elevator-icon.png', true)
ON CONFLICT (name) DO NOTHING;

-- Display created amenities
SELECT 'Amenities created:' as status;
SELECT id, name, icon_content_type, is_active FROM amenities ORDER BY id;

-- Create a sample property for testing
INSERT INTO properties (host_id, title, description, full_address, latitude, longitude, is_active, is_deleted) VALUES 
(1, 'Sample Beach House', 'A beautiful beach house for testing amenity functionality', '123 Beach Road, Test City, CA 90210', 34.0522, -118.2437, true, false)
ON CONFLICT DO NOTHING;

-- Get the property ID and link to amenities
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

-- Show all amenities with their IDs for Postman testing
SELECT 'Use these amenity IDs in Postman:' as instruction;
SELECT id, name, icon_content_type, is_active FROM amenities ORDER BY id;
