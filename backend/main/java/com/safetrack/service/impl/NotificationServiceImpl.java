package com.safetrack.service.impl;

import com.safetrack.dto.response.NotificationResponse;
import com.safetrack.entity.Notification;
import com.safetrack.entity.User;
import com.safetrack.exception.ResourceNotFoundException;
import com.safetrack.repository.NotificationRepository;
import com.safetrack.repository.UserRepository;
import com.safetrack.service.NotificationService;
import com.safetrack.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    @Override
    public void notifyActionAssigned(User user, String actionTitle, String incidentTitle, String dueDate) {
        if (user == null || user.getEmail() == null) {
            log.warn("Cannot send notification: user or email is null");
            return;
        }
        
        String subject = "New Corrective Action Assigned: " + actionTitle;
        String body = buildActionAssignmentEmailBody(user.getName(), actionTitle, incidentTitle, dueDate);
        
        // Send email notification
        sendEmailNotification(user.getEmail(), subject, body);
        
        // Create in-app notification
        createInAppNotification(user.getId(), 
            "Action Assigned", 
            actionTitle + " for incident: " + incidentTitle,
            "CORRECTIVE_ACTION_ASSIGNED",
            "/corrective-actions");
        
        log.info("Notification sent to user: {} for action: {}", user.getEmail(), actionTitle);
    }

    @Override
    public void notifyInvestigationAssigned(User user, String incidentTitle, String dueDate, Long incidentId) {
        if (user == null || user.getEmail() == null) {
            log.warn("Cannot send investigation assignment notification: user or email is null");
            return;
        }

        String subject = "Investigation Assigned: " + incidentTitle;
        String body = buildInvestigationAssignmentEmailBody(user.getName(), incidentTitle, dueDate, incidentId);

        sendEmailNotification(user.getEmail(), subject, body);

        createInAppNotification(
                user.getId(),
                "Investigation Assigned",
                incidentTitle + " has been assigned to you for investigation",
                "INVESTIGATION_ASSIGNED",
                "/incidents/" + incidentId + "/investigate");

        log.info("Investigation assignment notification sent to user: {} for incident: {}", user.getEmail(), incidentTitle);
    }

    @Override
    @Transactional
    public NotificationResponse createInAppNotification(Long userId, String title, String message, String type, String actionUrl) {
        try {
            Notification notification = Notification.builder()
                    .title(title)
                    .message(message)
                    .type(type)
                    .actionUrl(actionUrl)
                    .isRead(false)
                    .user(User.builder().id(userId).build()) // Lazy load reference
                    .build();

            Notification saved = notificationRepository.save(notification);
            log.info("IN-APP NOTIFICATION created for user {} | Title: {} | Type: {}", userId, title, type);
            return mapToResponse(saved);
        } catch (Exception e) {
            log.error("Failed to create in-app notification for user {}: {}", userId, e.getMessage());
            return null;
        }
    }

    @Override
    public void sendEmailNotification(String email, String subject, String body) {
        // EMAIL STUB: This would integrate with actual email service (SendGrid, SMTP, etc.)
        // For development, we log the email
        log.info("EMAIL STUB - TO: {} | SUBJECT: {} | BODY:\n{}", email, subject, body);
        
        // In production, this would call:
        // mailService.send(email, subject, body);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications() {
        try {
            User currentUser = securityUtils.getCurrentUser();
            return notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId())
                    .stream()
                    .map(this::mapToResponse)
                    .toList();
        } catch (RuntimeException ex) {
            // If no authenticated user is present, return empty list instead of throwing 500
            log.debug("No authenticated user while fetching notifications: {}", ex.getMessage());
            return List.of();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        try {
            User currentUser = securityUtils.getCurrentUser();
            return notificationRepository.countByUserIdAndIsReadFalse(currentUser.getId());
        } catch (RuntimeException ex) {
            log.debug("No authenticated user while fetching unread count: {}", ex.getMessage());
            return 0L;
        }
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        
        User currentUser = securityUtils.getCurrentUser();
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized to mark this notification as read");
        }

        notification.setIsRead(true);
        notification.setReadAt(LocalDateTime.now());
        notificationRepository.save(notification);
        log.info("Notification {} marked as read by user {}", notificationId, currentUser.getEmail());
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        User currentUser = securityUtils.getCurrentUser();
        List<Notification> unreadNotifications = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(currentUser.getId());
        
        unreadNotifications.forEach(notif -> {
            notif.setIsRead(true);
            notif.setReadAt(LocalDateTime.now());
        });
        
        notificationRepository.saveAll(unreadNotifications);
        log.info("All notifications marked as read for user {}", currentUser.getEmail());
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        
        User currentUser = securityUtils.getCurrentUser();
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized to delete this notification");
        }

        notificationRepository.delete(notification);
        log.info("Notification {} deleted by user {}", notificationId, currentUser.getEmail());
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .actionUrl(notification.getActionUrl())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .build();
    }

    private String buildActionAssignmentEmailBody(String userName, String actionTitle, 
                                                   String incidentTitle, String dueDate) {
        return String.format("""
                Hi %s,
                
                You have been assigned a new corrective action in SafeTrack.
                
                Action Title: %s
                Incident: %s
                Due Date: %s
                
                Please log into SafeTrack to view details and provide updates.
                
                Dashboard: /corrective-actions
                
                Best regards,
                SafeTrack Incident Management System
                """, userName, actionTitle, incidentTitle, dueDate);
    }

    private String buildInvestigationAssignmentEmailBody(String userName, String incidentTitle, String dueDate, Long incidentId) {
        return String.format("""
                Hi %s,
                
                You have been assigned a new investigation in SafeTrack.
                
                Incident: %s
                Incident ID: INC-%04d
                Due Date: %s
                
                Please log into SafeTrack and document the investigation findings, root cause, and contributing factors.
                
                Open Investigation: /incidents/%d/investigate
                
                Best regards,
                SafeTrack Incident Management System
                """, userName, incidentTitle, incidentId, dueDate, incidentId);
    }

    @Override
    public void notifyInvestigationCompleted(User investigator, String incidentTitle, Long incidentId, String safetyOfficerEmail) {
        if (investigator == null || safetyOfficerEmail == null) {
            log.warn("Cannot send investigation completion notification: investigator or safety officer email is null");
            return;
        }

        String subject = "Investigation Completed: " + incidentTitle;
        String body = buildInvestigationCompletionEmailBody(investigator.getName(), incidentTitle, incidentId);

        // Send email notification to safety officer
        sendEmailNotification(safetyOfficerEmail, subject, body);

        userRepository.findByEmail(safetyOfficerEmail).ifPresent(safetyOfficer ->
            createInAppNotification(
                safetyOfficer.getId(),
                "Investigation Completed",
                incidentTitle + " has been completed by " + investigator.getName(),
                "INVESTIGATION_COMPLETED",
                "/incidents/" + incidentId));

        // Create in-app notification for safety officer
        // In a real scenario, we'd fetch the safety officer's user ID, but for now we'll log it
        log.info("Investigation completion notification sent to safety officer: {} for incident: {}", safetyOfficerEmail, incidentTitle);
    }

    private String buildInvestigationCompletionEmailBody(String investigatorName, String incidentTitle, Long incidentId) {
        return String.format("""
                Investigation Completed
                
                Investigator: %s
                Incident: %s (INC-%04d)
                
                The investigation has been completed with root cause analysis and findings documented.
                
                Please review the investigation findings and proceed with corrective actions.
                
                View Incident: /incidents/%d
                
                Best regards,
                SafeTrack Incident Management System
                """, investigatorName, incidentTitle, incidentId, incidentId);
    }
}

