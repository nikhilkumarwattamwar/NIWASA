package com.niwasa.propertylisting.service.impl;

import com.niwasa.propertylisting.dto.PricingDetailRequestDTO;
import com.niwasa.propertylisting.dto.PricingDetailResponseDTO;
import com.niwasa.propertylisting.entity.PricingDetail;
import com.niwasa.propertylisting.entity.Property;
import com.niwasa.propertylisting.exception.ResourceNotFoundException;
import com.niwasa.propertylisting.mapper.PricingDetailMapper;
import com.niwasa.propertylisting.repository.PricingDetailRepository;
import com.niwasa.propertylisting.repository.PropertyRepository;
import com.niwasa.propertylisting.service.PricingDetailService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricingDetailServiceImpl implements PricingDetailService {

    private final PricingDetailRepository pricingRepository;
    private final PropertyRepository propertyRepository;
    private final PricingDetailMapper pricingMapper;

    @Override
    @Transactional
    public PricingDetailResponseDTO createOrUpdatePricing(Long propertyId, PricingDetailRequestDTO requestDTO) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + propertyId));

        PricingDetail pricing = pricingRepository.findByPropertyId(propertyId)
                .orElse(new PricingDetail());

        pricingMapper.updateEntityFromDTO(requestDTO, pricing); // or use toEntity if new
        pricing.setProperty(property);

        PricingDetail saved = pricingRepository.save(pricing);
        return pricingMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public PricingDetailResponseDTO getPricingByPropertyId(Long propertyId) {
        PricingDetail pricing = pricingRepository.findByPropertyId(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pricing not found for property id: " + propertyId));
        return pricingMapper.toDTO(pricing);
    }
}

