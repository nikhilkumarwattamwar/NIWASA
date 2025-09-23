package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;

import java.util.List;

public interface AmenityService {
    //List<AmenityResponseDTO> addAmenity(List<AmenityRequestDTO> request );


    List<AmenityResponseDTO> addAmenities(Long propertyId, List<AmenityRequestDTO> request);
    List<AmenityResponseDTO> getAmenitiesByPropertyId(Long propertyId);
    AmenityResponseDTO updateAmenity(Long propertyId, Long amenityId, AmenityRequestDTO requestDTO);
    void deleteAmenity(Long propertyId, Long amenityId);
}

