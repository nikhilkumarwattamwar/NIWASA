package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.AvailabilityRequestDTO;
import com.niwasa.propertylisting.dto.AvailabilityResponseDTO;
import com.niwasa.propertylisting.entity.Property;

import java.time.LocalDate;
import java.util.List;

public interface AvailabilityService {
    void saveAvailability(Property property, List<AvailabilityRequestDTO> availabilityDTOs);
    void updateAvailability(Property property, List<AvailabilityRequestDTO> availabilityDTOs);
    List<AvailabilityResponseDTO> getAvailabilityForProperty(Long propertyId);
    void removeAvailabilityDate(Long propertyId, LocalDate date);
    List<AvailabilityResponseDTO> setAvailability(Long propertyId, List<AvailabilityRequestDTO> availabilityDTOs);

}
