package com.niwasa.propertylisting.service;

import com.niwasa.propertylisting.dto.PropertyImageRequestDTO;
import com.niwasa.propertylisting.dto.PropertyImageResponseDTO;
import com.niwasa.propertylisting.entity.PropertyImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PropertyImageService {
    List<Long> saveImages(Long propertyId, List<MultipartFile> images);

    List<PropertyImageResponseDTO> getImagesForProperty(Long propertyId);
    
    PropertyImage getImageById(Long propertyId, Long imageId);
    
    void deleteImageById(Long propertyId, Long imageId);
}

