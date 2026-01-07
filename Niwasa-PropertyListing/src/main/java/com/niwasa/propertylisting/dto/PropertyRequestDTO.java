package com.niwasa.propertylisting.dto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyRequestDTO {
    
    @NotNull(message = "Host ID is required")
    private Long hostId;
    
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;
    
    @NotBlank(message = "Full address is required")
    @Size(min = 5, max = 500, message = "Full address must be between 5 and 500 characters")
    private String fullAddress;

    private Double latitude;
    private Double longitude;

    private boolean isActive =true;

    private String inactiveReason;

    private List<PropertyImageRequestDTO> image;
    private List<MultipartFile> images;

    private PricingDetailRequestDTO pricingDetail;

    private Set<Long> amenityIDs;  //for attaching amenities

    //private List<AmenityRequestDTO> amenities;
    //private Set<AmenityRequestDTO> amenities;


    private List<AvailabilityRequestDTO> availabilityList;
}