package com.niwasa.propertylisting.mapper;

import com.niwasa.propertylisting.dto.PricingDetailRequestDTO;
import com.niwasa.propertylisting.dto.PricingDetailResponseDTO;
import com.niwasa.propertylisting.entity.PricingDetail;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface PricingDetailMapper {
    PricingDetailResponseDTO toDTO(PricingDetail pricingDetail);
    PricingDetail toEntity(PricingDetailRequestDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(PricingDetailRequestDTO dto, @MappingTarget PricingDetail pricingDetail);
}
