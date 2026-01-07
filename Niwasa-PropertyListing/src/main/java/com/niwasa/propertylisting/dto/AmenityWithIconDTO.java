package com.niwasa.propertylisting.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmenityWithIconDTO {
    
    private Long id;
    private String name;
    private byte[] icon;
    
    // Temporarily commented out until database is updated
    /*
    private String iconContentType;
    private String iconFileName;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    */
}
