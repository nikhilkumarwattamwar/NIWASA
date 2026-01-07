
package com.niwasa.propertylisting.service.impl;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.dto.AmenityWithIconDTO;
import com.niwasa.propertylisting.dto.PropertyAmenityDTO;
import com.niwasa.propertylisting.entity.Amenity;
import com.niwasa.propertylisting.exception.InvalidInputException;
import com.niwasa.propertylisting.exception.ResourceNotFoundException;
import com.niwasa.propertylisting.mapper.AmenityMapper;
import com.niwasa.propertylisting.repository.AmenityRepository;
import com.niwasa.propertylisting.service.AmenityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AmenityServiceImpl implements AmenityService {

    private final AmenityRepository amenityRepository;
    private final AmenityMapper amenityMapper;

    @Override
    @Transactional
    public AmenityResponseDTO createAmenity(AmenityRequestDTO requestDTO) {
        log.info("Creating new amenity: {}", requestDTO.getName());
        
        try {
            validateAmenityRequest(requestDTO);
            
            // Check if amenity with same name already exists
            if (amenityRepository.existsByName(requestDTO.getName())) {
                throw new InvalidInputException("Amenity with name '" + requestDTO.getName() + "' already exists");
            }
            
            Amenity amenity = amenityMapper.toEntity(requestDTO);
            

            if (requestDTO.getIcon() != null && !requestDTO.getIcon().isEmpty()) {
                try {
                    amenity.setIcon(requestDTO.getIcon().getBytes());
                    // Temporarily commented out until database is updated
                    /*
                    amenity.setIconContentType(requestDTO.getIcon().getContentType());
                    amenity.setIconFileName(requestDTO.getIcon().getOriginalFilename());
                    */
                    log.info("Icon uploaded for amenity: {} ({} bytes)", requestDTO.getName(), amenity.getIcon().length);
                } catch (IOException e) {
                    log.error("Failed to process icon for amenity: {}", requestDTO.getName(), e);
                    throw new RuntimeException("Failed to process icon upload", e);
                }
            }
            
            Amenity savedAmenity = amenityRepository.save(amenity);
            log.info("Amenity created with id: {}", savedAmenity.getId());
            
            return amenityMapper.toDTO(savedAmenity);
        } catch (Exception e) {
            log.error("Failed to create amenity: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create amenity: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AmenityResponseDTO getAmenityById(Long id) {
        log.info("Fetching amenity with id: {}", id);
        
        if (id == null || id <= 0) {
            throw new InvalidInputException("Invalid amenity ID: " + id);
        }
        
        try {
            Amenity amenity = amenityRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Amenity not found with id: " + id));
            
            return amenityMapper.toDTO(amenity);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch amenity with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch amenity", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AmenityResponseDTO> getAllAmenities() {
        log.info("Fetching all amenities");
        
        try {
            return amenityRepository.findAll()
                    .stream()
                    .map(amenityMapper::toDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to fetch all amenities: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch amenities", e);
        }
    }

    @Override
    @Transactional
    public void deleteAmenity(Long id) {
        log.info("Deleting amenity with id: {}", id);
        
        if (id == null || id <= 0) {
            throw new InvalidInputException("Invalid amenity ID: " + id);
        }
        
        try {
            if (!amenityRepository.existsById(id)) {
                throw new ResourceNotFoundException("Amenity not found with id: " + id);
            }
            
            amenityRepository.deleteById(id);
            log.info("Amenity deleted with id: {}", id);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to delete amenity with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to delete amenity", e);
        }
    }

    private void validateAmenityRequest(AmenityRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidInputException("Amenity request cannot be null");
        }
        
        if (!StringUtils.hasText(requestDTO.getName())) {
            throw new InvalidInputException("Amenity name is required");
        }
        
        if (requestDTO.getName().length() < 2 || requestDTO.getName().length() > 100) {
            throw new InvalidInputException("Amenity name must be between 2 and 100 characters");
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean validateAmenityIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return true;
        }
        
        try {
            List<Amenity> foundAmenities = amenityRepository.findAllById(ids);
            boolean isValid = foundAmenities.size() == ids.size();
            
            if (!isValid) {
                log.warn("Amenity validation failed: {} out of {} IDs are valid", foundAmenities.size(), ids.size());
            }
            
            return isValid;
        } catch (Exception e) {
            log.error("Failed to validate amenity IDs: {}", e.getMessage(), e);
            return false;
        }
    }
}






