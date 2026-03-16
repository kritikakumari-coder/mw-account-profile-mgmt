package com.finnomo.mw.model;

import javax.persistence.*;
import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Configuration table for document expiry settings
 * Separates grace period from notification settings
 */
@Entity
@Table(name = "MW_DOCUMENT_EXPIRY_CONFIG")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentExpiryConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "DOCUMENT_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @Column(name = "CONFIG_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    private ConfigType configType;

    @Column(name = "CONFIG_KEY", nullable = false)
    private String configKey;

    @Column(name = "CONFIG_VALUE", nullable = false)
    private String configValue;

    @Column(name = "DESCRIPTION")
    private String description;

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

    public enum ConfigType {
        GRACE_PERIOD,           // How long after expiry user can still use services
        NOTIFICATION_PERIOD,    // When to start showing notifications (days before expiry)
        BANNER_DISPLAY_PERIOD,  // When to show in-app banners
        SMS_NOTIFICATION_PERIOD, // When to send SMS notifications
        EMAIL_NOTIFICATION_PERIOD // When to send email notifications
    }
}



