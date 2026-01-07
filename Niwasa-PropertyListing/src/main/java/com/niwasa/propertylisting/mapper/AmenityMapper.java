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
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface AmenityMapper {
    
    @Mapping(target = "icon", source = "icon", qualifiedByName = "multipartFileToBytes")
    // Temporarily commented out until database is updated
    /*
    @Mapping(target = "iconContentType", source = "icon", qualifiedByName = "getContentType")
    @Mapping(target = "iconFileName", source = "icon", qualifiedByName = "getFileName")
    @Mapping(target = "isActive", constant = "true")
    */
    @Mapping(target = "properties", ignore = true)
    Amenity toEntity(AmenityRequestDTO dto);
    
    AmenityResponseDTO toDTO(Amenity entity);
    
    @Mapping(target = "icon", source = "icon")
    AmenityWithIconDTO toDTOWithIcon(Amenity entity);
    
    List<AmenityResponseDTO> toDTOList(List<Amenity> entities);
    
    Set<AmenityResponseDTO> toDTOSet(Set<Amenity> entities);
    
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
    
    // Temporarily commented out until database is updated
    /*
    @Named("getContentType")
    default String getContentType(MultipartFile file) {
        return file != null ? file.getContentType() : null;
    }
    
    @Named("getFileName")
    default String getFileName(MultipartFile file) {
        return file != null ? file.getOriginalFilename() : null;
    }
    */
}

