package com.niwasa.propertylisting.utility;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niwasa.propertylisting.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PropertyFormRequestParser {

    private final ObjectMapper objectMapper;

    public PropertyRequestDTO parseFormData(
            Long hostId,
            String title,
            String description,
            String fullAddress,
            Double latitude,
            Double longitude,
            String pricingDetailJson,
            String availabilityListJson,
            String amenitiesJson,
            List<MultipartFile> images
    ) throws IOException {

        PricingDetailRequestDTO pricingDetail = null;
        if (StringUtils.hasText(pricingDetailJson)) {
            pricingDetail = objectMapper.readValue(pricingDetailJson, PricingDetailRequestDTO.class);
        }

        List<AvailabilityRequestDTO> availabilityList = new ArrayList<>();
        if (StringUtils.hasText(availabilityListJson)) {
            JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, AvailabilityRequestDTO.class);
            availabilityList = objectMapper.readValue(availabilityListJson, type);
        }

        List<AmenityRequestDTO> amenities = new ArrayList<>();
        if (StringUtils.hasText(amenitiesJson)) {
            JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, AmenityRequestDTO.class);
            amenities = objectMapper.readValue(amenitiesJson, type);
        }


        return PropertyRequestDTO.builder()
                .hostId(hostId)
                .title(title)
                .description(description)
                .fullAddress(fullAddress)
                .latitude(latitude)
                .longitude(longitude)
                .pricingDetail(pricingDetail)
                .availabilityList(availabilityList)
                .amenities(amenities)
                .images(images)
                .build();
    }
}

