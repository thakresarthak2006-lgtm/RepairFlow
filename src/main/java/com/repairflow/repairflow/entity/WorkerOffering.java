package com.repairflow.repairflow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(
        name = "worker_offerings",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"worker_profile_id", "category_id"}
                )
        }
)
@Getter
@Setter
public class WorkerOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "worker_profile_id", nullable = false)
    private WorkerProfile workerProfile;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategory category;




    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal startingPrice;

    private boolean active = true;
}
