
package com.repairflow.repairflow.repository;

import com.repairflow.repairflow.entity.WorkerOffering;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkerOfferingRepository
        extends JpaRepository<WorkerOffering, Long> {

    List<WorkerOffering> findByWorkerProfile_WorkerCode(String workerCode);

    boolean existsByWorkerProfile_WorkerCodeAndCategory_Id(
            String workerCode, Long categoryId);

    List<WorkerOffering> findByCategory_IdAndActiveTrueAndWorkerProfile_AvailableTrue(
            Long categoryId);

    List<WorkerOffering> findByCategory_IdAndActiveTrueAndWorkerProfile_AvailableTrueAndWorkerProfile_StateIgnoreCase(
            Long categoryId, String state);

    List<WorkerOffering> findByCategory_IdAndActiveTrueAndWorkerProfile_AvailableTrueAndWorkerProfile_StateIgnoreCaseAndWorkerProfile_DistrictIgnoreCase(
            Long categoryId, String state, String district);
}
