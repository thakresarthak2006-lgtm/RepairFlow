
package com.repairflow.repairflow.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBookingRequest {

    @NotBlank
    private String workerCode;

    @NotNull
    @Positive
    private Long customerId;

    @NotNull
    @Positive
    private Long offeringId;

    @NotBlank
    private String description;

    @NotNull
    @Future
    private LocalDateTime scheduledAt;
}
