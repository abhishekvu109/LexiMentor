package com.abhi.saarthi.wealth.entities;

import com.abhi.saarthi.wealth.constants.Status;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Columns every wealth record shares: surrogate id, public refId/uuid, owner and audit timestamps.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "uuid", nullable = false, updatable = false)
    private String uuid;

    @Column(name = "ref_id", nullable = false, unique = true, updatable = false)
    private long refId;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "status")
    private int status = Status.ApplicationStatus.ACTIVE;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime lastUpdatedAt;

    public boolean isActive() {
        return status == Status.ApplicationStatus.ACTIVE;
    }
}
