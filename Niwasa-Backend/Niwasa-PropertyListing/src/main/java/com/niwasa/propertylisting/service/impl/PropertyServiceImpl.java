package com.niwasa.propertylisting.service.impl;

import com.niwasa.propertylisting.dto.AvailabilityRequestDTO;
import com.niwasa.propertylisting.dto.PropertyRequestDTO;
import com.niwasa.propertylisting.dto.PropertyResponseDTO;
import com.niwasa.propertylisting.dto.PropertyStatusUpdateDTO;
import com.niwasa.propertylisting.entity.*;
import com.niwasa.propertylisting.exception.InvalidInputException;
import com.niwasa.propertylisting.exception.ResourceNotFoundException;
import com.niwasa.propertylisting.mapper.PropertyMapper;
import com.niwasa.propertylisting.repository.AmenityRepository;
import com.niwasa.propertylisting.repository.PropertyRepository;
import com.niwasa.propertylisting.service.AmenityService;
import com.niwasa.propertylisting.service.PropertyService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;
    private final PropertyMapper propertyMapper;
    private final AmenityRepository amenityRepository;
    private final AmenityService amenityService;


    @Override
    @Transactional
    public PropertyResponseDTO createProperty(PropertyRequestDTO requestDTO, Long hostId) {
        log.info("Creating property for hostId: {}", hostId);

        try {
            validatePropertyRequest(requestDTO);

            Property property = propertyMapper.toEntity(requestDTO);
            property.setHostId(hostId);
            property.setIsDeleted(false);
            property.setIsActive(true);

           /* Set<Amenity> processedAmenities = new HashSet<>();
            if (requestDTO.getAmenities() != null) {
                for (AmenityRequestDTO amenityDTO : requestDTO.getAmenities()) {
                    Amenity existing = amenityRepository.findByName(amenityDTO.getName()).orElse(null);
                    if (existing != null) {
                        processedAmenities.add(existing);
                    } else {
                        Amenity newAmenity = Amenity.builder().name(amenityDTO.getName()).build();
                        processedAmenities.add(amenityRepository.save(newAmenity));
                    }
                }
            }
            property.setAmenities(processedAmenities);
*/

            Set<Amenity> processedAmenities = new HashSet<>();
            Set<Long> amenityIds = requestDTO.getAmenityIDs();
            log.info("Processing amenity IDs: {}", amenityIds);
            
            if (amenityIds != null && !amenityIds.isEmpty()) {
                List<Amenity> foundAmenities = amenityRepository.findAllById(amenityIds);
                log.info("Found {} amenities from database", foundAmenities.size());
                
                if (!foundAmenities.isEmpty()) {
                    processedAmenities.addAll(foundAmenities);
                    
                    // Log warning for missing amenity IDs
                    Set<Long> foundIds = foundAmenities.stream()
                            .map(Amenity::getId)
                            .collect(Collectors.toSet());
                    Set<Long> missingIds = amenityIds.stream()
                            .filter(id -> !foundIds.contains(id))
                            .collect(Collectors.toSet());
                    
                    if (!missingIds.isEmpty()) {
                        log.warn("Some amenity IDs not found during property creation: {}", missingIds);
                    }
                    
                    log.info("Linked {} amenities to property: {}", processedAmenities.size(), 
                            processedAmenities.stream().map(Amenity::getName).collect(Collectors.toList()));
                } else {
                    log.warn("No amenities found for the provided IDs: {}", amenityIds);
                }
            } else {
                log.info("No amenity IDs provided or empty list");
            }
            
            property.setAmenities(processedAmenities);
            log.info("Property amenities set: {}", property.getAmenities().size());
            
            // Ensure bidirectional relationship is maintained
            for (Amenity amenity : processedAmenities) {
                if (amenity.getProperties() == null) {
                    amenity.setProperties(new HashSet<>());
                }
                amenity.getProperties().add(property);
            }


            if (requestDTO.getPricingDetail() != null) {
                PricingDetail pricingDetail = property.getPricingDetail();
                pricingDetail.setProperty(property);
            }

            List<MultipartFile> imageFiles = requestDTO.getImages();
            if (imageFiles != null && !imageFiles.isEmpty()) {
                List<PropertyImage> propertyImages = new ArrayList<>();
                for (MultipartFile file : imageFiles) {
                    if (!file.isEmpty()) {
                        PropertyImage image = new PropertyImage();
                        image.setImageData(file.getBytes());
                        image.setProperty(property);
                        propertyImages.add(image);
                    }
                }
                property.setImages(propertyImages);
            }

            if (requestDTO.getAvailabilityList() != null) {
                List<Availability> availabilityList = new ArrayList<>();
                for (AvailabilityRequestDTO availabilityDTO : requestDTO.getAvailabilityList()) {
                    Availability availability = Availability.builder()
                            .availableDate(availabilityDTO.getAvailableDate())
                            .isAvailable(availabilityDTO.getIsAvailable())
                            .property(property)
                            .build();
                    availabilityList.add(availability);
                }
                property.setAvailabilityList(availabilityList);
            }

            Property savedProperty = propertyRepository.save(property);
            log.info("Property saved with id: {}", savedProperty.getId());

            return propertyMapper.toResponseDTO(savedProperty);

        } catch (Exception e) {
            log.error("Failed to create property: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create property: " + e.getMessage(), e);
        }
    }


    @Override
    @Transactional(readOnly = true)
    public List<PropertyResponseDTO> getAllProperties() {
        log.info("Fetching all active properties");

        try {
            return propertyRepository.findAllActiveWithDetails()
                    .stream()
                    .map(this::enrichPropertyWithDetails)
                    .map(propertyMapper::toResponseDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to fetch all properties: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch properties", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyResponseDTO getPropertyById(Long id) {
        log.info("Fetching property with id: {}", id);

        if (id == null || id <= 0) {
            throw new InvalidInputException("Invalid property ID: " + id);
        }

        try {
            Property property = getPropertyWithAllDetails(id);
            return propertyMapper.toResponseDTO(property);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch property with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch property", e);
        }
    }



    @Override
    @Transactional
    public PropertyResponseDTO updateProperty(Long propertyId, PropertyRequestDTO requestDTO, Long hostId) {
        log.info("Updating property with id: {} for hostId: {}", propertyId, hostId);

        try {
            validatePropertyRequest(requestDTO);

            Property existingProperty = propertyRepository.findByIdAndHostId(propertyId, hostId)
                    .orElseThrow(() -> new EntityNotFoundException("Property not found for id: " + propertyId + " and hostId: " + hostId));

            existingProperty.setTitle(requestDTO.getTitle());
            existingProperty.setDescription(requestDTO.getDescription());
            existingProperty.setFullAddress(requestDTO.getFullAddress());
            existingProperty.setLatitude(requestDTO.getLatitude());
            existingProperty.setLongitude(requestDTO.getLongitude());

            // Handle amenity updates
            if (requestDTO.getAmenityIDs() != null) {
                Set<Amenity> updatedAmenities = new HashSet<>();
                Set<Long> amenityIds = requestDTO.getAmenityIDs();
                
                if (!amenityIds.isEmpty()) {
                    List<Amenity> foundAmenities = amenityRepository.findAllById(amenityIds);
                    if (!foundAmenities.isEmpty()) {
                        updatedAmenities.addAll(foundAmenities);
                        
                        // Log warning for missing amenity IDs
                        Set<Long> foundIds = foundAmenities.stream()
                                .map(Amenity::getId)
                                .collect(Collectors.toSet());
                        Set<Long> missingIds = amenityIds.stream()
                                .filter(id -> !foundIds.contains(id))
                                .collect(Collectors.toSet());
                        
                        if (!missingIds.isEmpty()) {
                            log.warn("Some amenity IDs not found during update: {}", missingIds);
                        }
                    }
                }
                
                // Clear existing amenities and set new ones
                existingProperty.getAmenities().clear();
                existingProperty.getAmenities().addAll(updatedAmenities);
                
                // Ensure bidirectional relationship is maintained
                for (Amenity amenity : updatedAmenities) {
                    if (amenity.getProperties() == null) {
                        amenity.setProperties(new HashSet<>());
                    }
                    amenity.getProperties().add(existingProperty);
                }
                
                log.info("Updated property {} with {} amenities", propertyId, updatedAmenities.size());
            }

            if (requestDTO.getPricingDetail() != null) {
                PricingDetail pricingDetail = existingProperty.getPricingDetail();
                if (pricingDetail == null) {
                    pricingDetail = new PricingDetail();
                    pricingDetail.setProperty(existingProperty);
                    existingProperty.setPricingDetail(pricingDetail);
                }
                pricingDetail.setBasePrice(requestDTO.getPricingDetail().getBasePrice());
                pricingDetail.setDiscount(requestDTO.getPricingDetail().getDiscount());
                pricingDetail.setOccasion(requestDTO.getPricingDetail().getOccasion());
            }

            List<MultipartFile> newImageFiles = requestDTO.getImages();
            if (newImageFiles != null && !newImageFiles.isEmpty()) {
                List<PropertyImage> updatedImages = new ArrayList<>();
                for (MultipartFile file : newImageFiles) {
                    if (!file.isEmpty()) {
                        PropertyImage image = new PropertyImage();
                        image.setImageData(file.getBytes());
                        image.setProperty(existingProperty);
                        updatedImages.add(image);
                    }
                }
                existingProperty.getImages().clear();
                existingProperty.getImages().addAll(updatedImages);
            }

            if (requestDTO.getAvailabilityList() != null) {
                existingProperty.getAvailabilityList().clear();
                for (AvailabilityRequestDTO availabilityDTO : requestDTO.getAvailabilityList()) {
                    Availability availability = Availability.builder()
                            .availableDate(availabilityDTO.getAvailableDate())
                            .isAvailable(availabilityDTO.getIsAvailable())
                            .property(existingProperty)
                            .build();
                    existingProperty.getAvailabilityList().add(availability);
                }
            }

            Property updatedProperty = propertyRepository.save(existingProperty);
            propertyRepository.flush();

            log.info("Property updated with id: {}", updatedProperty.getId());

            return propertyMapper.toResponseDTO(existingProperty);

        } catch (Exception e) {
            log.error("Error updating property: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update property: " + e.getMessage(), e);
        }
    }


    @Override
    @Transactional
    public void softDeleteProperty(Long id) {
        log.info("Soft deleting property with id: {}", id);

        if (id == null || id <= 0) {
            throw new InvalidInputException("Invalid property ID: " + id);
        }

        try {
            Property property = propertyRepository.findActiveById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + id));
            property.setIsDeleted(true);
            propertyRepository.save(property);
            log.info("Property {} soft deleted successfully", id);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to soft delete property with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to soft delete property", e);
        }
    }


    @Override
    public PropertyResponseDTO updatePropertyStatus(Long propertyId, PropertyStatusUpdateDTO request) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        if (!request.getIsActive() && (request.getInactiveReason() == null || request.getInactiveReason().isBlank())) {
            throw new IllegalArgumentException("Reason is required when setting property to inactive");
        }

        property.setIsActive(request.getIsActive());
        property.setInactiveReason(request.getIsActive() ? null : request.getInactiveReason());

        Property savedProperty = propertyRepository.save(property);

        return propertyMapper.toResponseDTO(savedProperty);
    }




    private Property getPropertyWithAllDetails(Long propertyId) {
        log.info("Fetching property with details for id: {}", propertyId);
        
        try {

            Property property = propertyRepository.findActiveByIdWithPricingAndAmenities(propertyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + propertyId));
            
            log.info("Fetched property with pricing and amenities. Pricing: {}, Amenities: {}", 
                property.getPricingDetail() != null ? "present" : "null",
                property.getAmenities() != null ? property.getAmenities().size() : 0);
            

            try {
                Property propertyWithImages = propertyRepository.findActiveByIdWithImages(propertyId)
                        .orElse(property);
                if (propertyWithImages.getImages() != null) {
                    property.setImages(propertyWithImages.getImages());
                    log.info("Fetched {} images for property {}", property.getImages().size(), propertyId);
                } else {
                    log.info("No images found for property {}", propertyId);
                }
            } catch (Exception e) {
                log.warn("Failed to fetch images for property {}: {}", propertyId, e.getMessage());
            }
            

            try {
                Property propertyWithAvailability = propertyRepository.findActiveByIdWithAvailability(propertyId)
                        .orElse(property);
                if (propertyWithAvailability.getAvailabilityList() != null) {
                    property.setAvailabilityList(propertyWithAvailability.getAvailabilityList());
                    log.info("Fetched {} availability records for property {}", property.getAvailabilityList().size(), propertyId);
                } else {
                    log.info("No availability records found for property {}", propertyId);
                }
            } catch (Exception e) {
                log.warn("Failed to fetch availability for property {}: {}", propertyId, e.getMessage());
            }
            
            log.info("Final property state - Pricing: {}, Amenities: {}, Images: {}, Availability: {}", 
                property.getPricingDetail() != null ? "present" : "null",
                property.getAmenities() != null ? property.getAmenities().size() : 0,
                property.getImages() != null ? property.getImages().size() : 0,
                property.getAvailabilityList() != null ? property.getAvailabilityList().size() : 0);
            
            return property;
            
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch property with details for id {}: {}", propertyId, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch property details", e);
        }
    }

    private Property enrichPropertyWithDetails(Property property) {
        try {
            return getPropertyWithAllDetails(property.getId());
        } catch (Exception e) {
            log.warn("Failed to enrich property {} with details: {}", property.getId(), e.getMessage());
            return property;
        }
    }


    private void validatePropertyRequest(PropertyRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidInputException("Property request cannot be null");
        }
        
        if (requestDTO.getHostId() == null || requestDTO.getHostId() <= 0) {
            throw new InvalidInputException("Valid host ID is required");
        }
        
        if (requestDTO.getTitle() == null || requestDTO.getTitle().trim().isEmpty()) {
            throw new InvalidInputException("Title is required");
        }
        
        if (requestDTO.getDescription() == null || requestDTO.getDescription().trim().isEmpty()) {
            throw new InvalidInputException("Description is required");
        }
        
        if (requestDTO.getFullAddress() == null || requestDTO.getFullAddress().trim().isEmpty()) {
            throw new InvalidInputException("Full address is required");
        }
        
        // Validate amenity IDs if provided
        if (requestDTO.getAmenityIDs() != null && !requestDTO.getAmenityIDs().isEmpty()) {
            validateAmenityIds(requestDTO.getAmenityIDs());
        }
    }
    
    private void validateAmenityIds(Set<Long> amenityIds) {
        if (amenityIds == null || amenityIds.isEmpty()) {
            return;
        }
        
        Set<Long> invalidIds = amenityIds.stream()
                .filter(id -> id == null || id <= 0)
                .collect(Collectors.toSet());
        
        if (!invalidIds.isEmpty()) {
            throw new InvalidInputException("Invalid amenity IDs found: " + invalidIds);
        }
        boolean isValid = amenityService.validateAmenityIds(amenityIds);
        if (!isValid) {
            throw new InvalidInputException("Some amenity IDs do not exist in the database");
        }
    }
}
