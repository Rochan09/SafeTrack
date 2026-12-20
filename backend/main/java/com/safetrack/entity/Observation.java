package com.safetrack.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "observations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable reference: OBS-0001 */
    @Column(name = "reference_id", length = 20, unique = true)
    private String referenceId;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "hazard_category", length = 100)
    private String hazardCategory;

    @Column(name = "suggested_improvement", columnDefinition = "TEXT")
    private String suggestedImprovement;

    @Column(name = "location", nullable = false, length = 200)
    private String location;

    /** When the hazard was observed (user-specified) */
    @Column(name = "observation_date_time")
    private LocalDateTime observationDateTime;

    @Column(name = "status", length = 30)
    @Builder.Default
    private String status = "NEW";

    @CreationTimestamp
    @Column(name = "reported_date", nullable = false, updatable = false)
    private LocalDateTime reportedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by", nullable = false)
    private User reportedBy;
}
