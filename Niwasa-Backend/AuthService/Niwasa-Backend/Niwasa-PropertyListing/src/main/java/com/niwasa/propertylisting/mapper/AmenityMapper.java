package com.niwasa.propertylisting.mapper;



import com.niwasa.propertylisting.dto.AmenityRequestDTO;
import com.niwasa.propertylisting.dto.AmenityResponseDTO;
import com.niwasa.propertylisting.entity.Amenity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AmenityMapper {
    AmenityResponseDTO toDTO(Amenity amenity);
    List<AmenityResponseDTO> toDTOList(List<Amenity> amenities);

    Amenity toEntity(AmenityRequestDTO dto);
    List<Amenity> toEntityList(List<AmenityRequestDTO> dtoList);
}
