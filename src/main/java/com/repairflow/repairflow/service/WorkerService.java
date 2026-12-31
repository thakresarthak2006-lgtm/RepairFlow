
package com.repairflow.repairflow.service;

import com.repairflow.repairflow.dto.*;
import com.repairflow.repairflow.entity.*;
import com.repairflow.repairflow.exception.DuplicateResourceException;
import com.repairflow.repairflow.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkerService {

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final WorkerOfferingRepository workerOfferingRepository;
    private final PasswordEncoder passwordEncoder;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final WorkerAvailabilityRepository workerAvailabilityRepository;

    // Verify that the requested worker profile belongs to logged-in user
    private void verifyWorkerOwnership(WorkerProfile worker) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("You must be logged in!");
        }

        String email = authentication.getName();

        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AccessDeniedException("Logged-in user not found!"));

        if (loggedInUser.getRole() != Role.WORKER) {
            throw new AccessDeniedException("Only workers can perform this action!");
        }

        if (!loggedInUser.getId().equals(worker.getUser().getId())) {
            throw new AccessDeniedException(
                    "You cannot modify another worker's profile or offerings!");
        }
    }

    @Transactional
    public String registerWorker(WorkerRegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered!");
        }

        if (userRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new DuplicateResourceException("Mobile number already registered!");
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setMobileNumber(request.getMobileNumber());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.WORKER);
        user.setUserCode("W" + System.currentTimeMillis());

        User savedUser = userRepository.save(user);

        WorkerProfile profile = new WorkerProfile();

        profile.setUser(savedUser);
        profile.setExperienceYears(request.getExperienceYears());
        profile.setState(request.getState());
        profile.setDistrict(request.getDistrict());
        profile.setBio(request.getBio());
        profile.setWorkerCode("W" + System.currentTimeMillis());

        workerProfileRepository.save(profile);

        return "Worker registered successfully!";
    }

    public WorkerProfileResponse getWorkerProfile(String workerCode) {

        WorkerProfile profile = workerProfileRepository
                .findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        WorkerProfileResponse response = new WorkerProfileResponse();

        response.setId(profile.getId());
        response.setWorkerCode(profile.getWorkerCode());
        response.setFullName(profile.getUser().getFullName());
        response.setMobileNumber(profile.getUser().getMobileNumber());
        response.setEmail(profile.getUser().getEmail());
        response.setExperienceYears(profile.getExperienceYears());
        response.setState(profile.getState());
        response.setDistrict(profile.getDistrict());
        response.setBio(profile.getBio());
        response.setVerified(profile.isVerified());
        response.setAvailable(profile.isAvailable());

        return response;
    }

    @Transactional
    public String addOffering(String workerCode, WorkerOfferingRequest request) {

        WorkerProfile worker = workerProfileRepository
                .findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        verifyWorkerOwnership(worker);

        ServiceCategory category = serviceCategoryRepository
                .findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found!"));

        if (workerOfferingRepository
                .existsByWorkerProfile_WorkerCodeAndCategory_Id(
                        workerCode, request.getCategoryId())) {

            throw new DuplicateResourceException(
                    "This worker already provides this service!");
        }

        WorkerOffering offering = new WorkerOffering();

        offering.setWorkerProfile(worker);
        offering.setCategory(category);
        offering.setStartingPrice(request.getStartingPrice());

        workerOfferingRepository.save(offering);

        return "Worker offering added successfully!";
    }

    public List<WorkerOfferingResponse> getWorkerOfferings(String workerCode) {

        workerProfileRepository.findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        List<WorkerOffering> offerings =
                workerOfferingRepository.findByWorkerProfile_WorkerCode(workerCode);

        return offerings.stream().map(offering -> {

            WorkerOfferingResponse response = new WorkerOfferingResponse();

            response.setId(offering.getId());
            response.setCategoryId(offering.getCategory().getId());
            response.setCategoryName(offering.getCategory().getName());
            response.setStartingPrice(offering.getStartingPrice());
            response.setActive(offering.isActive());

            return response;

        }).toList();
    }

    @Transactional
    public String updateOfferingPrice(
            String workerCode,
            Long offeringId,
            UpdateWorkerOfferingRequest request) {

        WorkerProfile worker = workerProfileRepository.findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        verifyWorkerOwnership(worker);

        WorkerOffering offering = workerOfferingRepository.findById(offeringId)
                .orElseThrow(() -> new RuntimeException("Offering not found!"));

        if (!offering.getWorkerProfile().getId().equals(worker.getId())) {
            throw new AccessDeniedException(
                    "This offering does not belong to this worker!");
        }

        offering.setStartingPrice(request.getStartingPrice());

        workerOfferingRepository.save(offering);

        return "Worker offering price updated successfully!";
    }

    @Transactional
    public String updateOfferingStatus(
            String workerCode,
            Long offeringId,
            UpdateOfferingStatusRequest request) {

        WorkerProfile worker = workerProfileRepository.findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        verifyWorkerOwnership(worker);

        WorkerOffering offering = workerOfferingRepository.findById(offeringId)
                .orElseThrow(() -> new RuntimeException("Offering not found!"));

        if (!offering.getWorkerProfile().getId().equals(worker.getId())) {
            throw new AccessDeniedException(
                    "This offering does not belong to this worker!");
        }

        offering.setActive(request.getActive());

        workerOfferingRepository.save(offering);

        return "Worker offering status updated successfully!";
    }

    // Search by category - only active and available workers
    public List<WorkerSearchResponse> searchWorkersByCategory(Long categoryId) {

        List<WorkerOffering> offerings =
                workerOfferingRepository
                        .findByCategory_IdAndActiveTrueAndWorkerProfile_AvailableTrue(categoryId);

        return offerings.stream().map(offering -> {

            WorkerProfile worker = offering.getWorkerProfile();

            WorkerSearchResponse response = new WorkerSearchResponse();

            response.setWorkerCode(worker.getWorkerCode());
            response.setFullName(worker.getUser().getFullName());
            response.setExperienceYears(worker.getExperienceYears());
            response.setState(worker.getState());
            response.setDistrict(worker.getDistrict());
            response.setBio(worker.getBio());
            response.setStartingPrice(offering.getStartingPrice());

            return response;

        }).toList();
    }

    // Search by category and state - only active and available workers
    public List<WorkerSearchResponse> searchWorkersByCategoryAndState(
            Long categoryId, String state) {

        List<WorkerOffering> offerings =
                workerOfferingRepository
                        .findByCategory_IdAndActiveTrueAndWorkerProfile_AvailableTrueAndWorkerProfile_StateIgnoreCase(
                                categoryId, state);

        return offerings.stream().map(offering -> {

            WorkerProfile worker = offering.getWorkerProfile();

            WorkerSearchResponse response = new WorkerSearchResponse();

            response.setWorkerCode(worker.getWorkerCode());
            response.setFullName(worker.getUser().getFullName());
            response.setExperienceYears(worker.getExperienceYears());
            response.setState(worker.getState());
            response.setDistrict(worker.getDistrict());
            response.setBio(worker.getBio());
            response.setStartingPrice(offering.getStartingPrice());

            return response;

        }).toList();
    }

    // Search by category, state and district - only active and available workers
    public List<WorkerSearchResponse> searchWorkersByCategoryAndDistrict(
            Long categoryId, String state, String district) {

        List<WorkerOffering> offerings =
                workerOfferingRepository
                        .findByCategory_IdAndActiveTrueAndWorkerProfile_AvailableTrueAndWorkerProfile_StateIgnoreCaseAndWorkerProfile_DistrictIgnoreCase(
                                categoryId, state, district);

        return offerings.stream().map(offering -> {

            WorkerProfile worker = offering.getWorkerProfile();

            WorkerSearchResponse response = new WorkerSearchResponse();

            response.setWorkerCode(worker.getWorkerCode());
            response.setFullName(worker.getUser().getFullName());
            response.setExperienceYears(worker.getExperienceYears());
            response.setState(worker.getState());
            response.setDistrict(worker.getDistrict());
            response.setBio(worker.getBio());
            response.setStartingPrice(offering.getStartingPrice());

            return response;

        }).toList();
    }

    @Transactional
    public String updateWorkerAvailability(
            String workerCode,
            Boolean available) {

        WorkerProfile worker = workerProfileRepository
                .findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        verifyWorkerOwnership(worker);

        worker.setAvailable(available);

        workerProfileRepository.save(worker);

        return available
                ? "Worker is now available!"
                : "Worker is now unavailable!";
    }
    public WorkerProfileResponse getMyWorkerProfile() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Logged-in user not found!"));

        if (loggedInUser.getRole() != Role.WORKER) {
            throw new AccessDeniedException(
                    "Only workers can access this profile!");
        }

        WorkerProfile profile = workerProfileRepository
                .findByUser_Id(loggedInUser.getId())
                .orElseThrow(() ->
                        new RuntimeException("Worker profile not found!"));

        WorkerProfileResponse response = new WorkerProfileResponse();

        response.setId(profile.getId());
        response.setWorkerCode(profile.getWorkerCode());
        response.setFullName(profile.getUser().getFullName());
        response.setExperienceYears(profile.getExperienceYears());
        response.setState(profile.getState());
        response.setDistrict(profile.getDistrict());
        response.setBio(profile.getBio());
        response.setVerified(profile.isVerified());
        response.setAvailable(profile.isAvailable());

        return response;
    }


    public WorkerDashboardResponse getWorkerDashboard(String workerCode) {

        WorkerProfile worker = workerProfileRepository
                .findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        verifyWorkerOwnership(worker);

        Long workerId = worker.getId();

        WorkerDashboardResponse response = new WorkerDashboardResponse();

        response.setWorkerCode(worker.getWorkerCode());
        response.setWorkerName(worker.getUser().getFullName());

        response.setTotalBookings(
                bookingRepository.countByWorkerProfile_Id(workerId)
        );

        response.setPendingBookings(
                bookingRepository.countByWorkerProfile_IdAndStatus(
                        workerId, BookingStatus.PENDING)
        );

        response.setAcceptedBookings(
                bookingRepository.countByWorkerProfile_IdAndStatus(
                        workerId, BookingStatus.ACCEPTED)
        );

        response.setCompletedBookings(
                bookingRepository.countByWorkerProfile_IdAndStatus(
                        workerId, BookingStatus.COMPLETED)
        );

        Double averageRating =
                reviewRepository.findAverageRatingByWorkerId(workerId);

        response.setAverageRating(
                averageRating == null
                        ? 0.0
                        : Math.round(averageRating * 10.0) / 10.0
        );

        response.setTotalReviews(
                reviewRepository.countByWorkerProfile_Id(workerId)
        );

        response.setRejectedBookings(
                bookingRepository.countByWorkerProfile_IdAndStatus(
                        workerId, BookingStatus.REJECTED)
        );

        response.setInProgressBookings(
                bookingRepository.countByWorkerProfile_IdAndStatus(
                        workerId, BookingStatus.IN_PROGRESS)
        );

        return response;
    }




    @Transactional(readOnly = true)
    public WorkerAvailabilityRequest getWorkerAvailability(String workerCode) {

        WorkerProfile worker = workerProfileRepository
                .findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        verifyWorkerOwnership(worker);

        WorkerAvailabilityRequest response = new WorkerAvailabilityRequest();
        response.setAvailable(worker.isAvailable());

        List<DailyAvailabilityRequest> schedule =
                workerAvailabilityRepository
                        .findByWorkerProfile_WorkerCodeOrderByIdAsc(workerCode)
                        .stream()
                        .map(saved -> {
                            DailyAvailabilityRequest day =
                                    new DailyAvailabilityRequest();

                            day.setDay(saved.getDay());
                            day.setEnabled(saved.isEnabled());
                            day.setStartTime(saved.getStartTime());
                            day.setEndTime(saved.getEndTime());

                            return day;
                        })
                        .toList();

        response.setSchedule(schedule);

        return response;
    }


    @Transactional
    public String saveWorkerAvailability(
            String workerCode,
            WorkerAvailabilityRequest request) {

        WorkerProfile worker = workerProfileRepository
                .findByWorkerCode(workerCode)
                .orElseThrow(() -> new RuntimeException("Worker not found!"));

        verifyWorkerOwnership(worker);

        if (request.getAvailable() == null) {
            throw new IllegalArgumentException(
                    "Booking availability is required!");
        }

        java.util.Set<String> validDays = java.util.Set.of(
                "MONDAY", "TUESDAY", "WEDNESDAY",
                "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"
        );

        java.util.Set<String> submittedDays = new java.util.HashSet<>();

        for (DailyAvailabilityRequest day : request.getSchedule()) {

            String dayName = day.getDay().toUpperCase();

            if (!validDays.contains(dayName)) {
                throw new IllegalArgumentException(
                        "Invalid day: " + dayName);
            }

            if (!submittedDays.add(dayName)) {
                throw new IllegalArgumentException(
                        "Duplicate schedule for " + dayName);
            }

            if (Boolean.TRUE.equals(day.getEnabled())) {

                if (day.getStartTime() == null ||
                        day.getEndTime() == null) {
                    throw new IllegalArgumentException(
                            "Both times are required for " + dayName);
                }

                if (!day.getStartTime().isBefore(day.getEndTime())) {
                    throw new IllegalArgumentException(
                            "End time must be later than start time for "
                                    + dayName);
                }
            }

            WorkerAvailability saved = workerAvailabilityRepository
                    .findByWorkerProfile_IdAndDay(worker.getId(), dayName)
                    .orElseGet(WorkerAvailability::new);

            saved.setWorkerProfile(worker);
            saved.setDay(dayName);
            saved.setEnabled(day.getEnabled());

            saved.setStartTime(
                    Boolean.TRUE.equals(day.getEnabled())
                            ? day.getStartTime()
                            : null
            );

            saved.setEndTime(
                    Boolean.TRUE.equals(day.getEnabled())
                            ? day.getEndTime()
                            : null
            );

            workerAvailabilityRepository.save(saved);
        }

        worker.setAvailable(request.getAvailable());
        workerProfileRepository.save(worker);

        return "Worker availability and weekly schedule saved successfully!";
    }

}
