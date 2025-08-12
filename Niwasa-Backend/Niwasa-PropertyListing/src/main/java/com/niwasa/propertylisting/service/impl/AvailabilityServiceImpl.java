package com.niwasa.propertylisting.service.impl;

import com.niwasa.propertylisting.dto.AvailabilityRequestDTO;
import com.niwasa.propertylisting.dto.AvailabilityResponseDTO;
import com.niwasa.propertylisting.entity.Availability;
import com.niwasa.propertylisting.entity.Property;
import com.niwasa.propertylisting.exception.ResourceNotFoundException;
import com.niwasa.propertylisting.mapper.AvailabilityMapper;
import com.niwasa.propertylisting.repository.AvailabilityRepository;
import com.niwasa.propertylisting.repository.PropertyRepository;
import com.niwasa.propertylisting.service.AvailabilityService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AvailabilityServiceImpl implements AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final PropertyRepository propertyRepository;
    private final AvailabilityMapper availabilityMapper;

    @Override
    public void saveAvailability(Property property, List<AvailabilityRequestDTO> availabilityDTOs) {
        List<Availability> entities = availabilityDTOs.stream()
                .map(dto -> Availability.builder()
                        .availableDate(dto.getAvailableDate())
                        .isAvailable(dto.getIsAvailable())
                        .property(property)
                        .build())
                .collect(Collectors.toList());

        availabilityRepository.saveAll(entities);
    }

    @Override
    public void updateAvailability(Property property, List<AvailabilityRequestDTO> availabilityDTOs) {
        List<Availability> existing = availabilityRepository.findByPropertyId(property.getId());
        availabilityRepository.deleteAll(existing);

        saveAvailability(property, availabilityDTOs);
    }

    @Override
    public List<AvailabilityResponseDTO> getAvailabilityForProperty(Long propertyId) {
        return availabilityRepository.findByPropertyId(propertyId).stream()
                .map(a -> AvailabilityResponseDTO.builder()
                        .id(a.getId())
                        .availableDate(a.getAvailableDate())
                        .isAvailable(a.getIsAvailable())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void removeAvailabilityDate(Long propertyId, LocalDate date) {
        List<Availability> availabilityList = availabilityRepository.findByPropertyId(propertyId);
        availabilityList.stream()
                .filter(a -> a.getAvailableDate().equals(date))
                .findFirst()
                .ifPresent(availabilityRepository::delete);
    }

    @Override
    @Transactional
    public List<AvailabilityResponseDTO> setAvailability(Long propertyId, List<AvailabilityRequestDTO> availabilityDTOs) {
        Property property = propertyRepository.findActiveById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found or inactive with id: " + propertyId));

        // Delete existing availability
        availabilityRepository.deleteByPropertyId(propertyId);

        // Convert DTOs to entities and set property reference
        List<Availability> availabilityList = availabilityMapper.toEntityList(availabilityDTOs)
                .stream()
                .peek(av -> av.setProperty(property))
                .toList();

        // Save
        List<Availability> savedList = availabilityRepository.saveAll(availabilityList);
        return availabilityMapper.toDTOList(savedList);
    }
}
