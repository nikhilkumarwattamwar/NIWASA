package com.niwasa.propertylisting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;




@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityRequestDTO {

    @NotNull(message = "Available date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // required for form data
    @JsonFormat(pattern = "yyyy-MM-dd")             // useful for JSON as well
    
    private LocalDate availableDate;
    
    @NotNull(message = "Availability status is required")
    private Boolean isAvailable;
}

