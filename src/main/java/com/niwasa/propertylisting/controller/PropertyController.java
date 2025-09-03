package com.niwasa.propertylisting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niwasa.propertylisting.dto.PropertyRequestDTO;
import com.niwasa.propertylisting.dto.PropertyResponseDTO;
import com.niwasa.propertylisting.dto.PropertyStatusUpdateDTO;
import com.niwasa.propertylisting.service.PropertyService;
import com.niwasa.propertylisting.utility.PropertyFormRequestParser;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
@Slf4j
@Validated
public class PropertyController {

    private final PropertyService propertyService;
    private final ObjectMapper objectMapper;
    private final PropertyFormRequestParser formRequestParser;

    @PostMapping(value = "/create/form", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PropertyResponseDTO> createProperty(
            @RequestParam("hostId") @NotNull Long hostId,
            @RequestParam("title") @NotNull String title,
            @RequestParam("description") @NotNull String description,
            @RequestParam("fullAddress") @NotNull String fullAddress,
            @RequestParam(value = "latitude", required = false) Double latitude,
            @RequestParam(value = "longitude", required = false) Double longitude,
            @RequestParam(value = "pricingDetail", required = false) String pricingDetailJson,
            @RequestParam(value = "availabilityList", required = false) String availabilityListJson,
            @RequestParam(value = "amenityIds", required = false) String amenityIdsJson,
            @RequestParam(value = "images", required = false) List<MultipartFile> images,
            @RequestHeader(value = "X-User-Id", required = false) Long headerHostId
    ) {
        log.info("Creating property with form data for hostId: {}", hostId);

        try {
            PropertyRequestDTO requestDTO = formRequestParser.parseFormData(
                    hostId, title, description, fullAddress, latitude, longitude,
                    pricingDetailJson, availabilityListJson, amenityIdsJson, images
            );

            Long finalHostId = headerHostId != null ? headerHostId : hostId;
            PropertyResponseDTO response = propertyService.createProperty(requestDTO, finalHostId);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Failed to create property with form data: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process form data: " + e.getMessage(), e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponseDTO> getPropertyById(@PathVariable @NotNull Long id) {
        log.info("Fetching property with id: {}", id);
        PropertyResponseDTO response = propertyService.getPropertyById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PropertyResponseDTO>> getAllProperties() {
        log.info("Fetching all properties");
        List<PropertyResponseDTO> response = propertyService.getAllProperties();
        return ResponseEntity.ok(response);
    }

    @PutMapping(value = "/update/{propertyId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PropertyResponseDTO> updateProperty(
            @RequestHeader(value = "X-Host-Id", required = false) Long headerHostId,
            @PathVariable Long propertyId,
            @RequestParam("hostId") Long hostId,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("fullAddress") String fullAddress,
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude,
            @RequestParam("pricingDetail") String pricingDetailJson,
            @RequestParam("availabilityList") String availabilityListJson,
            @RequestParam("amenityIds") String amenityIdsJson,
            @RequestParam(value = "images", required = false) List<MultipartFile> images
    ) {
        try {
            PropertyRequestDTO requestDTO = formRequestParser.parseFormData(
                    hostId, title, description, fullAddress, latitude, longitude,
                    pricingDetailJson, availabilityListJson, amenityIdsJson, images
            );

            Long finalHostId = headerHostId != null ? headerHostId : hostId;
            PropertyResponseDTO response = propertyService.updateProperty(propertyId, requestDTO, finalHostId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to update property: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update property: " + e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDeleteProperty(@PathVariable @NotNull Long id) {
        log.info("Soft deleting property with id: {}", id);
        propertyService.softDeleteProperty(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{propertyId}/status")
    public ResponseEntity<PropertyResponseDTO> updateStatus(
            @PathVariable @NotNull Long propertyId,
            @Validated @RequestBody PropertyStatusUpdateDTO statusUpdateDTO
    ) {
        log.info("Updating isActive status for property {} to: {}", propertyId, statusUpdateDTO.getIsActive(), statusUpdateDTO.getInactiveReason());
        PropertyResponseDTO response = propertyService.updatePropertyStatus(propertyId, statusUpdateDTO);
        return ResponseEntity.ok(response);
    }
}
