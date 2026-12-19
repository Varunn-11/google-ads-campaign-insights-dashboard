package com.ads.dashboard.repository;

import com.ads.dashboard.entity.SyncHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SyncHistoryRepository extends JpaRepository<SyncHistory, Long> {

    @Query("""
        SELECT sh FROM SyncHistory sh
        JOIN FETCH sh.googleAccount ga
        WHERE ga.user.id = :userId
          AND (:accountId IS NULL OR ga.id = :accountId)
        ORDER BY sh.syncStartedAt DESC
        """)
    List<SyncHistory> findRecentByUserId(
        @Param("userId") Long userId,
        @Param("accountId") Long accountId
    );

    Optional<SyncHistory> findFirstByGoogleAccountIdAndSyncStatusOrderBySyncCompletedAtDesc(
        Long googleAccountId,
        String syncStatus
    );

    @Query("""
        SELECT sh FROM SyncHistory sh
        JOIN sh.googleAccount ga
        WHERE ga.user.id = :userId
          AND (:accountId IS NULL OR ga.id = :accountId)
          AND sh.syncStatus = 'SUCCESS'
        ORDER BY sh.syncCompletedAt DESC
        """)
    List<SyncHistory> findSuccessfulSyncsByUser(
        @Param("userId") Long userId,
        @Param("accountId") Long accountId
    );
}
