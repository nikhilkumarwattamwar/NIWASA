# PropertyListingService with Amenity Management

This service provides a comprehensive property listing system with advanced amenity management capabilities. The system allows you to create properties and link them to existing amenities through a many-to-many relationship.

## Features

### 🏠 Property Management
- Create, read, update, and delete properties
- Link properties to existing amenities by ID
- Manage property images, pricing, and availability
- Soft delete functionality

### 🎯 Amenity Management
- Create and manage amenities (WiFi, Parking, Pool, etc.)
- Store amenity icons as Base64 encoded images
- Search amenities by name
- Validate amenity IDs before linking to properties

### 🔗 Property-Amenity Relationship
- Many-to-many relationship between Property and Amenity entities
- Efficient linking using existing amenity IDs
- Automatic validation of amenity existence
- Comprehensive property responses with amenity details

## Architecture

### Entity Relationships

```
Property (1) ←→ (N) Amenity
     ↑
     |
PropertyImage (N)
PricingDetail (1)
Availability (N)
```

### Database Schema

- **properties**: Main property information
- **amenities**: Amenity definitions with icons
- **property_amenity**: Junction table for many-to-many relationship
- **property_images**: Property image storage
- **pricing_details**: Property pricing information
- **availability**: Property availability calendar

## Local Development Setup

### 🚀 Quick Start (Local Profile)

For local testing without AWS Secrets Manager, use the local profile:

#### Option 1: Using Scripts (Recommended)
```bash
# Linux/Mac
chmod +x start-local.sh
./start-local.sh

# Windows
start-local.bat
```

#### Option 2: Manual Maven Command
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

#### Option 3: Environment Variable
```bash
export SPRING_PROFILES_ACTIVE=local
mvn spring-boot:run
```

### 🗄️ Local Database Setup

1. **Install PostgreSQL** (if not already installed)
   ```bash
   # Ubuntu/Debian
   sudo apt-get install postgresql postgresql-contrib
   
   # macOS
   brew install postgresql
   
   # Windows
   # Download from https://www.postgresql.org/download/windows/
   ```

2. **Start PostgreSQL Service**
   ```bash
   # Linux
   sudo systemctl start postgresql
   
   # macOS
   brew services start postgresql
   
   # Windows
   # Start via Services or pgAdmin
   ```

3. **Create Database**
   ```bash
   sudo -u postgres psql
   CREATE DATABASE niwasa_propertyinfo_db;
   \q
   ```

4. **Verify Connection**
   ```bash
   psql -h localhost -U postgres -d niwasa_propertyinfo_db
   # Password: 1234
   ```

### ⚙️ Local Configuration

The local profile automatically configures:
- **Database**: `localhost:5432/niwasa_propertyinfo_db`
- **Username**: `postgres`
- **Password**: `1234`
- **AWS Secrets Manager**: Disabled
- **Debug Logging**: Enabled
- **SQL Logging**: Enabled

## API Endpoints

### Property Management

#### Create Property
```http
POST /api/properties
Content-Type: multipart/form-data

{
  "hostId": 123,
  "title": "Beautiful Beach House",
  "description": "Stunning ocean view property",
  "fullAddress": "123 Beach Road, Ocean City",
  "latitude": 34.0522,
  "longitude": -118.2437,
  "amenityIDs": [1, 2, 3],  // WiFi, Parking, Pool
  "pricingDetail": {
    "basePrice": 150.00,
    "discount": 10.00,
    "occasion": "Weekend"
  }
}
```

#### Update Property
```http
PUT /api/properties/{id}
Content-Type: multipart/form-data

{
  "title": "Updated Beach House",
  "amenityIDs": [1, 2, 4],  // WiFi, Parking, Gym
  // ... other fields
}
```

#### Get Property
```http
GET /api/properties/{id}
```

