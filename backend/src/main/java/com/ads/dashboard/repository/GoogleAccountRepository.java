package com.ads.dashboard.repository;

import com.ads.dashboard.entity.GoogleAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GoogleAccountRepository extends JpaRepository<GoogleAccount, Long> {
    List<GoogleAccount> findByUserIdOrderByConnectedAtDesc(Long userId);
    Optional<GoogleAccount> findByIdAndUserId(Long id, Long userId);
    Optional<GoogleAccount> findByUserIdAndCustomerId(Long userId, String customerId);
}
