package com.niwasa.propertylisting.controller;

import com.niwasa.propertylisting.dto.PricingDetailRequestDTO;
import com.niwasa.propertylisting.dto.PricingDetailResponseDTO;
import com.niwasa.propertylisting.service.PricingDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/properties/{propertyId}/pricing")
@RequiredArgsConstructor
public class PricingController {

    private final PricingDetailService pricingService;

    @PostMapping
    public ResponseEntity<PricingDetailResponseDTO> createOrUpdatePricing(
            @PathVariable Long propertyId,
            @RequestBody PricingDetailRequestDTO pricingRequestDTO
    ) {
        PricingDetailResponseDTO response = pricingService.createOrUpdatePricing(propertyId, pricingRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<PricingDetailResponseDTO> getPricing(
            @PathVariable Long propertyId
    ) {
        PricingDetailResponseDTO pricing = pricingService.getPricingByPropertyId(propertyId);
        return ResponseEntity.ok(pricing);
    }
}
