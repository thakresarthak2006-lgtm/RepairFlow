
package com.repairflow.repairflow.controller;

import com.repairflow.repairflow.dto.*;
import com.repairflow.repairflow.service.WorkerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    // Worker registration
    @PostMapping("/register")
    public ResponseEntity<String> registerWorker(
            @Valid @RequestBody WorkerRegisterRequest request) {

        String response = workerService.registerWorker(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // View any worker's public profile
    @GetMapping("/{workerCode}")
    public ResponseEntity<WorkerProfileResponse> getWorkerProfile(
            @PathVariable String workerCode) {

        WorkerProfileResponse response =
                workerService.getWorkerProfile(workerCode);

        return ResponseEntity.ok(response);
    }

    // Add offering
    @PreAuthorize("hasRole('WORKER')")
    @PostMapping("/{workerCode}/offerings")
    public ResponseEntity<String> addOffering(
            @PathVariable String workerCode,
            @Valid @RequestBody WorkerOfferingRequest request) {

        String response = workerService.addOffering(workerCode, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // View worker offerings
    @GetMapping("/{workerCode}/offerings")
    public ResponseEntity<List<WorkerOfferingResponse>> getWorkerOfferings(
            @PathVariable String workerCode) {

        List<WorkerOfferingResponse> response =
                workerService.getWorkerOfferings(workerCode);

        return ResponseEntity.ok(response);
    }

    // Update offering price
    @PreAuthorize("hasRole('WORKER')")
    @PutMapping("/{workerCode}/offerings/{offeringId}")
    public ResponseEntity<String> updateOfferingPrice(
            @PathVariable String workerCode,
            @PathVariable Long offeringId,
            @Valid @RequestBody UpdateWorkerOfferingRequest request) {

        String response = workerService.updateOfferingPrice(
                workerCode, offeringId, request);

        return ResponseEntity.ok(response);
    }

    // Update offering status
    @PreAuthorize("hasRole('WORKER')")
    @PatchMapping("/{workerCode}/offerings/{offeringId}/status")
    public ResponseEntity<String> updateOfferingStatus(
            @PathVariable String workerCode,
            @PathVariable Long offeringId,
            @Valid @RequestBody UpdateOfferingStatusRequest request) {

        String response = workerService.updateOfferingStatus(
                workerCode, offeringId, request);

        return ResponseEntity.ok(response);
    }

    // Search workers by category
    @GetMapping("/search")
    public ResponseEntity<List<WorkerSearchResponse>> searchWorkersByCategory(
            @RequestParam Long categoryId) {

        List<WorkerSearchResponse> response =
                workerService.searchWorkersByCategory(categoryId);

        return ResponseEntity.ok(response);
    }

    // Search workers by state
    @GetMapping("/search/state")
    public ResponseEntity<List<WorkerSearchResponse>> searchWorkersByState(
            @RequestParam Long categoryId,
            @RequestParam String state) {

        List<WorkerSearchResponse> workers =
                workerService.searchWorkersByCategoryAndState(categoryId, state);

        return ResponseEntity.ok(workers);
    }

    // Search workers by district
    @GetMapping("/search/district")
    public ResponseEntity<List<WorkerSearchResponse>> searchWorkersByDistrict(
            @RequestParam Long categoryId,
            @RequestParam String state,
            @RequestParam String district) {

        List<WorkerSearchResponse> workers =
                workerService.searchWorkersByCategoryAndDistrict(
                        categoryId, state, district);

        return ResponseEntity.ok(workers);
    }

    // Update worker availability
    @PreAuthorize("hasRole('WORKER')")
    @PatchMapping("/{workerCode}/availability")
    public ResponseEntity<String> updateWorkerAvailability(
            @PathVariable String workerCode,
            @Valid @RequestBody UpdateWorkerAvailabilityRequest request) {

        return ResponseEntity.ok(
                workerService.updateWorkerAvailability(
                        workerCode,
                        request.getAvailable()
                )
        );
    }

    // Worker dashboard
    @PreAuthorize("hasRole('WORKER')")
    @GetMapping("/{workerCode}/dashboard")
    public ResponseEntity<WorkerDashboardResponse> getWorkerDashboard(
            @PathVariable String workerCode) {

        return ResponseEntity.ok(
                workerService.getWorkerDashboard(workerCode)
        );
    }

    // Logged-in worker's own profile
    @PreAuthorize("hasRole('WORKER')")
    @GetMapping("/me")
    public ResponseEntity<WorkerProfileResponse> getMyWorkerProfile() {

        WorkerProfileResponse response =
                workerService.getMyWorkerProfile();

        return ResponseEntity.ok(response);
    }

    // Get worker's weekly availability
    @PreAuthorize("hasRole('WORKER')")
    @GetMapping("/{workerCode}/availability")
    public ResponseEntity<WorkerAvailabilityRequest> getWorkerAvailability(
            @PathVariable String workerCode) {

        return ResponseEntity.ok(
                workerService.getWorkerAvailability(workerCode)
        );
    }

    // Save or update weekly availability
    @PreAuthorize("hasRole('WORKER')")
    @PutMapping("/{workerCode}/availability")
    public ResponseEntity<String> saveWorkerAvailability(
            @PathVariable String workerCode,
            @Valid @RequestBody WorkerAvailabilityRequest request) {

        return ResponseEntity.ok(
                workerService.saveWorkerAvailability(workerCode, request)
        );
    }
}
