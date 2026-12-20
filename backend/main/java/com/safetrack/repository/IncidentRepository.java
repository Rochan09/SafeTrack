package com.safetrack.repository;

import com.safetrack.entity.Incident;
import com.safetrack.entity.IncidentStatus;
import com.safetrack.entity.SeverityLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByReportedById(Long userId);

    List<Incident> findByStatus(IncidentStatus status);

    List<Incident> findBySeverity(SeverityLevel severity);

    List<Incident> findByReportedByIdOrderByReportedDateDesc(Long userId);

    @Query("SELECT i FROM Incident i ORDER BY i.reportedDate DESC")
    List<Incident> findAllOrderByReportedDateDesc();

    long countByStatus(IncidentStatus status);

    long countBySeverity(SeverityLevel severity);

    @Query("SELECT i.severity, COUNT(i) FROM Incident i GROUP BY i.severity")
    List<Object[]> countGroupBySeverity();

    @Query("SELECT i.status, COUNT(i) FROM Incident i GROUP BY i.status")
    List<Object[]> countGroupByStatus();

    @Query("SELECT COUNT(i) FROM Incident i WHERE i.reportedBy.id = :userId")
    long countByReportedById(@Param("userId") Long userId);

    // ─── Filtered Search with Pagination ─────────────────────────────────────

    /**
     * Search incidents by title, description, or location with pagination
     */
    @Query("SELECT i FROM Incident i WHERE " +
           "LOWER(i.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.location) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "ORDER BY i.reportedDate DESC")
    Page<Incident> searchIncidents(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find incidents by status with pagination
     */
    Page<Incident> findByStatusOrderByReportedDateDesc(IncidentStatus status, Pageable pageable);

    /**
     * Find incidents by severity with pagination
     */
    Page<Incident> findBySeverityOrderByReportedDateDesc(SeverityLevel severity, Pageable pageable);

    /**
     * Find incidents by user who reported them with pagination
     */
    Page<Incident> findByReportedByIdOrderByReportedDateDesc(Long userId, Pageable pageable);

    /**
     * Find all incidents with pagination
     */
    Page<Incident> findAllByOrderByReportedDateDesc(Pageable pageable);

    /**
     * Complex filter: search by multiple criteria
     */
    @Query("SELECT i FROM Incident i WHERE " +
            "(:reportedById IS NULL OR i.reportedBy.id = :reportedById) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(i.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.location) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "(:location IS NULL OR LOWER(i.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:category IS NULL OR LOWER(i.category) LIKE LOWER(CONCAT('%', :category, '%'))) AND " +
           "(:type IS NULL OR LOWER(i.category) LIKE LOWER(CONCAT('%', :type, '%'))) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:severity IS NULL OR i.severity = :severity) AND " +
           "(:dateFrom IS NULL OR i.reportedDate >= :dateFrom) AND " +
           "(:dateToExclusive IS NULL OR i.reportedDate < :dateToExclusive)")
    Page<Incident> findByFilters(
        @Param("reportedById") Long reportedById,
        @Param("searchTerm") String searchTerm,
        @Param("location") String location,
        @Param("category") String category,
        @Param("type") String type,
        @Param("status") IncidentStatus status,
        @Param("severity") SeverityLevel severity,
        @Param("dateFrom") LocalDateTime dateFrom,
        @Param("dateToExclusive") LocalDateTime dateToExclusive,
        Pageable pageable
    );

    /**
     * Find incidents within an inclusive date range (reportedDate >= from AND reportedDate < toExclusive)
     */
    @Query("SELECT i FROM Incident i WHERE (:from IS NULL OR i.reportedDate >= :from) AND (:toExclusive IS NULL OR i.reportedDate < :toExclusive)")
    List<Incident> findByReportedDateBetween(@Param("from") java.time.LocalDateTime from, @Param("toExclusive") java.time.LocalDateTime toExclusive);

    /**
     * Find an incident by its public reference id (e.g., INC-0001)
     */
    Optional<Incident> findByReferenceId(String referenceId);

    /**
     * Find all incidents assigned to a specific user (investigator)
     */
    List<Incident> findByAssignedToIdOrderByReportedDateDesc(Long userId);

    /**
     * Find incidents assigned to a user with pagination
     */
    Page<Incident> findByAssignedToIdOrderByReportedDateDesc(Long userId, Pageable pageable);
}
