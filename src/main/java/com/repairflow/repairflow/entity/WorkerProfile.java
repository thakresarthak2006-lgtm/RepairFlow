package com.repairflow.repairflow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "worker_profiles")
@Getter
@Setter
public class WorkerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private int experienceYears;

    @Column(length = 1000)
    private String bio;

    @Column(unique = true, nullable = false)
    private String workerCode;

    @Column
    private String state;

    @Column
    private String district;

    private boolean verified = false;

    private boolean available = true;

}
