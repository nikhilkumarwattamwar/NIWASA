package com.niwasa.propertylisting;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("local")
class PropertyControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Test
    void testCreatePropertyEndpointWithoutAuth() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        
        // Test that the endpoint is accessible without authentication
        mockMvc.perform(post("/api/properties/create")
                .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                .param("title", "Test Property")
                .param("description", "Test Description")
                .param("address", "Test Address")
                .param("city", "Test City")
                .param("state", "Test State")
                .param("zipCode", "12345")
                .param("country", "Test Country")
                .param("propertyType", "APARTMENT")
                .param("maxGuests", "4")
                .param("bedrooms", "2")
                .param("bathrooms", "2")
                .param("pricePerNight", "100.00"))
                .andExpect(status().isCreated());
    }
} 