package com.niwasa.propertylisting;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("local")
class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void testDatabaseConnection() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertNotNull(connection);
            
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("Database: " + metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion());
            
            // Check if Property_Images table exists
            ResultSet tables = metaData.getTables(null, null, "Property_Images", null);
            assertTrue(tables.next(), "Property_Images table should exist");
            
            // Check if image_data column exists and its type
            ResultSet columns = metaData.getColumns(null, null, "Property_Images", "image_data");
            assertTrue(columns.next(), "image_data column should exist");
            
            String columnType = columns.getString("TYPE_NAME");
            System.out.println("image_data column type: " + columnType);
            
            // For PostgreSQL, it should be "bytea"
            assertEquals("bytea", columnType.toLowerCase(), "image_data should be of type bytea");
        }
    }
} 