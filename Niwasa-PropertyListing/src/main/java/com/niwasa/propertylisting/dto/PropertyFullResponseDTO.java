package com.niwasa.propertylisting.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PropertyFullResponseDTO {
    private Long id;
    private Long hostId;
    private String title;
    private String description;
    private String fullAddress;
    private Double latitude;
    private Double longitude;

    private List<PropertyAmenityDTO> amenities;
    private List<PropertyImageResponseDTO> images;
    private PricingDetailResponseDTO pricingDetail;
    private List<AvailabilityResponseDTO> availability;

    private Boolean isActive;
}

