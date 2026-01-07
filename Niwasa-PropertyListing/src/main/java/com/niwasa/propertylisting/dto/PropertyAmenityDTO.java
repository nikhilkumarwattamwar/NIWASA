package com.niwasa.propertylisting.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyAmenityDTO {
    
    private Long id;
    private String name;
    private byte[] icon;
    
    // Temporarily commented out until database is updated
    // private String iconContentType;
    // private String iconFileName;
    
    // Note: This DTO is specifically for amenities within property responses
    // and includes the icon data for display purposes
}
