package com.niwasa.propertylisting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyImageResponseDTO {
    private Long id;
    private String imageBase64;
    private byte[] imageData;
}

