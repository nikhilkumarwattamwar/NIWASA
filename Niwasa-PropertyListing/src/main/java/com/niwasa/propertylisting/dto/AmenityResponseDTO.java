package com.niwasa.propertylisting.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmenityResponseDTO {
    
    private Long id;
    private String name;
    
    // Temporarily commented out until database is updated
    /*
    private String iconContentType;
    private String iconFileName;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    */
    
    // Note: We don't include the actual icon bytes in the response
    // to avoid bloating the JSON. Use a separate endpoint for icon download.
}

