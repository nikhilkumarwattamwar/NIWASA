package com.niwasa.propertylisting.controller;

import com.niwasa.propertylisting.dto.AvailabilityRequestDTO;
import com.niwasa.propertylisting.dto.AvailabilityResponseDTO;
import com.niwasa.propertylisting.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/properties/{propertyId}/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @PostMapping
    public ResponseEntity<List<AvailabilityResponseDTO>> setAvailability(
            @PathVariable Long propertyId,
            @RequestBody List<AvailabilityRequestDTO> availabilityRequestList
    ) {
        List<AvailabilityResponseDTO> updatedAvailability = availabilityService.setAvailability(propertyId, availabilityRequestList);
        return new ResponseEntity<>(updatedAvailability, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AvailabilityResponseDTO>> getAvailability(
            @PathVariable Long propertyId
    ) {
        List<AvailabilityResponseDTO> availabilityList =
                availabilityService.getAvailabilityForProperty(propertyId);
        return ResponseEntity.ok(availabilityList);
    }

    @DeleteMapping("/{date}")
    public ResponseEntity<Void> deleteAvailability(
            @PathVariable Long propertyId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        availabilityService.removeAvailabilityDate(propertyId, date);
        return ResponseEntity.noContent().build();
    }
}

