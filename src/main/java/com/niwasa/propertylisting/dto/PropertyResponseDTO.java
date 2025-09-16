package com.niwasa.propertylisting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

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
    private Boolean isActive;
    private String inactiveReason;
    private Boolean isDeleted;
    
    private List<PropertyImageResponseDTO> images;
    private PricingDetailResponseDTO pricingDetail;
    private List<PropertyAmenityDTO> amenities;  // Changed from AmenityResponseDTO to PropertyAmenityDTO
    private List<AvailabilityResponseDTO> availabilityList;
}
