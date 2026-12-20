package com.safetrack.service.impl;

import com.safetrack.dto.response.AttachmentResponse;
import com.safetrack.entity.Attachment;
import com.safetrack.entity.CorrectiveAction;
import com.safetrack.entity.Incident;
import com.safetrack.exception.BadRequestException;
import com.safetrack.exception.ResourceNotFoundException;
import com.safetrack.repository.AttachmentRepository;
import com.safetrack.repository.CorrectiveActionRepository;
import com.safetrack.repository.IncidentRepository;
import org.springframework.security.access.AccessDeniedException;
import com.safetrack.service.AttachmentService;
import com.safetrack.util.SecurityUtils;
import com.safetrack.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentServiceImpl implements AttachmentService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpg",
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            "image/bmp",
            "image/svg+xml",
            "image/tiff",
            "image/heic",
            "image/heif",
            "image/avif",
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final AttachmentRepository attachmentRepository;
    private final IncidentRepository incidentRepository;
    private final CorrectiveActionRepository correctiveActionRepository;
    private final SecurityUtils securityUtils;

    @Value("${app.storage.attachments-dir:uploads}")
    private String attachmentsDir;

    @Override
    @Transactional
    public List<AttachmentResponse> uploadAttachments(Long incidentId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", "id", incidentId));

        List<AttachmentResponse> responses = new ArrayList<>();
        for (MultipartFile file : files) {
            String originalFileName = null;
            Path storedFile = null;

            try {
                validateFile(file);

                originalFileName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "attachment" : file.getOriginalFilename());
                String uniqueFileName = UUID.randomUUID() + "_" + originalFileName;
                Path incidentDirectory = resolveStorageRoot().resolve("incident-" + incidentId);
                storedFile = incidentDirectory.resolve(uniqueFileName);

                Files.createDirectories(incidentDirectory);
                Files.copy(file.getInputStream(), storedFile, StandardCopyOption.REPLACE_EXISTING);
                log.info("Uploaded attachment for incident {}: {} to {}", incidentId, originalFileName, storedFile);
            } catch (IOException ex) {
                log.error("Failed to store attachment for incident {}: {}", incidentId, file.getOriginalFilename(), ex);
                throw new BadRequestException("Failed to store attachment: " + file.getOriginalFilename() + " (" + ex.getMessage() + ")");
            }

            Attachment attachment = Attachment.builder()
                    .fileName(originalFileName)
                    .fileType(file.getContentType())
                    .fileSize(file.getSize())
                    .storagePath(storedFile.toString())
                    .incident(incident)
                    .build();

            Attachment saved = attachmentRepository.save(attachment);
            responses.add(toResponse(saved));
        }

        return responses;
    }

    @Override
    @Transactional
    public List<AttachmentResponse> uploadAttachmentsForAction(Long correctiveActionId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }

        CorrectiveAction action = correctiveActionRepository.findById(correctiveActionId)
                .orElseThrow(() -> new ResourceNotFoundException("Corrective Action", "id", correctiveActionId));

        // Only the assigned action owner may upload attachments for an action and only for completed actions
        User currentUser = securityUtils.getCurrentUser();

        if (action.getAssignedUser() == null || currentUser == null || !action.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Only the assigned action owner may upload attachments for this corrective action.");
        }

        if (action.getStatus() != com.safetrack.entity.CorrectiveActionStatus.COMPLETED) {
            throw new BadRequestException("Attachments can only be uploaded for completed corrective actions.");
        }

        List<AttachmentResponse> responses = new ArrayList<>();
        for (MultipartFile file : files) {
            validateFile(file);

            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "attachment" : file.getOriginalFilename());
            String uniqueFileName = UUID.randomUUID() + "_" + originalFileName;
            Path actionDirectory = resolveStorageRoot().resolve("action-" + correctiveActionId);
            Path storedFile = actionDirectory.resolve(uniqueFileName);

            try {
                Files.createDirectories(actionDirectory);
                Files.copy(file.getInputStream(), storedFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new BadRequestException("Failed to store attachment: " + originalFileName);
            }

            Attachment attachment = Attachment.builder()
                    .fileName(originalFileName)
                    .fileType(file.getContentType())
                    .fileSize(file.getSize())
                    .storagePath(storedFile.toString())
                    .correctiveAction(action)
                    .build();

            Attachment saved = attachmentRepository.save(attachment);
            responses.add(toResponse(saved));
        }

        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttachmentResponse> getAttachmentsByAction(Long correctiveActionId) {
        return attachmentRepository.findByCorrectiveActionId(correctiveActionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadAttachment(Long attachmentId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment", "id", attachmentId));

        try {
            Path filePath = Paths.get(attachment.getStoragePath());
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Attachment file", "id", attachmentId);
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new BadRequestException("Invalid attachment path.");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please provide a valid attachment.");
        }
        if (file.getSize() > 10 * 1024 * 1024L) {
            throw new BadRequestException("Attachment size must not exceed 10 MB.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            log.warn("Unsupported MIME type: {} for file: {}", contentType, file.getOriginalFilename());
            throw new BadRequestException("Unsupported attachment type: " + contentType + ". Allowed types: JPG, PNG, GIF, WebP, PDF, Word documents.");
        }
    }

    @Override
    @Transactional
    public void deleteAttachment(Long attachmentId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment", "id", attachmentId));

        try {
            Path filePath = Paths.get(attachment.getStoragePath());
            Files.deleteIfExists(filePath);
            log.info("Deleted attachment file: {}", filePath);
        } catch (IOException ex) {
            log.warn("Failed to delete physical file for attachment: {}", attachmentId, ex);
        }

        attachmentRepository.delete(attachment);
        log.info("Deleted attachment record: {}", attachmentId);
    }

    private Path resolveStorageRoot() {
        Path root = Paths.get(attachmentsDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
            log.info("Attachments directory ensured at: {}", root);
            if (!Files.isWritable(root)) {
                log.error("Attachments directory is not writable: {}", root);
                throw new BadRequestException("Attachments directory is not writable. Check folder permissions.");
            }
        } catch (IOException ex) {
            log.error("Failed to create attachments directory: {}", root, ex);
            throw new BadRequestException("Unable to initialize attachment storage: " + ex.getMessage());
        }
        return root;
    }

    private AttachmentResponse toResponse(Attachment attachment) {
        AttachmentResponse.AttachmentResponseBuilder builder = AttachmentResponse.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .fileType(attachment.getFileType())
                .fileSize(attachment.getFileSize())
                .fileUrl("/attachments/" + attachment.getId() + "/download");

        if (attachment.getIncident() != null) {
            builder.incidentId(attachment.getIncident().getId());
        }
        if (attachment.getCorrectiveAction() != null) {
            builder.correctiveActionId(attachment.getCorrectiveAction().getId());
        }

        return builder.build();
    }
}