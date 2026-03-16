package com.finnomo.mw.model;

import javax.persistence.*;
import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Template configuration for different notification types
 * Supports SMS, Email, and In-app notifications with different scenarios
 */
@Entity
@Table(name = "MW_NOTIFICATION_TEMPLATE")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "TEMPLATE_CODE", nullable = false, unique = true)
    private String templateCode;

    @Column(name = "DOCUMENT_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @Column(name = "NOTIFICATION_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;

    @Column(name = "SCENARIO_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    private ScenarioType scenarioType;

    @Column(name = "CHANNEL", nullable = false)
    @Enumerated(EnumType.STRING)
    private Channel channel;

    @Column(name = "SUBJECT", length = 500)
    private String subject;

    @Column(name = "MESSAGE_TEMPLATE", columnDefinition = "TEXT", nullable = false)
    private String messageTemplate;

    @Column(name = "BANNER_TITLE", length = 200)
    private String bannerTitle;

    @Column(name = "BANNER_SUBTITLE", length = 500)
    private String bannerSubtitle;

    @Column(name = "TRIGGER_DAYS_BEFORE", nullable = false)
    private Integer triggerDaysBefore;

    @Column(name = "IS_ACTIVE", nullable = false)
    private Boolean isActive = true;

    @Column(name = "CREATED_BY")
    private String createdBy;

    @Column(name = "CREATION_TIMESTAMP")
    private Timestamp creationTimestamp;

    @Column(name = "UPDATED_BY")
    private String updatedBy;

    @Column(name = "UPDATE_TIMESTAMP")
    private Timestamp updateTimestamp;

    public enum DocumentType {
        QID, VISA, GCCID, PASSPORT, CR
    }

    public enum NotificationType {
        PRE_EXPIRY,           // Before document expires
        ON_EXPIRY,            // On the day of expiry
        GRACE_PERIOD_WARNING, // During grace period
        GRACE_PERIOD_FINAL,   // Final warning before lock
        ACCOUNT_LOCKED        // After grace period ends
    }

    public enum ScenarioType {
        EXPIRY_REMINDER,      // Standard expiry reminder
        GRACE_PERIOD_ALERT,   // Grace period alerts
        ACCOUNT_LOCK_WARNING, // Account will be locked
        ACCOUNT_LOCKED_NOTICE // Account has been locked
    }

    public enum Channel {
        SMS, EMAIL, IN_APP_BANNER, PUSH_NOTIFICATION
    }
}