Response includes:
```json
{
  "id": 1,
  "title": "Beautiful Beach House",
  "amenities": [
    {
      "id": 1,
      "name": "WiFi",
      "iconBase64": "iVBORw0KGgoAAAANSUhEUgAA..."
    },
    {
      "id": 2,
      "name": "Parking",
      "iconBase64": "iVBORw0KGgoAAAANSUhEUgAA..."
    }
  ]
}
```

### Amenity Management

#### Create Amenity
```http
POST /api/amenities
Content-Type: application/json

{
  "name": "WiFi",
  "icon": "base64_encoded_icon_data"
}
```

#### Search Amenities
```http
GET /api/amenities/search?name=wifi
```

#### Validate Amenity IDs
```http
POST /api/amenities/validate
Content-Type: application/json

[1, 2, 3]
```

#### Get Amenities by IDs
```http
POST /api/amenities/by-ids
Content-Type: application/json

[1, 2, 3]
```

## Usage Examples

### 1. Setting Up Amenities

First, create some basic amenities:

```bash
# Create WiFi amenity
curl -X POST http://localhost:8082/api/amenities \
  -H "Content-Type: application/json" \
  -d '{"name": "WiFi", "icon": "base64_icon_data"}'

# Create Parking amenity
curl -X POST http://localhost:8082/api/amenities \
  -H "Content-Type: application/json" \
  -d '{"name": "Parking", "icon": "base64_icon_data"}'

# Create Pool amenity
curl -X POST http://localhost:8082/api/amenities \
  -H "Content-Type: application/json" \
  -d '{"name": "Pool", "icon": "base64_icon_data"}'
```

### 2. Creating a Property with Amenities

```bash
curl -X POST http://localhost:8082/api/properties \
  -F "hostId=123" \
  -F "title=Beach House" \
  -F "description=Beautiful ocean view" \
  -F "fullAddress=123 Beach Road" \
  -F "amenityIDs=[1,2,3]" \
  -F "pricingDetail.basePrice=150.00"
```

### 3. Updating Property Amenities

```bash
curl -X PUT http://localhost:8082/api/properties/1 \
  -F "title=Updated Beach House" \
  -F "amenityIDs=[1,4]"  # Change to WiFi + Gym
```

## Configuration Profiles

### 🔧 Profile Management

The application supports multiple profiles for different environments:

#### Local Profile (`local`)
- **Purpose**: Local development and testing
- **Database**: Direct PostgreSQL connection
- **Credentials**: Hardcoded (postgres/1234)
- **AWS**: Disabled
- **Logging**: Debug level

#### AWS Profile (`aws`)
- **Purpose**: Production with AWS Secrets Manager
- **Database**: AWS Secrets Manager integration
- **Credentials**: Retrieved from AWS Secrets Manager
- **AWS**: Enabled
- **Logging**: Info level

#### Default Profile
- **Purpose**: Fallback configuration
- **Database**: Environment variable based
- **Credentials**: Environment variables or AWS Secrets Manager
- **AWS**: Conditionally enabled

### 🔄 Switching Between Profiles

#### To Local Development:
```bash
# Method 1: Command line
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Method 2: Environment variable
export SPRING_PROFILES_ACTIVE=local
mvn spring-boot:run

# Method 3: Use provided scripts
./start-local.sh  # Linux/Mac
start-local.bat   # Windows
```

#### To AWS Production:
```bash
# Method 1: Command line
mvn spring-boot:run -Dspring-boot.run.profiles=aws

# Method 2: Environment variable
export SPRING_PROFILES_ACTIVE=aws
mvn spring-boot:run

# Method 3: Set AWS environment variables
export AWS_SECRETS_ENABLED=true
export AWS_DB_SECRET_ID=your-secret-id
export AWS_REGION=ap-south-1
mvn spring-boot:run
```

### 📁 Configuration Files

- **`application.yml`**: Main configuration with profile sections
- **`application-local.properties`**: Local-specific overrides
- **`AwsSecretsDataSourceConfig.java`**: AWS Secrets Manager integration
- **`LocalDataSourceConfig.java`**: Local database configuration

## Key Benefits

### ✅ **Efficient Amenity Management**
- No duplicate amenities created
- Centralized amenity definitions
- Easy to update amenity icons globally

