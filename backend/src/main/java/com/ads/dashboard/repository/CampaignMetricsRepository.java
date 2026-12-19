package com.ads.dashboard.repository;

import com.ads.dashboard.entity.CampaignMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CampaignMetricsRepository extends JpaRepository<CampaignMetrics, Long> {

    Optional<CampaignMetrics> findByCampaignIdAndReportDate(Long campaignId, LocalDate reportDate);

    @Query("""
        SELECT m FROM CampaignMetrics m
        JOIN FETCH m.campaign c
        JOIN c.googleAccount ga
        WHERE ga.user.id = :userId
          AND (:accountId IS NULL OR ga.id = :accountId)
          AND (:campaignId IS NULL OR c.id = :campaignId)
          AND m.reportDate BETWEEN :startDate AND :endDate
        ORDER BY m.reportDate ASC
        """)
    List<CampaignMetrics> findMetricsForUser(
        @Param("userId") Long userId,
        @Param("accountId") Long accountId,
        @Param("campaignId") Long campaignId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT m FROM CampaignMetrics m
        WHERE m.campaign.id = :campaignId
          AND m.reportDate BETWEEN :startDate AND :endDate
        ORDER BY m.reportDate ASC
        """)
    List<CampaignMetrics> findByCampaignIdAndDateRange(
        @Param("campaignId") Long campaignId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}
