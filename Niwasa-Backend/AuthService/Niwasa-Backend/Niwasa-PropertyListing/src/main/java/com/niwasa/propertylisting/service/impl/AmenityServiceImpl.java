
package com.niwasa.propertylisting.service.impl;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.entity.Amenity;
import com.niwasa.propertylisting.entity.Property;
import com.niwasa.propertylisting.mapper.AmenityMapper;
import com.niwasa.propertylisting.repository.AmenityRepository;
import com.niwasa.propertylisting.repository.PropertyRepository;
import com.niwasa.propertylisting.service.AmenityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AmenityServiceImpl implements AmenityService {

    private final PropertyRepository propertyRepository;
    private final AmenityRepository amenityRepository;
    private final AmenityMapper amenityMapper;

   /* @Override
    public List<AmenityResponseDTO> addAmenity(List<AmenityRequestDTO> requestList) {
        List<AmenityResponseDTO> responseList = new ArrayList<>();

        for (AmenityRequestDTO request : requestList) {
            Optional<Amenity> existing = amenityRepository.findByName(request.getName());
            if (existing.isPresent()) {
                throw new RuntimeException("Amenity already exists with name: " + request.getName());
            }

            Amenity amenity = amenityMapper.toEntity(request); // using MapStruct here

            Amenity saved = amenityRepository.save(amenity);
            responseList.add(amenityMapper.toDTO(saved)); // using MapStruct here
        }

        return responseList;
    }
*/

    @Override
    public List<AmenityResponseDTO> addAmenities(Long propertyId, List<AmenityRequestDTO> requestList) {
        log.info("Adding amenities for property: {}", propertyId);
        
        Property property = propertyRepository.findActiveById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found or inactive"));

        Set<Amenity> amenities = new HashSet<>();

        for (AmenityRequestDTO request : requestList) {
            // Find existing amenity or create new one
            Amenity amenity = amenityRepository.findByName(request.getName())
                    .orElseGet(() -> {
                        Amenity newAmenity = amenityMapper.toEntity(request);
                        return amenityRepository.save(newAmenity);
                    });
            amenities.add(amenity);
        }

        // Set the amenities to the property
        property.setAmenities(amenities);
        Property savedProperty = propertyRepository.save(property);
        
        log.info("Successfully added {} amenities to property {}", amenities.size(), propertyId);
        
        return amenityMapper.toDTOList(new ArrayList<>(savedProperty.getAmenities()));
    }

    @Override
    public List<AmenityResponseDTO> getAmenitiesByPropertyId(Long propertyId) {
        Property property = propertyRepository.findActiveById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found or inactive"));

        return amenityMapper.toDTOList(new ArrayList<>(property.getAmenities()));
    }

    @Override
    public AmenityResponseDTO updateAmenity(Long propertyId, Long amenityId, AmenityRequestDTO dto) {
        Property property = propertyRepository.findActiveById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found or inactive"));

        Amenity amenity = amenityRepository.findById(amenityId)
                .orElseThrow(() -> new RuntimeException("Amenity not found"));

        if (!property.getAmenities().contains(amenity)) {
            throw new RuntimeException("Amenity not assigned to this property");
        }

        amenity.setName(dto.getName());
        amenity.setIcon(dto.getIcon());
        Amenity updated = amenityRepository.save(amenity);

        return amenityMapper.toDTO(updated);
    }

    @Override
    public void deleteAmenity(Long propertyId, Long amenityId) {
        Property property = propertyRepository.findActiveById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found or inactive"));

        Amenity amenity = amenityRepository.findById(amenityId)
                .orElseThrow(() -> new RuntimeException("Amenity not found"));

        property.getAmenities().remove(amenity);
        propertyRepository.save(property);

        if (amenityRepository.count() == 1) {
            amenityRepository.delete(amenity);
        }
    }


}

