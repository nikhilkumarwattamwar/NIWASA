package com.niwasa.propertylisting.dto;

import lombok.*;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyResponseDTO {
    private Long id;
    private Long hostId;
    private String title;
    private String description;
    private String fullAddress;

    private Double latitude;
    private Double longitude;

    private String status; // Yes/No
    private String statusMessage;
    private Boolean isActive;

    private List<PropertyImageResponseDTO> images;

    private PricingDetailResponseDTO pricingDetail;

    private Set<AmenityResponseDTO> amenities;

    private List<AvailabilityResponseDTO> availabilityList;
}
