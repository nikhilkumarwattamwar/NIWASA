package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.PropertyRequestDTO;
import com.niwasa.propertylisting.dto.PropertyResponseDTO;
import com.niwasa.propertylisting.dto.PropertyStatusUpdateDTO;

import java.util.List;

public interface PropertyService {
    PropertyResponseDTO createProperty(PropertyRequestDTO request, Long hostId);
    PropertyResponseDTO getPropertyById(Long id);
    List<PropertyResponseDTO> getAllProperties();
    PropertyResponseDTO updateProperty(Long id, PropertyRequestDTO request, Long hostId);
//    PropertyResponseDTO updateProperty(Long id, PropertyRequestDTO request, List<MultipartFile> imageFiles);

    void softDeleteProperty(Long id);
    PropertyResponseDTO updatePropertyStatus(Long id, PropertyStatusUpdateDTO status);
}

