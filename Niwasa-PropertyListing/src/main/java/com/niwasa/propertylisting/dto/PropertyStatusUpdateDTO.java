package com.niwasa.propertylisting.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyStatusUpdateDTO {

    private Boolean isActive;

    private String inactiveReason;
}
