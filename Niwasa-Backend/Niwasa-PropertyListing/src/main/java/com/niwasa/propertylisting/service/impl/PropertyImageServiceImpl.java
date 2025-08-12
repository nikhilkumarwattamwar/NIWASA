package com.niwasa.propertylisting.service.impl;

import com.niwasa.propertylisting.dto.PropertyImageRequestDTO;
import com.niwasa.propertylisting.dto.PropertyImageResponseDTO;
import com.niwasa.propertylisting.entity.Property;
import com.niwasa.propertylisting.entity.PropertyImage;
import com.niwasa.propertylisting.exception.ResourceNotFoundException;
import com.niwasa.propertylisting.repository.PropertyImageRepository;
import com.niwasa.propertylisting.repository.PropertyRepository;
import com.niwasa.propertylisting.service.PropertyImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyImageServiceImpl implements PropertyImageService {

    private final PropertyImageRepository imageRepository;
    private final PropertyRepository propertyRepository;

    @Override
    public List<Long> saveImages(Long propertyId, List<MultipartFile> images) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + propertyId));

        List<Long> savedImageIds = new ArrayList<>();

        for (MultipartFile imageFile : images) {
            try {
                byte[] imageData = imageFile.getBytes();

                PropertyImage image = PropertyImage.builder()
                        .imageData(imageData)
                        .property(property)
                        .build();

                PropertyImage savedImage = imageRepository.save(image);
                savedImageIds.add(savedImage.getId());

            } catch (IOException e) {
                log.error("Failed to process image file for propertyId: {}", propertyId, e);
                throw new RuntimeException("Failed to read image data");
            }
        }

        return savedImageIds;
    }

    @Override
    public List<Long> saveBase64Images(Long propertyId, List<PropertyImageRequestDTO> imageRequests) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + propertyId));

        List<Long> savedImageIds = new ArrayList<>();

        for (PropertyImageRequestDTO imageRequest : imageRequests) {
            try {
                if (imageRequest.getBase64Image() != null && !imageRequest.getBase64Image().isEmpty()) {
                    byte[] imageData = Base64.getDecoder().decode(imageRequest.getBase64Image());

                    PropertyImage image = PropertyImage.builder()
                            .imageData(imageData)
                            .property(property)
                            .build();

                    PropertyImage savedImage = imageRepository.save(image);
                    savedImageIds.add(savedImage.getId());
                }
            } catch (IllegalArgumentException e) {
                log.error("Failed to decode base64 image for propertyId: {}", propertyId, e);
                throw new RuntimeException("Invalid base64 image data");
            }
        }

        return savedImageIds;
    }

    @Override
    public void updateImages(Long propertyId, List<MultipartFile> newImages) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + propertyId));

        List<PropertyImage> existingImages = imageRepository.findByPropertyId(propertyId);
        imageRepository.deleteAll(existingImages);

        saveImages(propertyId, newImages);
    }

    @Override
    public List<PropertyImageResponseDTO> getImagesForProperty(Long propertyId) {
        List<PropertyImage> images = imageRepository.findByPropertyId(propertyId);
        return images.stream()
                .map(image -> PropertyImageResponseDTO.builder()
                        .id(image.getId())
                        .imageBase64(Base64.getEncoder().encodeToString(image.getImageData()))
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public PropertyImage getImageById(Long propertyId, Long imageId) {
        PropertyImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + imageId));

        if (!image.getProperty().getId().equals(propertyId)) {
            throw new IllegalArgumentException("Image does not belong to the given property");
        }

        return image;
    }

    @Override
    public void deleteImageById(Long propertyId, Long imageId) {
        PropertyImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + imageId));

        if (!image.getProperty().getId().equals(propertyId)) {
            throw new IllegalArgumentException("Image does not belong to the given property");
        }

        imageRepository.delete(image);
    }
}

