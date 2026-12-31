
package com.repairflow.repairflow.repository;

import com.repairflow.repairflow.entity.WorkerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkerProfileRepository
        extends JpaRepository<WorkerProfile, Long> {

    Optional<WorkerProfile> findByWorkerCode(String workerCode);

    Optional<WorkerProfile> findByUser_Id(Long userId);
}
