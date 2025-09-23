package com.niwasa.propertylisting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmenityRequestDTO {
    
    @NotBlank(message = "Amenity name is required")
    @Size(min = 2, max = 100, message = "Amenity name must be between 2 and 100 characters")
    private String name;
    
    private MultipartFile icon;
    
    private String iconContentType;
    
    private String iconFileName;
}

