package com.ads.dashboard.service;

import com.ads.dashboard.dto.AuthResponse;
import com.ads.dashboard.dto.LoginRequest;
import com.ads.dashboard.dto.RegisterRequest;
import com.ads.dashboard.entity.GoogleAccount;
import com.ads.dashboard.entity.SyncHistory;
import com.ads.dashboard.entity.User;
import com.ads.dashboard.exception.BadRequestException;
import com.ads.dashboard.provider.CampaignDataProvider;
import com.ads.dashboard.provider.DemoCampaignDataProvider;
import com.ads.dashboard.repository.GoogleAccountRepository;
import com.ads.dashboard.repository.SyncHistoryRepository;
import com.ads.dashboard.repository.UserRepository;
import com.ads.dashboard.security.JwtTokenProvider;
import com.ads.dashboard.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final GoogleAccountRepository googleAccountRepository;
    private final SyncHistoryRepository syncHistoryRepository;
    private final DemoCampaignDataProvider demoCampaignDataProvider;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
        UserRepository userRepository,
        GoogleAccountRepository googleAccountRepository,
        SyncHistoryRepository syncHistoryRepository,
        DemoCampaignDataProvider demoCampaignDataProvider,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtTokenProvider jwtTokenProvider
    ) {
        this.userRepository = userRepository;
        this.googleAccountRepository = googleAccountRepository;
        this.syncHistoryRepository = syncHistoryRepository;
        this.demoCampaignDataProvider = demoCampaignDataProvider;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.password()));
        user = userRepository.save(user);

        // Provision a Demo Mode account in MySQL so the user can explore realistic analytics immediately
        provisionDemoAccountForUser(user);

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtTokenProvider.generateToken(principal);
        return buildAuthResponse(token, user);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(principal);
        User user = userRepository.findById(principal.getId())
            .orElseThrow(() -> new BadRequestException("Authenticated user record not found."));
        return buildAuthResponse(token, user);
    }

    public AuthResponse.UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BadRequestException("User not found."));
        return new AuthResponse.UserProfileResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getCreatedAt()
        );
    }

    @Transactional
    public GoogleAccount provisionDemoAccountForUser(User user) {
        return googleAccountRepository.findByUserIdAndCustomerId(user.getId(), "DEMO-842-1904")
            .orElseGet(() -> {
                GoogleAccount demoAccount = new GoogleAccount();
                demoAccount.setUser(user);
                demoAccount.setCustomerId("DEMO-842-1904");
                demoAccount.setAccountName("Acme Commerce Demo Account");
                demoAccount.setConnectionStatus(GoogleAccount.STATUS_DEMO);
                demoAccount.setEncryptedRefreshToken(null);
                demoAccount = googleAccountRepository.save(demoAccount);

                SyncHistory sync = new SyncHistory();
                sync.setGoogleAccount(demoAccount);
                sync.setSyncStartedAt(Instant.now());
                sync.setSyncStatus(SyncHistory.STATUS_IN_PROGRESS);
                sync = syncHistoryRepository.save(sync);

                CampaignDataProvider.SyncOutcome outcome = demoCampaignDataProvider.syncAccountCampaigns(demoAccount);
                sync.setSyncCompletedAt(Instant.now());
                sync.setSyncStatus(SyncHistory.STATUS_SUCCESS);
                sync.setErrorMessage("DEMO DATA seeded: " + outcome.campaignsSynced() + " campaigns, " + outcome.metricRowsSynced() + " daily rows.");
                syncHistoryRepository.save(sync);
                return demoAccount;
            });
    }

    private AuthResponse buildAuthResponse(String token, User user) {
        return new AuthResponse(
            token,
            "Bearer",
            new AuthResponse.UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getCreatedAt()
            )
        );
    }
}
