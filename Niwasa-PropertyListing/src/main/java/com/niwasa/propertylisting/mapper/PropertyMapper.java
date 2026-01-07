package com.niwasa.propertylisting.mapper;

import com.niwasa.propertylisting.dto.*;
import com.niwasa.propertylisting.entity.Amenity;
import com.niwasa.propertylisting.entity.Property;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;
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
    @Mapping(source = "amenities", target = "amenities", qualifiedByName = "amenitiesToPropertyAmenityDTOs")
    @Mapping(source = "images", target = "images")
    PropertyFullResponseDTO toFullResponseDTO(Property property);

    Property toEntity(PropertyRequestDTO dto);

    @Mapping(source = "images", target = "images")
    @Mapping(source = "pricingDetail", target = "pricingDetail")
    @Mapping(source = "amenities", target = "amenities", qualifiedByName = "amenitiesToPropertyAmenityDTOs")
    @Mapping(source = "availabilityList", target = "availabilityList")
    PropertyResponseDTO toResponseDTO(Property property);

    @Named("amenitiesToPropertyAmenityDTOs")
    default List<PropertyAmenityDTO> amenitiesToPropertyAmenityDTOs(Set<Amenity> amenities) {
        if (amenities == null) {
            return null;
        }
        return amenities.stream()
                .map(amenity -> PropertyAmenityDTO.builder()
                        .id(amenity.getId())
                        .name(amenity.getName())
                        .icon(amenity.getIcon())
                        // Temporarily commented out until database is updated
                        // .iconContentType(amenity.getIconContentType())
                        // .iconFileName(amenity.getIconFileName())
                        .build())
                .collect(Collectors.toList());
    }
}