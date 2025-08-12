package com.niwasa.propertylisting.mapper;



import com.niwasa.propertylisting.dto.PropertyImageRequestDTO;
import com.niwasa.propertylisting.dto.PropertyImageResponseDTO;
import com.niwasa.propertylisting.entity.PropertyImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Base64;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PropertyImageMapper {
    
    @Mapping(target = "imageBase64", source = "imageData", qualifiedByName = "byteArrayToBase64")
    PropertyImageResponseDTO toDTO(PropertyImage image);
    
    List<PropertyImageResponseDTO> toDTOList(List<PropertyImage> images);

    PropertyImage toEntity(PropertyImageRequestDTO dto);
    List<PropertyImage> toEntityList(List<PropertyImageRequestDTO> dtoList);
    
    @Named("byteArrayToBase64")
    default String byteArrayToBase64(byte[] imageData) {
        if (imageData == null) {
            return null;
        }
        return Base64.getEncoder().encodeToString(imageData);
    }
}
