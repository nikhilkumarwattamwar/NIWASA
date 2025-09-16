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

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricingDetailServiceImpl implements PricingDetailService {

    private final PricingDetailRepository pricingRepository;
    private final PropertyRepository propertyRepository;
    private final PricingDetailMapper pricingMapper;
    @Override
    public void savePricingDetail(Property property, PricingDetailRequestDTO pricingDTO) {
        PricingDetail pricing = PricingDetail.builder()
                .basePrice(pricingDTO.getBasePrice())
                .currency(pricingDTO.getCurrency())
                .discount(pricingDTO.getDiscount())
                .occasion(pricingDTO.getOccasion())
                .property(property)
                .build();

        pricingRepository.save(pricing);
    }

    @Override
    public void updatePricingDetail(Property property, PricingDetailRequestDTO pricingDTO) {
        Optional<PricingDetail> existingOpt = pricingRepository.findByPropertyId(property.getId());
        PricingDetail pricing = existingOpt.orElse(
                PricingDetail.builder().property(property).build()
        );

        pricing.setBasePrice(pricingDTO.getBasePrice());
        pricing.setCurrency(pricingDTO.getCurrency());
        pricing.setDiscount(pricingDTO.getDiscount());
        pricing.setOccasion(pricingDTO.getOccasion());

        pricingRepository.save(pricing);
    }

    @Override
    public PricingDetailResponseDTO getPricingDetail(Long propertyId) {
        return pricingRepository.findByPropertyId(propertyId)
                .map(p -> PricingDetailResponseDTO.builder()
                        .id(p.getId())
                        .basePrice(p.getBasePrice())
                        .currency(p.getCurrency())
                        .discount(p.getDiscount())
                        .occasion(p.getOccasion())
                        .build())
                .orElseThrow(() -> new RuntimeException("Pricing details not found"));
    }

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

