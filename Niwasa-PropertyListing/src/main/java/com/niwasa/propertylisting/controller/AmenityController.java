package com.niwasa.propertylisting.controller;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.dto.AmenityWithIconDTO;
import com.niwasa.propertylisting.dto.PropertyAmenityDTO;
import com.niwasa.propertylisting.service.AmenityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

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


    @GetMapping
    public ResponseEntity<List<AmenityResponseDTO>> getAllAmenities() {
        log.info("Fetching all amenities");
        List<AmenityResponseDTO> amenities = amenityService.getAllAmenities();
        return ResponseEntity.ok(amenities);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAmenity(@PathVariable Long id) {
        log.info("Deleting amenity with id: {}", id);
        amenityService.deleteAmenity(id);
        return ResponseEntity.noContent().build();
    }

}

