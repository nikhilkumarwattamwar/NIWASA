package com.niwasa.propertylisting.controller;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.dto.AmenityWithIconDTO;
import com.niwasa.propertylisting.service.AmenityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@RestController
@RequestMapping("/api/amenities")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AmenityController {

    private final AmenityService amenityService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AmenityResponseDTO> createAmenity(@ModelAttribute AmenityRequestDTO requestDTO) {
        log.info("Creating amenity: {}", requestDTO.getName());
        AmenityResponseDTO createdAmenity = amenityService.createAmenity(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAmenity);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AmenityResponseDTO> getAmenityById(@PathVariable Long id) {
        log.info("Fetching amenity with id: {}", id);
        AmenityResponseDTO amenity = amenityService.getAmenityById(id);
        return ResponseEntity.ok(amenity);
    }

    @GetMapping("/{id}/with-icon")
    public ResponseEntity<AmenityWithIconDTO> getAmenityWithIconById(@PathVariable Long id) {
        log.info("Fetching amenity with icon for id: {}", id);
        AmenityWithIconDTO amenity = amenityService.getAmenityWithIconById(id);
        return ResponseEntity.ok(amenity);
    }

    @GetMapping
    public ResponseEntity<List<AmenityResponseDTO>> getAllAmenities() {
        log.info("Fetching all amenities");
        List<AmenityResponseDTO> amenities = amenityService.getAllAmenities();
        return ResponseEntity.ok(amenities);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AmenityResponseDTO> updateAmenity(@PathVariable Long id, @ModelAttribute AmenityRequestDTO requestDTO) {
        log.info("Updating amenity with id: {}", id);
        AmenityResponseDTO updatedAmenity = amenityService.updateAmenity(id, requestDTO);
        return ResponseEntity.ok(updatedAmenity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAmenity(@PathVariable Long id) {
        log.info("Deleting amenity with id: {}", id);
        amenityService.deleteAmenity(id);
        return ResponseEntity.noContent().build();
    }

}

