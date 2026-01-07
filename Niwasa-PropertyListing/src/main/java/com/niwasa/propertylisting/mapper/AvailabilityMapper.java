package com.niwasa.propertylisting.mapper;



import com.niwasa.propertylisting.dto.AvailabilityRequestDTO;
import com.niwasa.propertylisting.dto.AvailabilityResponseDTO;
import com.niwasa.propertylisting.entity.Availability;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AvailabilityMapper {
    AvailabilityResponseDTO toDTO(Availability availability);
    List<AvailabilityResponseDTO> toDTOList(List<Availability> availabilityList);

    Availability toEntity(AvailabilityRequestDTO dto);
    List<Availability> toEntityList(List<AvailabilityRequestDTO> dtoList);
}
