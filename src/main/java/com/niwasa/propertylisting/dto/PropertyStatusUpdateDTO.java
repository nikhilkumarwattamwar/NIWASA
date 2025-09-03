package com.niwasa.propertylisting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyStatusUpdateDTO {

    private Boolean isActive;

    private String inactiveReason;
}
