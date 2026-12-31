package com.repairflow.repairflow.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReviewResponse {

    private String bookingCode;
    private String customerName;
    private String workerName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}