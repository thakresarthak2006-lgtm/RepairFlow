
package com.repairflow.repairflow.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkerProfileResponse {

    private Long id;
    private String workerCode;
    private String fullName;
    private String mobileNumber;
    private String email;
    private int experienceYears;

    private String state;
    private String district;

    private String bio;
    private boolean verified;
    private boolean available;
}
