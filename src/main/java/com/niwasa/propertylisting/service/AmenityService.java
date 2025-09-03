package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.dto.AmenityWithIconDTO;

import java.util.List;
import java.util.Set;

public interface AmenityService {

    AmenityResponseDTO createAmenity(AmenityRequestDTO requestDTO);

    AmenityResponseDTO getAmenityById(Long id);

    AmenityWithIconDTO getAmenityWithIconById(Long id);

    List<AmenityResponseDTO> getAllAmenities();

    AmenityResponseDTO updateAmenity(Long id, AmenityRequestDTO requestDTO);

    void deleteAmenity(Long id);

    boolean validateAmenityIds(Set<Long> ids);
}

