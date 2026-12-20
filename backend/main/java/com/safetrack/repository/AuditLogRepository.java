package com.safetrack.repository;

import com.safetrack.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    /**
     * Find all audit logs for a specific entity (e.g., incident ID 5)
     */
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    /**
     * Find all audit logs of a specific type (e.g., all INCIDENT logs)
     */
    List<AuditLog> findByEntityType(String entityType);
    
    /**
     * Find all actions performed by a specific user
     */
    List<AuditLog> findByActorEmail(String actorEmail);

    /**
     * Find audit logs for an entity type within a date range (inclusive start, exclusive end)
     */
    List<AuditLog> findByEntityTypeAndCreatedAtBetween(String entityType, LocalDateTime from, LocalDateTime to);

    /**
     * Find audit logs for an entity id and type within a date range
     */
    List<AuditLog> findByEntityTypeAndEntityIdAndCreatedAtBetween(String entityType, Long entityId, LocalDateTime from, LocalDateTime to);
}
