package com.safetrack.service;

import com.safetrack.dto.response.AttachmentResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachmentService {

    List<AttachmentResponse> uploadAttachments(Long incidentId, List<MultipartFile> files);

    List<AttachmentResponse> uploadAttachmentsForAction(Long correctiveActionId, List<MultipartFile> files);

    Resource downloadAttachment(Long attachmentId);

    List<AttachmentResponse> getAttachmentsByAction(Long correctiveActionId);

    void deleteAttachment(Long attachmentId);
}