package com.niwasa.propertylisting;

import com.niwasa.propertylisting.dto.PropertyRequestDTO;
import com.niwasa.propertylisting.dto.PropertyResponseDTO;
import com.niwasa.propertylisting.service.PropertyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("local")
class PropertyResponseTest {

    @Autowired
    private PropertyService propertyService;

    @Test
    void testPropertyResponseIncludesAllChildEntities() {
        // Create a test property request
        PropertyRequestDTO request = new PropertyRequestDTO();
        request.setHostId(101L);
        request.setTitle("Test Property");
        request.setDescription("Test Description");
        request.setFullAddress("123 Test Street");
        request.setLatitude(15.2993);
        request.setLongitude(74.124);

        // Create property
        PropertyResponseDTO response = propertyService.createProperty(request, 101L);

        // Verify basic fields
        assertNotNull(response.getId());
        assertEquals(101L, response.getHostId());
        assertEquals("Test Property", response.getTitle());
        assertEquals("Test Description", response.getDescription());
        assertEquals("123 Test Street", response.getFullAddress());
        assertEquals(15.2993, response.getLatitude());
        assertEquals(74.124, response.getLongitude());

        // Verify child entities are not null (they may be empty lists but not null)
        assertNotNull(response.getImages());
        assertNotNull(response.getPricingDetail());
        assertNotNull(response.getAmenities());
        assertNotNull(response.getAvailabilityList());

        System.out.println("Property Response: " + response);
    }
} 