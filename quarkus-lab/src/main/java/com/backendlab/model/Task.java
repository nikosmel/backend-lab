package com.backendlab.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "task")
public class Task extends PanacheEntity {

    // PanacheEntity provides the 'id' field (Long) and all static query methods

    @Column(nullable = false)
    public String title;

    @Column(length = 1000)
    public String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public TaskStatus status;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;
}
