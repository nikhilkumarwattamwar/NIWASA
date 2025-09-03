package com.niwasa.propertylisting.mapper;

import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.dto.AmenityWithIconDTO;
import com.niwasa.propertylisting.entity.Amenity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Mapper(componentModel = "spring")
public interface AmenityMapper {
    
    @Mapping(target = "icon", source = "icon", qualifiedByName = "multipartFileToBytes")

    @Mapping(target = "properties", ignore = true)
    Amenity toEntity(AmenityRequestDTO dto);
    
    AmenityResponseDTO toDTO(Amenity entity);
    
    @Mapping(target = "icon", source = "icon")
    AmenityWithIconDTO toDTOWithIcon(Amenity entity);

    @Named("multipartFileToBytes")
    default byte[] multipartFileToBytes(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert MultipartFile to bytes", e);
        }
    }

}

