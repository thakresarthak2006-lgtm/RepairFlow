
package com.repairflow.repairflow.controller;

import com.repairflow.repairflow.dto.CreateReviewRequest;
import com.repairflow.repairflow.dto.ReviewResponse;
import com.repairflow.repairflow.dto.WorkerRatingResponse;
import com.repairflow.repairflow.service.ReviewService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // Only customers can create reviews
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/{bookingCode}/customer/{customerId}")
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable String bookingCode,
            @PathVariable Long customerId,
            @Valid @RequestBody CreateReviewRequest request) {

        ReviewResponse response = reviewService.createReview(
                customerId, bookingCode, request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // View all reviews for a worker
    @GetMapping("/worker/{workerCode}")
    public ResponseEntity<List<ReviewResponse>> getWorkerReviews(
            @PathVariable String workerCode) {

        return ResponseEntity.ok(
                reviewService.getWorkerReviews(workerCode)
        );
    }

    // View worker rating
    @GetMapping("/worker/{workerCode}/rating")
    public ResponseEntity<WorkerRatingResponse> getWorkerRating(
            @PathVariable String workerCode) {

        return ResponseEntity.ok(
                reviewService.getWorkerRating(workerCode)
        );
    }
}
