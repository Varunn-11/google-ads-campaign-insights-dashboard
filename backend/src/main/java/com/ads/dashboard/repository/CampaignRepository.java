package com.ads.dashboard.repository;

import com.ads.dashboard.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    Optional<Campaign> findByGoogleAccountIdAndGoogleCampaignId(Long googleAccountId, String googleCampaignId);

    @Query("""
        SELECT c FROM Campaign c
        JOIN FETCH c.googleAccount ga
        WHERE ga.user.id = :userId
          AND (:accountId IS NULL OR ga.id = :accountId)
          AND (:status IS NULL OR :status = '' OR UPPER(c.campaignStatus) = UPPER(:status))
          AND (:search IS NULL OR :search = '' OR LOWER(c.campaignName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.googleCampaignId) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    List<Campaign> findFilteredCampaigns(
        @Param("userId") Long userId,
        @Param("accountId") Long accountId,
        @Param("status") String status,
        @Param("search") String search
    );

    @Query("""
        SELECT c FROM Campaign c
        JOIN FETCH c.googleAccount ga
        WHERE c.id = :campaignId AND ga.user.id = :userId
        """)
    Optional<Campaign> findByIdAndUserId(@Param("campaignId") Long campaignId, @Param("userId") Long userId);
}
