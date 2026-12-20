package com.safetrack.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Type of entity changed: INCIDENT, OBSERVATION, CORRECTIVE_ACTION */
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    /** Action: CREATED, UPDATED, STATUS_CHANGED, ASSIGNED, APPROVED, REJECTED */
    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "actor_email", nullable = false, length = 150)
    private String actorEmail;

    @Column(name = "actor_name", nullable = false, length = 100)
    private String actorName;

    /** Human-readable summary e.g. "Status changed from NEW to TRIAGED" */
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
