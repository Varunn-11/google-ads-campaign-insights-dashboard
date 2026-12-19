package com.ads.dashboard.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "sync_history",
    indexes = {
        @Index(name = "idx_sync_history_account_started", columnList = "google_account_id, sync_started_at")
    }
)
public class SyncHistory {

    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "google_account_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sync_history_account"))
    private GoogleAccount googleAccount;

    @Column(name = "sync_started_at", nullable = false)
    private Instant syncStartedAt;

    @Column(name = "sync_completed_at")
    private Instant syncCompletedAt;

    @Column(name = "sync_status", nullable = false, length = 32)
    private String syncStatus;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        if (this.syncStartedAt == null) {
            this.syncStartedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GoogleAccount getGoogleAccount() {
        return googleAccount;
    }

    public void setGoogleAccount(GoogleAccount googleAccount) {
        this.googleAccount = googleAccount;
    }

    public Instant getSyncStartedAt() {
        return syncStartedAt;
    }

    public void setSyncStartedAt(Instant syncStartedAt) {
        this.syncStartedAt = syncStartedAt;
    }

    public Instant getSyncCompletedAt() {
        return syncCompletedAt;
    }

    public void setSyncCompletedAt(Instant syncCompletedAt) {
        this.syncCompletedAt = syncCompletedAt;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
