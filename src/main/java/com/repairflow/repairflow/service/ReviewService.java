
package com.repairflow.repairflow.service;

import com.repairflow.repairflow.dto.CreateReviewRequest;
import com.repairflow.repairflow.dto.ReviewResponse;
import com.repairflow.repairflow.dto.WorkerRatingResponse;
import com.repairflow.repairflow.entity.Booking;
import com.repairflow.repairflow.entity.BookingStatus;
import com.repairflow.repairflow.entity.Review;
import com.repairflow.repairflow.entity.Role;
import com.repairflow.repairflow.entity.User;
import com.repairflow.repairflow.exception.DuplicateResourceException;
import com.repairflow.repairflow.repository.BookingRepository;
import com.repairflow.repairflow.repository.ReviewRepository;
import com.repairflow.repairflow.repository.UserRepository;
import com.repairflow.repairflow.repository.WorkerProfileRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;

    @Transactional
    public ReviewResponse createReview(
            Long customerId,
            String bookingCode,
            CreateReviewRequest request) {

        // 1. Get the currently logged-in user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Logged-in user not found!"));

        // 2. Verify customer role
        if (loggedInUser.getRole() != Role.CUSTOMER) {
            throw new AccessDeniedException(
                    "Only customers can submit reviews!");
        }

        // 3. Verify the URL customerId belongs to logged-in user
        if (!loggedInUser.getId().equals(customerId)) {
            throw new AccessDeniedException(
                    "You cannot submit reviews using another customer's ID!");
        }

        // 4. Find booking
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found!"));

        // 5. Verify booking ownership
        if (!booking.getCustomer().getId().equals(loggedInUser.getId())) {
            throw new AccessDeniedException(
                    "You cannot review another customer's booking!");
        }

        // 6. Only completed bookings can be reviewed
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new RuntimeException(
                    "Only completed bookings can be reviewed!");
        }

        // 7. Prevent duplicate reviews
        if (reviewRepository.existsByBooking_Id(booking.getId())) {
            throw new DuplicateResourceException(
                    "This booking has already been reviewed!");
        }

        // 8. Create review
        Review review = new Review();
        review.setBooking(booking);
        review.setCustomer(loggedInUser);
        review.setWorkerProfile(booking.getWorkerProfile());
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        // 9. Save review
        Review savedReview = reviewRepository.save(review);

        // 10. Prepare response
        ReviewResponse response = new ReviewResponse();

        response.setBookingCode(booking.getBookingCode());
        response.setCustomerName(loggedInUser.getFullName());
        response.setWorkerName(
                booking.getWorkerProfile().getUser().getFullName()
        );
        response.setRating(savedReview.getRating());
        response.setComment(savedReview.getComment());
        response.setCreatedAt(savedReview.getCreatedAt());

        return response;
    }

    public List<ReviewResponse> getWorkerReviews(String workerCode) {

        var worker = workerProfileRepository.findByWorkerCode(workerCode)
                .orElseThrow(() ->
                        new RuntimeException("Worker not found!"));

        return reviewRepository.findByWorkerProfile_Id(worker.getId())
                .stream()
                .map(review -> {

                    ReviewResponse response = new ReviewResponse();

                    response.setBookingCode(
                            review.getBooking().getBookingCode()
                    );
                    response.setCustomerName(
                            review.getCustomer().getFullName()
                    );
                    response.setWorkerName(
                            worker.getUser().getFullName()
                    );
                    response.setRating(review.getRating());
                    response.setComment(review.getComment());
                    response.setCreatedAt(review.getCreatedAt());

                    return response;
                })
                .toList();
    }

    public WorkerRatingResponse getWorkerRating(String workerCode) {

        var worker = workerProfileRepository.findByWorkerCode(workerCode)
                .orElseThrow(() ->
                        new RuntimeException("Worker not found!"));

        Double averageRating =
                reviewRepository.findAverageRatingByWorkerId(worker.getId());

        long totalReviews =
                reviewRepository.findByWorkerProfile_Id(worker.getId()).size();

        WorkerRatingResponse response = new WorkerRatingResponse();

        response.setWorkerCode(worker.getWorkerCode());
        response.setWorkerName(worker.getUser().getFullName());

        response.setAverageRating(
                averageRating == null
                        ? 0.0
                        : Math.round(averageRating * 10.0) / 10.0
        );

        response.setTotalReviews(totalReviews);

        return response;
    }
}
