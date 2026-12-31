package com.repairflow.repairflow.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WorkerOfferingResponse {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private BigDecimal startingPrice;
    private boolean active;
}
