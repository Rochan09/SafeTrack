package com.safetrack.controller;

import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.AttachmentResponse;
import com.safetrack.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/attachments")
@RequiredArgsConstructor
@Tag(name = "Attachments", description = "Incident attachment upload and download")
@SecurityRequirement(name = "BearerAuth")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping(value = "/incidents/{incidentId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload attachments for an incident")
    public ResponseEntity<ApiResponse<List<AttachmentResponse>>> uploadAttachments(
            @PathVariable Long incidentId,
            @RequestPart("files") List<MultipartFile> files) {

        List<AttachmentResponse> responses = attachmentService.uploadAttachments(incidentId, files);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attachments uploaded successfully", responses));
    }

    @PostMapping("/corrective-action/{correctiveActionId}")
    @Operation(summary = "Upload attachments for corrective action")
    public ResponseEntity<ApiResponse<List<AttachmentResponse>>> uploadAttachmentsForAction(
            @PathVariable Long correctiveActionId,
            @RequestParam("files") List<MultipartFile> files) {
        List<AttachmentResponse> responses = attachmentService.uploadAttachmentsForAction(correctiveActionId, files);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attachments uploaded for corrective action", responses));
    }

    @GetMapping("/corrective-action/{correctiveActionId}")
    @Operation(summary = "Get attachments for corrective action")
    public ResponseEntity<ApiResponse<List<AttachmentResponse>>> getAttachmentsByAction(
            @PathVariable Long correctiveActionId) {
        List<AttachmentResponse> responses = attachmentService.getAttachmentsByAction(correctiveActionId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{attachmentId}/download")
    @Operation(summary = "Download an attachment")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long attachmentId) {
        Resource resource = attachmentService.downloadAttachment(attachmentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"file\"")
                .body(resource);
    }

    @DeleteMapping("/{attachmentId}")
    @Operation(summary = "Delete an attachment")
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(@PathVariable Long attachmentId) {
        attachmentService.deleteAttachment(attachmentId);
        return ResponseEntity.ok(ApiResponse.success("Attachment deleted successfully", null));
    }
}