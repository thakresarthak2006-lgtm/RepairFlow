package com.repairflow.repairflow.repository;

import com.repairflow.repairflow.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByBooking_Id(Long bookingId);

    List<Review> findByWorkerProfile_Id(Long workerProfileId);


    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.workerProfile.id = :workerId")
    Double findAverageRatingByWorkerId(@Param("workerId") Long workerId);

    long countByWorkerProfile_Id(Long workerProfileId);
}