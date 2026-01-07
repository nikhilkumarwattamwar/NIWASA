package com.niwasa.propertylisting;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("local")
class PropertyControllerFormDataTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Test
    void testCreatePropertyFormDataEndpoint() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        
        // Create a mock image file
        MockMultipartFile imageFile = new MockMultipartFile(
            "images", 
            "test-image.jpg", 
            "image/jpeg", 
            "fake-image-data".getBytes()
        );
        
        // Test that the form-data endpoint is accessible without authentication
        mockMvc.perform(multipart("/api/properties/create")
                .file(imageFile)
                .param("hostId", "101")
                .param("title", "Test Property")
                .param("description", "Test Description")
                .param("fullAddress", "123 Test Street, Test City, Test State")
                .param("latitude", "15.2993")
                .param("longitude", "74.124")
                .param("pricingDetail", "{\"basePrice\":5000.0,\"currency\":\"INR\",\"discount\":10.0,\"occasion\":\"New Year\"}")
                .param("availabilityList", "[{\"availableDate\":\"2025-08-05\",\"isAvailable\":true}]")
                .param("amenityIds", "[]"))
                .andExpect(status().isCreated());
    }
} 