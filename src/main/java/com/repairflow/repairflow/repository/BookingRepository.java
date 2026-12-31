
package com.repairflow.repairflow.repository;

import com.repairflow.repairflow.entity.Booking;
import com.repairflow.repairflow.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCode(String bookingCode);

    List<Booking> findByCustomer_Id(Long customerId);

    List<Booking> findByWorkerProfile_Id(Long workerProfileId);

    // Worker dashboard
    long countByWorkerProfile_Id(Long workerProfileId);

    long countByWorkerProfile_IdAndStatus(
            Long workerProfileId,
            BookingStatus status
    );

    // Customer dashboard
    long countByCustomer_Id(Long customerId);

    long countByCustomer_IdAndStatus(
            Long customerId,
            BookingStatus status
    );
}
