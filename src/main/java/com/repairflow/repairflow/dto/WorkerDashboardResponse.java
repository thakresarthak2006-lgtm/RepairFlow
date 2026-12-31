package com.repairflow.repairflow.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkerDashboardResponse {

    private String workerCode;
    private String workerName;

    private long totalBookings;
    private long pendingBookings;
    private long acceptedBookings;
    private long completedBookings;

    private double averageRating;
    private long totalReviews;

    private long rejectedBookings;
    private long inProgressBookings;
}