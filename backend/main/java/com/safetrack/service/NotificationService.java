package com.safetrack.service;

import com.safetrack.dto.response.NotificationResponse;
import com.safetrack.entity.User;

import java.util.List;

public interface NotificationService {
    
    /**
     * Send notification to user when assigned a corrective action
     * @param user The user being assigned
     * @param actionTitle The title of the corrective action
     * @param incidentTitle The title of the linked incident
     * @param dueDate The due date for the action
     */
    void notifyActionAssigned(User user, String actionTitle, String incidentTitle, String dueDate);

    /**
     * Send notification to investigator when an incident is assigned for investigation
     * @param user The investigator being assigned
     * @param incidentTitle The title of the incident
     * @param dueDate The investigation due date
     * @param incidentId The incident ID
     */
    void notifyInvestigationAssigned(User user, String incidentTitle, String dueDate, Long incidentId);

    /**
     * Notify when investigation has been completed
     * @param investigator The investigator who submitted findings
     * @param incidentTitle The title of the incident
     * @param incidentId The incident ID
     * @param safetyOfficerEmail The email of the safety officer to notify
     */
    void notifyInvestigationCompleted(User investigator, String incidentTitle, Long incidentId, String safetyOfficerEmail);
    
    /**
     * Create and save in-app notification to database
     * @param userId The recipient user ID
     * @param title Notification title
     * @param message Notification message
     * @param type Notification type (CORRECTIVE_ACTION_ASSIGNED, etc.)
     * @param actionUrl Optional URL to action resource
     */
    NotificationResponse createInAppNotification(Long userId, String title, String message, String type, String actionUrl);
    
    /**
     * Send email notification
     * @param email Recipient email
     * @param subject Email subject
     * @param body Email body (plain text or HTML)
     */
    void sendEmailNotification(String email, String subject, String body);

    /**
     * Get all notifications for current user
     */
    List<NotificationResponse> getMyNotifications();

    /**
     * Get unread notifications count for current user
     */
    long getUnreadCount();

    /**
     * Mark notification as read
     */
    void markAsRead(Long notificationId);

    /**
     * Mark all notifications as read for current user
     */
    void markAllAsRead();

    /**
     * Delete notification
     */
    void deleteNotification(Long notificationId);
}

