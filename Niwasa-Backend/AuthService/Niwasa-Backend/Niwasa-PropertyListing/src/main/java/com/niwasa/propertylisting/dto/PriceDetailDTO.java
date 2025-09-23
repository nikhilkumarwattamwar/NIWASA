package com.niwasa.propertylisting.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceDetailDTO {
    private double basePricePerNight;
    private double discountPercentage;
    private String discountReason;
}
