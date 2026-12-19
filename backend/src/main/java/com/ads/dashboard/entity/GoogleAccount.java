package com.ads.dashboard.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "google_accounts",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_google_accounts_user_customer", columnNames = {"user_id", "customer_id"})
    },
    indexes = {
        @Index(name = "idx_google_accounts_user_id", columnList = "user_id"),
        @Index(name = "idx_google_accounts_status", columnList = "connection_status")
    }
)
public class GoogleAccount {

    public static final String STATUS_DEMO = "DEMO_ACTIVE";
    public static final String STATUS_CONNECTED = "CONNECTED";
    public static final String STATUS_DISCONNECTED = "DISCONNECTED";
    public static final String STATUS_ERROR = "ERROR";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_google_accounts_user"))
    private User user;

    @Column(name = "customer_id", nullable = false, length = 32)
    private String customerId;

    @Column(name = "account_name", nullable = false, length = 150)
    private String accountName;

    @Column(name = "encrypted_refresh_token", columnDefinition = "TEXT")
    private String encryptedRefreshToken;

    @Column(name = "connection_status", nullable = false, length = 32)
    private String connectionStatus;

    @Column(name = "connected_at", nullable = false)
    private Instant connectedAt;

    @OneToMany(mappedBy = "googleAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Campaign> campaigns = new ArrayList<>();

    @OneToMany(mappedBy = "googleAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SyncHistory> syncHistories = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.connectedAt == null) {
            this.connectedAt = Instant.now();
        }
    }

    public boolean isDemoAccount() {
        return STATUS_DEMO.equalsIgnoreCase(this.connectionStatus)
            || (this.customerId != null && this.customerId.startsWith("DEMO-"));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getEncryptedRefreshToken() {
        return encryptedRefreshToken;
    }

    public void setEncryptedRefreshToken(String encryptedRefreshToken) {
        this.encryptedRefreshToken = encryptedRefreshToken;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public Instant getConnectedAt() {
        return connectedAt;
    }

    public void setConnectedAt(Instant connectedAt) {
        this.connectedAt = connectedAt;
    }

    public List<Campaign> getCampaigns() {
        return campaigns;
    }

    public void setCampaigns(List<Campaign> campaigns) {
        this.campaigns = campaigns;
    }

    public List<SyncHistory> getSyncHistories() {
        return syncHistories;
    }

    public void setSyncHistories(List<SyncHistory> syncHistories) {
        this.syncHistories = syncHistories;
    }
}
