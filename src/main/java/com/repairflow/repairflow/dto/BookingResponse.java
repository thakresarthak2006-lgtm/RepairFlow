
package com.repairflow.repairflow.dto;

import com.repairflow.repairflow.entity.BookingStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class BookingResponse {

    private String bookingCode;

    private String customerName;

    private String workerName;

    private String workerCode;

    private String serviceName;

    private String description;

    private LocalDateTime scheduledAt;

    private BigDecimal finalPrice;

    private BookingStatus status;

    private LocalDateTime createdAt;
}
