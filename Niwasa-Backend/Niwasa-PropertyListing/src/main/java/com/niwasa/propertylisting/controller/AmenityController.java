package com.niwasa.propertylisting.controller;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.service.AmenityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties/{propertyId}/amenities")
@RequiredArgsConstructor
public class AmenityController {

    private final AmenityService amenityService;

    @PostMapping
    public ResponseEntity<List<AmenityResponseDTO>> addAmenities(
            @PathVariable Long propertyId,
            @RequestBody List<AmenityRequestDTO> amenities
    ) {
        List<AmenityResponseDTO> response = amenityService.addAmenities(propertyId, amenities);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AmenityResponseDTO>> getAmenitiesByProperty(
            @PathVariable Long propertyId
    ) {
        List<AmenityResponseDTO> amenities = amenityService.getAmenitiesByPropertyId(propertyId);
        return ResponseEntity.ok(amenities);
    }

    @PutMapping("/{amenityId}")
    public ResponseEntity<AmenityResponseDTO> updateAmenity(
            @PathVariable Long propertyId,
            @PathVariable Long amenityId,
            @RequestBody AmenityRequestDTO amenityRequestDTO
    ) {
        AmenityResponseDTO updatedAmenity = amenityService.updateAmenity(propertyId, amenityId, amenityRequestDTO);
        return ResponseEntity.ok(updatedAmenity);
    }

    @DeleteMapping("/{amenityId}")
    public ResponseEntity<Void> deleteAmenity(
            @PathVariable Long propertyId,
            @PathVariable Long amenityId
    ) {
        amenityService.deleteAmenity(propertyId, amenityId);
        return ResponseEntity.noContent().build();
    }
}

