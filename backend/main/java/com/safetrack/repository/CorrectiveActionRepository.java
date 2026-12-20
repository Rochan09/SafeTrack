package com.safetrack.repository;

import com.safetrack.entity.CorrectiveAction;
import com.safetrack.entity.CorrectiveActionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CorrectiveActionRepository extends JpaRepository<CorrectiveAction, Long> {
    
    /**
     * Find all corrective actions for a specific incident
     */
    List<CorrectiveAction> findByIncidentId(Long incidentId);
    
    /**
     * Find corrective actions by status (e.g., OPEN, IN_PROGRESS)
     */
    List<CorrectiveAction> findByStatus(CorrectiveActionStatus status);
    
    /**
     * Find all actions assigned to a specific user
     */
    List<CorrectiveAction> findByAssignedUserId(Long userId);
    
    /**
     * Count open actions for an incident
     */
    long countByIncidentIdAndStatus(Long incidentId, CorrectiveActionStatus status);
    
    /**
     * Count corrective actions for an incident that are NOT COMPLETED
     */
    @Query("SELECT COUNT(ca) FROM CorrectiveAction ca WHERE ca.incident.id = :incidentId AND ca.status != 'COMPLETED'")
    long countByIncidentIdAndStatusNot(Long incidentId);
}
