package com.repairflow.repairflow.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerDashboardResponse {

    private Long customerId;
    private String customerName;

    private long totalBookings;
    private long pendingBookings;
    private long completedBookings;
    private long cancelledBookings;

    private long acceptedBookings;
    private long inProgressBookings;
    private long rejectedBookings;
}