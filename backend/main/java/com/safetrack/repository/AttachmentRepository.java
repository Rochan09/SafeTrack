package com.safetrack.repository;

import com.safetrack.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    List<Attachment> findByIncidentId(Long incidentId);

    List<Attachment> findByCorrectiveActionId(Long correctiveActionId);

    void deleteByIncidentId(Long incidentId);

    void deleteByCorrectiveActionId(Long correctiveActionId);
}
