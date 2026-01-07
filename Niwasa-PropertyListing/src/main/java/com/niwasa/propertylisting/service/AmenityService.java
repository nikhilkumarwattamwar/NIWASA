package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.dto.AmenityWithIconDTO;
import com.niwasa.propertylisting.dto.PropertyAmenityDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

public interface AmenityService {

    AmenityResponseDTO createAmenity(AmenityRequestDTO requestDTO);

    AmenityResponseDTO getAmenityById(Long id);

    List<AmenityResponseDTO> getAllAmenities();

    void deleteAmenity(Long id);

    // Method needed by PropertyService for validation
    boolean validateAmenityIds(Set<Long> ids);
}

