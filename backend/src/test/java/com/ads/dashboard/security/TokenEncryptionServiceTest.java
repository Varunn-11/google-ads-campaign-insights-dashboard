package com.ads.dashboard.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class TokenEncryptionServiceTest {

    @Test
    void encryptsAndDecryptsRefreshTokensRoundTrip() {
        TokenEncryptionService service = new TokenEncryptionService();
        ReflectionTestUtils.setField(service, "configuredKey", "");
        service.init();

        String originalToken = "1//0gExampleRefreshTokenValue12345";
        String encrypted = service.encrypt(originalToken);

        assertNotNull(encrypted);
        assertNotEquals(originalToken, encrypted);
        assertEquals(originalToken, service.decrypt(encrypted));
    }
}
