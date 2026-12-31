
package com.repairflow.repairflow.controller;

import com.repairflow.repairflow.dto.BookingResponse;
import com.repairflow.repairflow.dto.CreateBookingRequest;
import com.repairflow.repairflow.dto.CustomerDashboardResponse;
import com.repairflow.repairflow.dto.UpdateBookingStatusRequest;
import com.repairflow.repairflow.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // Only customers can create bookings
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request) {

        BookingResponse response = bookingService.createBooking(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Only workers can view worker bookings
    @PreAuthorize("hasRole('WORKER')")
    @GetMapping("/worker/{workerCode}")
    public ResponseEntity<List<BookingResponse>> getWorkerBookings(
            @PathVariable String workerCode) {

        return ResponseEntity.ok(
                bookingService.getWorkerBookings(workerCode)
        );
    }

    // Only workers can update booking status
    @PreAuthorize("hasRole('WORKER')")
    @PatchMapping("/{bookingCode}/worker/{workerCode}/status")
    public ResponseEntity<BookingResponse> updateBookingStatus(
            @PathVariable String bookingCode,
            @PathVariable String workerCode,
            @Valid @RequestBody UpdateBookingStatusRequest request) {

        BookingResponse response = bookingService.updateBookingStatus(
                workerCode,
                bookingCode,
                request.getStatus()
        );

        return ResponseEntity.ok(response);
    }

    // Only customers can view customer bookings
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<BookingResponse>> getCustomerBookings(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                bookingService.getCustomerBookings(customerId)
        );
    }

    // Only customers can cancel bookings
    @PreAuthorize("hasRole('CUSTOMER')")
    @PatchMapping("/{bookingCode}/customer/{customerId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable String bookingCode,
            @PathVariable Long customerId) {

        BookingResponse response = bookingService.cancelBooking(
                customerId,
                bookingCode
        );

        return ResponseEntity.ok(response);
    }

    // Only customers can view their dashboard
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/{customerId}/dashboard")
    public ResponseEntity<CustomerDashboardResponse> getCustomerDashboard(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                bookingService.getCustomerDashboard(customerId)
        );
    }

    // Both customers and workers can request booking details.
    // Ownership will be checked in the service layer.
    @PreAuthorize("hasAnyRole('CUSTOMER', 'WORKER')")
    @GetMapping("/{bookingCode}")
    public ResponseEntity<BookingResponse> getBookingDetails(
            @PathVariable String bookingCode) {

        return ResponseEntity.ok(
                bookingService.getBookingDetails(bookingCode)
        );
    }
}
