package com.niwasa.propertylisting.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmenityMultipleRequestDTO {
    private List<AmenityRequestDTO> amenities;
}
