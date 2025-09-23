package com.niwasa.propertylisting.controller;

import com.niwasa.propertylisting.dto.PropertyImageResponseDTO;
import com.niwasa.propertylisting.entity.PropertyImage;
import com.niwasa.propertylisting.service.PropertyImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/properties/{propertyId}/images")
@RequiredArgsConstructor
public class PropertyImageController {

    private final PropertyImageService imageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<Long>> uploadImages(
            @PathVariable Long propertyId,
            @RequestParam("images") List<MultipartFile> images
    ) {
        List<Long> imageIds = imageService.saveImages(propertyId, images);
        return new ResponseEntity<>(imageIds, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<PropertyImageResponseDTO>> getAllImages(
            @PathVariable Long propertyId
    ) {
        List<PropertyImageResponseDTO> images = imageService.getImagesForProperty(propertyId);
        return ResponseEntity.ok(images);
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<byte[]> getImage(
            @PathVariable Long propertyId,
            @PathVariable Long imageId
    ) {
        PropertyImage image = imageService.getImageById(propertyId, imageId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentLength(image.getImageData().length);
        headers.setContentDisposition(ContentDisposition.builder("inline")
                .filename("property_" + imageId + ".jpg")
                .build());

        return new ResponseEntity<>(image.getImageData(), headers, HttpStatus.OK);
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Long propertyId,
            @PathVariable Long imageId
    ) {
        imageService.deleteImageById(propertyId, imageId);
        return ResponseEntity.noContent().build();
    }
}

