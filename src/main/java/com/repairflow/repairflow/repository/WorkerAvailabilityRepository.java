
package com.repairflow.repairflow.repository;

import com.repairflow.repairflow.entity.WorkerAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkerAvailabilityRepository
        extends JpaRepository<WorkerAvailability, Long> {

    List<WorkerAvailability>
    findByWorkerProfile_WorkerCodeOrderByIdAsc(String workerCode);

    Optional<WorkerAvailability>
    findByWorkerProfile_IdAndDay(Long workerId, String day);
}
