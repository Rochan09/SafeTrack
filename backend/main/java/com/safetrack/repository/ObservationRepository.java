package com.safetrack.repository;

import com.safetrack.entity.Observation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByReportedById(Long userId);

    @Query("SELECT o FROM Observation o ORDER BY o.reportedDate DESC")
    List<Observation> findAllOrderByReportedDateDesc();

    long countByReportedById(Long userId);
}
