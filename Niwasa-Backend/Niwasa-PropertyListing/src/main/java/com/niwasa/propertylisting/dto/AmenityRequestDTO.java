package com.niwasa.propertylisting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmenityRequestDTO {
    
    @NotBlank(message = "Amenity name is required")
    @Size(min = 2, max = 50, message = "Amenity name must be between 2 and 50 characters")
    private String name;
    
    @Size(max = 100, message = "Icon must not exceed 100 characters")
    private String icon;
}

