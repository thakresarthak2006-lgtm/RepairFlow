
package com.repairflow.repairflow.service;

import com.repairflow.repairflow.dto.BookingResponse;
import com.repairflow.repairflow.dto.CreateBookingRequest;
import com.repairflow.repairflow.dto.CustomerDashboardResponse;
import com.repairflow.repairflow.entity.Booking;
import com.repairflow.repairflow.entity.BookingStatus;
import com.repairflow.repairflow.entity.Role;
import com.repairflow.repairflow.entity.User;
import com.repairflow.repairflow.entity.WorkerOffering;
import com.repairflow.repairflow.exception.BusinessRuleException;
import com.repairflow.repairflow.exception.ResourceNotFoundException;
import com.repairflow.repairflow.repository.BookingRepository;
import com.repairflow.repairflow.repository.UserRepository;
import com.repairflow.repairflow.repository.WorkerOfferingRepository;
import com.repairflow.repairflow.repository.WorkerProfileRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerOfferingRepository workerOfferingRepository;

    // Get the currently logged-in user from JWT
    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Logged-in user not found!"));
    }

    // Check whether the logged-in customer owns this customer ID
    private User verifyCustomerOwnership(Long customerId) {

        User loggedInUser = getLoggedInUser();

        if (loggedInUser.getRole() != Role.CUSTOMER) {
            throw new AccessDeniedException(
                    "Only customers can perform this operation!");
        }

        if (!loggedInUser.getId().equals(customerId)) {
            throw new AccessDeniedException(
                    "You cannot access another customer's data!");
        }

        return loggedInUser;
    }

    // Check whether the logged-in worker owns this worker profile
    private void verifyWorkerOwnership(
            com.repairflow.repairflow.entity.WorkerProfile worker) {

        User loggedInUser = getLoggedInUser();

        if (loggedInUser.getRole() != Role.WORKER) {
            throw new AccessDeniedException(
                    "Only workers can perform this operation!");
        }

        if (!Objects.equals(
                loggedInUser.getId(),
                worker.getUser().getId())) {

            throw new AccessDeniedException(
                    "You cannot access another worker's data!");
        }
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {

        // 1. Verify logged-in customer
        User customer = verifyCustomerOwnership(request.getCustomerId());

        // 2. Find worker
        var worker = workerProfileRepository.findByWorkerCode(request.getWorkerCode())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Worker not found!"));

        // 3. Find service offering
        WorkerOffering offering = workerOfferingRepository.findById(request.getOfferingId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Service offering not found!"));

        // 4. Verify offering belongs to selected worker
        if (!offering.getWorkerProfile().getId().equals(worker.getId())) {
            throw new BusinessRuleException(
                    "This service does not belong to this worker!");
        }

        // 5. Check whether offering and worker are available
        if (!offering.isActive()) {
            throw new BusinessRuleException(
                    "This service is currently unavailable!");
        }

        if (!worker.isAvailable()) {
            throw new BusinessRuleException(
                    "This worker is currently unavailable!");
        }

        // 6. Create booking
        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setWorkerProfile(worker);
        booking.setWorkerOffering(offering);
        booking.setDescription(request.getDescription());
        booking.setScheduledAt(request.getScheduledAt());
        booking.setFinalPrice(offering.getStartingPrice());
        booking.setStatus(BookingStatus.PENDING);
        booking.setBookingCode("B" + System.currentTimeMillis());

        // 7. Save booking
        Booking savedBooking = bookingRepository.save(booking);

        // 8. Return response
        return mapToResponse(savedBooking);
    }

    // Get bookings belonging to the logged-in worker
    public List<BookingResponse> getWorkerBookings(String workerCode) {

        var worker = workerProfileRepository.findByWorkerCode(workerCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Worker not found!"));

        verifyWorkerOwnership(worker);

        var bookings =
                bookingRepository.findByWorkerProfile_Id(worker.getId());

        List<BookingResponse> responses = new ArrayList<>();

        for (Booking booking : bookings) {
            responses.add(mapToResponse(booking));
        }

        return responses;
    }

    // Update booking status only for the assigned worker
    public BookingResponse updateBookingStatus(
            String workerCode,
            String bookingCode,
            BookingStatus newStatus) {

        // 1. Find worker
        var worker = workerProfileRepository.findByWorkerCode(workerCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Worker not found!"));

        // 2. Verify worker ownership
        verifyWorkerOwnership(worker);

        // 3. Find booking
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found!"));

        // 4. Verify booking belongs to this worker
        if (!booking.getWorkerProfile().getId().equals(worker.getId())) {
            throw new AccessDeniedException(
                    "You cannot update another worker's booking!");
        }

        // 5. Validate status
        if (newStatus != BookingStatus.ACCEPTED
                && newStatus != BookingStatus.REJECTED
                && newStatus != BookingStatus.IN_PROGRESS
                && newStatus != BookingStatus.COMPLETED) {

            throw new BusinessRuleException("Invalid booking status!");
        }

        // 6. Check allowed status transitions
        if (newStatus == BookingStatus.ACCEPTED
                || newStatus == BookingStatus.REJECTED) {

            if (booking.getStatus() != BookingStatus.PENDING) {
                throw new BusinessRuleException(
                        "Only pending bookings can be accepted or rejected!");
            }

        } else if (newStatus == BookingStatus.IN_PROGRESS) {

            if (booking.getStatus() != BookingStatus.ACCEPTED) {
                throw new BusinessRuleException(
                        "Only accepted bookings can start!");
            }

        } else if (newStatus == BookingStatus.COMPLETED) {

            if (booking.getStatus() != BookingStatus.IN_PROGRESS) {
                throw new BusinessRuleException(
                        "Only in-progress bookings can be completed!");
            }
        }

        // 7. Update status
        booking.setStatus(newStatus);

        Booking updatedBooking = bookingRepository.save(booking);

        return mapToResponse(updatedBooking);
    }

    // Get bookings belonging to the logged-in customer
    public List<BookingResponse> getCustomerBookings(Long customerId) {

        User customer = verifyCustomerOwnership(customerId);

        var bookings = bookingRepository.findByCustomer_Id(customer.getId());

        List<BookingResponse> responses = new ArrayList<>();

        for (Booking booking : bookings) {
            responses.add(mapToResponse(booking));
        }

        return responses;
    }

    // Cancel booking only if it belongs to the logged-in customer
    public BookingResponse cancelBooking(
            Long customerId,
            String bookingCode) {

        // 1. Verify customer ownership
        User customer = verifyCustomerOwnership(customerId);

        // 2. Find booking
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found!"));

        // 3. Verify booking belongs to customer
        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new AccessDeniedException(
                    "You cannot cancel another customer's booking!");
        }

        // 4. Check current status
        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.ACCEPTED) {

            throw new BusinessRuleException(
                    "This booking cannot be cancelled!");
        }

        // 5. Update status
        booking.setStatus(BookingStatus.CANCELLED);

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }

    // Get dashboard belonging to the logged-in customer
    public CustomerDashboardResponse getCustomerDashboard(Long customerId) {

        User customer = verifyCustomerOwnership(customerId);

        CustomerDashboardResponse response =
                new CustomerDashboardResponse();

        response.setCustomerId(customer.getId());
        response.setCustomerName(customer.getFullName());

        response.setTotalBookings(
                bookingRepository.countByCustomer_Id(customerId)
        );

        response.setPendingBookings(
                bookingRepository.countByCustomer_IdAndStatus(
                        customerId, BookingStatus.PENDING)
        );

        response.setCompletedBookings(
                bookingRepository.countByCustomer_IdAndStatus(
                        customerId, BookingStatus.COMPLETED)
        );

        response.setAcceptedBookings(
                bookingRepository.countByCustomer_IdAndStatus(
                        customerId, BookingStatus.ACCEPTED)
        );

        response.setInProgressBookings(
                bookingRepository.countByCustomer_IdAndStatus(
                        customerId, BookingStatus.IN_PROGRESS)
        );

        response.setRejectedBookings(
                bookingRepository.countByCustomer_IdAndStatus(
                        customerId, BookingStatus.REJECTED)
        );

        response.setCancelledBookings(
                bookingRepository.countByCustomer_IdAndStatus(
                        customerId, BookingStatus.CANCELLED)
        );

        return response;
    }

    // Get booking details only for its customer or assigned worker
    public BookingResponse getBookingDetails(String bookingCode) {

        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found!"));

        User loggedInUser = getLoggedInUser();

        boolean isCustomer =
                Objects.equals(
                        loggedInUser.getId(),
                        booking.getCustomer().getId()
                );

        boolean isWorker =
                Objects.equals(
                        loggedInUser.getId(),
                        booking.getWorkerProfile().getUser().getId()
                );

        if (!isCustomer && !isWorker) {
            throw new AccessDeniedException(
                    "You are not allowed to view this booking!");
        }

        return mapToResponse(booking);
    }

    // Reusable method to convert Booking entity into BookingResponse
    private BookingResponse mapToResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setBookingCode(booking.getBookingCode());
        response.setCustomerName(
                booking.getCustomer().getFullName()
        );
        response.setWorkerName(
                booking.getWorkerProfile().getUser().getFullName()
        );
        response.setWorkerCode(
                booking.getWorkerProfile().getWorkerCode()
        );
        response.setServiceName(
                booking.getWorkerOffering().getCategory().getName()
        );
        response.setDescription(booking.getDescription());
        response.setScheduledAt(booking.getScheduledAt());
        response.setFinalPrice(booking.getFinalPrice());
        response.setStatus(booking.getStatus());
        response.setCreatedAt(booking.getCreatedAt());

        return response;
    }
}
