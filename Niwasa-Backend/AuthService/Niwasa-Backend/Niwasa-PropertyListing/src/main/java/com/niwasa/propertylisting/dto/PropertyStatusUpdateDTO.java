package com.niwasa.propertylisting.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyStatusUpdateDTO {
    @NotBlank(message = "Status must be either 'Yes' or 'No'")
    private String status; // Accepts "Yes" or "No"

    private String statusMessage; // Optional explanation when inactive
}

