package com.niwasa.propertylisting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PricingDetailResponseDTO {
    private Long id;
    private Double basePrice;
    private String currency;
    private Double discount;
    private String occasion;
}