### ✅ **Flexible Property-Amenity Linking**
- Link any combination of existing amenities
- Easy to add/remove amenities from properties
- Validation prevents linking non-existent amenities

### ✅ **Performance Optimized**
- Eager loading of amenities with properties
- Efficient database queries with JOIN FETCH
- Proper transaction management

### ✅ **Data Integrity**
- Validation at service layer
- Proper error handling and logging
- Transaction rollback on failures

### ✅ **Environment Flexibility**
- Easy switching between local and AWS configurations
- Profile-based configuration management
- No code changes required for environment switching

## Database Setup

The system automatically creates the necessary tables. Key tables include:

```sql
-- Properties table
CREATE TABLE properties (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    host_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    full_address VARCHAR(500) NOT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    is_active BOOLEAN DEFAULT TRUE,
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Amenities table
CREATE TABLE amenities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    icon BYTEA NOT NULL
);

-- Junction table for many-to-many relationship
CREATE TABLE property_amenity (
    property_id BIGINT NOT NULL,
    amenity_id BIGINT NOT NULL,
    PRIMARY KEY (property_id, amenity_id),
    FOREIGN KEY (property_id) REFERENCES properties(id),
    FOREIGN KEY (amenity_id) REFERENCES amenities(id)
);
```

## Error Handling

The service provides comprehensive error handling:

- **InvalidInputException**: For validation errors
- **ResourceNotFoundException**: For missing resources
- **GlobalExceptionHandler**: Centralized exception handling
- **Detailed logging**: For debugging and monitoring

## Best Practices

1. **Amenity Management**: Create amenities once and reuse them across properties
2. **Validation**: Always validate amenity IDs before linking
3. **Transactions**: Use proper transaction boundaries for data consistency
4. **Error Handling**: Implement proper error handling and user feedback
5. **Performance**: Use appropriate fetch strategies to avoid N+1 queries
6. **Environment Management**: Use profiles for different configurations
7. **Local Development**: Use local profile for testing without AWS dependencies

## Testing

The service includes comprehensive tests:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=PropertyControllerTest

# Run with coverage
mvn test jacoco:report
```

## Deployment

### Docker
```bash
# Build and run with Docker Compose
docker-compose up --build

# Or build manually
docker build -t property-listing-service .
docker run -p 8080:8080 property-listing-service
```

### Local Development
```bash
# Run with Maven (local profile)
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Or build and run JAR
mvn clean package
java -jar target/property-listing-service-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

## Configuration

Key configuration properties:

### Local Development
```yaml
spring:
  profiles:
    active: local
  
  datasource:
    url: jdbc:postgresql://localhost:5432/niwasa_propertyinfo_db
    username: postgres
    password: 1234

aws:
  secretsmanager:
    enabled: false
```

### AWS Production
```yaml
spring:
  profiles:
    active: aws
  
  datasource:
    username: ${db-username}
    password: ${db-password}

aws:
  secretsmanager:
    enabled: true
    db-secret-id: ${AWS_DB_SECRET_ID}
    region: ${AWS_REGION}
```

## Troubleshooting

### Common Local Development Issues

1. **PostgreSQL Connection Failed**
   - Ensure PostgreSQL is running: `sudo systemctl status postgresql`
   - Check port 5432 is listening: `netstat -an | grep 5432`
   - Verify credentials: `psql -h localhost -U postgres`

2. **Database Not Found**
   - Create database: `createdb -h localhost -U postgres niwasa_propertyinfo_db`
   - Check database exists: `psql -h localhost -U postgres -l`

3. **Profile Not Active**
   - Verify profile: `echo $SPRING_PROFILES_ACTIVE`
   - Use explicit profile: `mvn spring-boot:run -Dspring-boot.run.profiles=local`

4. **AWS Configuration Still Active**
   - Check `aws.secretsmanager.enabled` property
   - Ensure local profile is active
   - Verify `LocalDataSourceConfig` is loaded

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.
