package com.repairflow.repairflow.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WorkerOfferingRequest {

    @NotNull
    private Long categoryId;

    @NotNull
    @DecimalMin("1.00")
    private BigDecimal startingPrice;
}