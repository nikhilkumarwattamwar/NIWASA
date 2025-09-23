package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.PricingDetailRequestDTO;
import com.niwasa.propertylisting.dto.PricingDetailResponseDTO;
import com.niwasa.propertylisting.entity.Property;

public interface PricingDetailService {
    PricingDetailResponseDTO createOrUpdatePricing(Long propertyId, PricingDetailRequestDTO requestDTO);
    PricingDetailResponseDTO getPricingByPropertyId(Long propertyId);
}
