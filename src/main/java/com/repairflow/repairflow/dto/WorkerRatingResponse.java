package com.repairflow.repairflow.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkerRatingResponse {

    private String workerCode;
    private String workerName;
    private double averageRating;
    private long totalReviews;
}