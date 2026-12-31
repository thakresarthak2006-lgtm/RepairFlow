
package com.repairflow.repairflow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Table(
        name = "worker_availability",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"worker_id", "day"}
                )
        }
)
@Getter
@Setter
public class WorkerAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private WorkerProfile workerProfile;

    @Column(nullable = false, length = 10)
    private String day;

    @Column(nullable = false)
    private boolean enabled;

    private LocalTime startTime;

    private LocalTime endTime;
}
