
package com.repairflow.repairflow.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WorkerSearchResponse {

    private String workerCode;
    private String fullName;
    private int experienceYears;
//    private String city;
//    private String area;

    private String state;
    private String district;
    private String bio;
    private BigDecimal startingPrice;
}
