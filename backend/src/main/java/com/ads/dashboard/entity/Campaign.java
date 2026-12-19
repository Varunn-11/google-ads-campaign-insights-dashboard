package com.ads.dashboard.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "campaigns",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_campaigns_account_google_id", columnNames = {"google_account_id", "google_campaign_id"})
    },
    indexes = {
        @Index(name = "idx_campaigns_account_id", columnList = "google_account_id"),
        @Index(name = "idx_campaigns_status", columnList = "campaign_status")
    }
)
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "google_campaign_id", nullable = false, length = 64)
    private String googleCampaignId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "google_account_id", nullable = false, foreignKey = @ForeignKey(name = "fk_campaigns_account"))
    private GoogleAccount googleAccount;

    @Column(name = "campaign_name", nullable = false, length = 200)
    private String campaignName;

    @Column(name = "campaign_type", nullable = false, length = 64)
    private String campaignType;

    @Column(name = "campaign_status", nullable = false, length = 32)
    private String campaignStatus;

    @Column(name = "daily_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal dailyBudget = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CampaignMetrics> metrics = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGoogleCampaignId() {
        return googleCampaignId;
    }

    public void setGoogleCampaignId(String googleCampaignId) {
        this.googleCampaignId = googleCampaignId;
    }

    public GoogleAccount getGoogleAccount() {
        return googleAccount;
    }

    public void setGoogleAccount(GoogleAccount googleAccount) {
        this.googleAccount = googleAccount;
    }

    public String getCampaignName() {
        return campaignName;
    }

    public void setCampaignName(String campaignName) {
        this.campaignName = campaignName;
    }

    public String getCampaignType() {
        return campaignType;
    }

    public void setCampaignType(String campaignType) {
        this.campaignType = campaignType;
    }

    public String getCampaignStatus() {
        return campaignStatus;
    }

    public void setCampaignStatus(String campaignStatus) {
        this.campaignStatus = campaignStatus;
    }

    public BigDecimal getDailyBudget() {
        return dailyBudget;
    }

    public void setDailyBudget(BigDecimal dailyBudget) {
        this.dailyBudget = dailyBudget;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<CampaignMetrics> getMetrics() {
        return metrics;
    }

    public void setMetrics(List<CampaignMetrics> metrics) {
        this.metrics = metrics;
    }
}
