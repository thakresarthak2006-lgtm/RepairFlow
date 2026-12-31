package com.repairflow.repairflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkerRegisterRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    @Size(min = 10, max = 15)
    private String mobileNumber;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8)
    private String password;

    @Min(0)
    private int experienceYears;

//    @NotBlank
//    private String city;
//
//    @NotBlank
//    private String area;

    @NotBlank
    private String state;

    @NotBlank
    private String district;

    private String bio;


}
