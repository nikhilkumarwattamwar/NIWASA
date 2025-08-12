package com.niwasa.propertylisting.mapper;

import com.niwasa.propertylisting.dto.PropertyFullResponseDTO;
import com.niwasa.propertylisting.dto.PropertyRequestDTO;
import com.niwasa.propertylisting.dto.PropertyResponseDTO;
import com.niwasa.propertylisting.entity.Property;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = {
        AmenityMapper.class,
        PropertyImageMapper.class,
        PricingDetailMapper.class,
        AvailabilityMapper.class
})
public interface PropertyMapper {

    @Mapping(source = "pricingDetail", target = "pricingDetail")
    @Mapping(source = "availabilityList", target = "availability")
    @Mapping(source = "amenities", target = "amenities")
    @Mapping(source = "images", target = "images")
    PropertyFullResponseDTO toFullResponseDTO(Property property);

    Property toEntity(PropertyRequestDTO dto);

    @Mapping(source = "images", target = "images")
    @Mapping(source = "pricingDetail", target = "pricingDetail")
    @Mapping(source = "amenities", target = "amenities")
    @Mapping(source = "availabilityList", target = "availabilityList")
    PropertyResponseDTO toResponseDTO(Property property);

}