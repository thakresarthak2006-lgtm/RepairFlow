
package com.repairflow.repairflow.repository;

import com.repairflow.repairflow.entity.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceCategoryRepository
        extends JpaRepository<ServiceCategory, Long> {

    boolean existsByNameIgnoreCase(String name);
}
