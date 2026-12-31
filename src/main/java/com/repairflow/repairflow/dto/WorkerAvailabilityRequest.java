
package com.repairflow.repairflow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class WorkerAvailabilityRequest {

    @NotNull
    private Boolean available;

    @NotEmpty
    @Valid
    private List<DailyAvailabilityRequest> schedule;
}
