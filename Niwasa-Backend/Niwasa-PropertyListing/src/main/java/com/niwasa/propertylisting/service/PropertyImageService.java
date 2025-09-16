package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.PropertyImageRequestDTO;
import com.niwasa.propertylisting.dto.PropertyImageResponseDTO;
import com.niwasa.propertylisting.entity.PropertyImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PropertyImageService {
    List<Long> saveImages(Long propertyId, List<MultipartFile> images);
    
    // New method for handling base64 images from JSON requests
    List<Long> saveBase64Images(Long propertyId, List<PropertyImageRequestDTO> imageRequests);
    
    void updateImages(Long propertyId, List<MultipartFile> newImages);
    
    List<PropertyImageResponseDTO> getImagesForProperty(Long propertyId);
    
    PropertyImage getImageById(Long propertyId, Long imageId);
    
    void deleteImageById(Long propertyId, Long imageId);
}

