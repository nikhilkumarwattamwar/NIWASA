package com.niwasa.propertylisting.utility;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niwasa.propertylisting.dto.AvailabilityRequestDTO;
import com.niwasa.propertylisting.dto.PricingDetailRequestDTO;
import com.niwasa.propertylisting.dto.PropertyRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
            String amenityIdsJson,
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

        Set<Long> amenityIds = new HashSet<>();
        if (StringUtils.hasText(amenityIdsJson)) {
            try {
                JavaType type = objectMapper.getTypeFactory()
                        .constructCollectionType(Set.class, Long.class);
                amenityIds = objectMapper.readValue(amenityIdsJson, type);
            } catch (Exception e) {
                throw new IOException("Failed to parse amenity IDs JSON: " + amenityIdsJson, e);
            }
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
                .amenityIDs(amenityIds)
                .images(images)
                .build();
    }
}

