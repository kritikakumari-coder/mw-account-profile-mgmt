package com.finnomo.mw.model;

import javax.persistence.*;
import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Configuration for in-app banners
 * Supports different banner types and display conditions
 */
@Entity
@Table(name = "MW_BANNER_CONFIG")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BannerConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "BANNER_CODE", nullable = false, unique = true)
    private String bannerCode;

    @Column(name = "DOCUMENT_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @Column(name = "BANNER_TYPE", nullable = false)
    @Enumerated(EnumType.STRING)
    private BannerType bannerType;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "MESSAGE", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "BUTTON_TEXT", length = 100)
    private String buttonText;

    @Column(name = "BUTTON_ACTION", length = 200)
    private String buttonAction;

    @Column(name = "DISPLAY_START_DAYS", nullable = false)
    private Integer displayStartDays; // Days before expiry to start showing

    @Column(name = "DISPLAY_END_DAYS")
    private Integer displayEndDays; // Days after expiry to stop showing (null = show until updated)

    @Column(name = "PRIORITY", nullable = false)
    private Integer priority = 1; // Banner display priority (1 = highest)

    @Column(name = "BANNER_STYLE", length = 50)
    private String bannerStyle; // CSS class or style identifier

    @Column(name = "IS_DISMISSIBLE", nullable = false)
    private Boolean isDismissible = true;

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

    public enum BannerType {
        EXPIRY_WARNING,       // Before expiry
        EXPIRED_GRACE,        // After expiry, during grace period
        GRACE_ENDING,         // Grace period ending soon
        ACCOUNT_LOCKED        // Account locked due to expiry
    }
}



