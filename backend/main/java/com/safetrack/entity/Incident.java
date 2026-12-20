package com.safetrack.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "incidents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable reference: INC-0001 */
    @Column(name = "reference_id", length = 20, unique = true)
    private String referenceId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "location", nullable = false, length = 200)
    private String location;

    /** When the incident actually occurred (user-specified) */
    @Column(name = "incident_date_time")
    private LocalDateTime incidentDateTime;

    @Column(name = "immediate_action_taken", columnDefinition = "TEXT")
    private String immediateActionTaken;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private SeverityLevel severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private IncidentStatus status = IncidentStatus.NEW;

    /** Auto-set when record is saved */
    @CreationTimestamp
    @Column(name = "reported_date", nullable = false, updatable = false)
    private LocalDateTime reportedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by", nullable = false)
    private User reportedBy;

    // ── Investigation fields ───────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Column(name = "investigation_due_date")
    private LocalDateTime investigationDueDate;

    @Column(name = "root_cause", columnDefinition = "TEXT")
    private String rootCause;

    @Column(name = "investigation_notes", columnDefinition = "TEXT")
    private String investigationNotes;

    /** Stored when manager rejects closure */
    @Column(name = "closure_rejection_reason", columnDefinition = "TEXT")
    private String closureRejectionReason;

    @OneToMany(mappedBy = "incident", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Attachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "incident", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CorrectiveAction> correctiveActions = new ArrayList<>();
}
