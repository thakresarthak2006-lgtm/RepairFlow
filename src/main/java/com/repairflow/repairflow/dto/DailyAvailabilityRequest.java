
package com.repairflow.repairflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class DailyAvailabilityRequest {

    @NotBlank
    private String day;

    @NotNull
    private Boolean enabled;

    private LocalTime startTime;

    private LocalTime endTime;
}
