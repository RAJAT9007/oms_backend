package com.example.OMS_1.Security;

import com.example.OMS_1.Entity.UserEntity;
import com.example.OMS_1.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // Set the private fields using ReflectionTestUtils (mimicking Spring @Value injection)
        ReflectionTestUtils.setField(jwtService, "secretKey", "bXlTZWNyZXRLZXlGb3JPTVNBcGlXaXRoQXRMZWFzdDI1NkJpdHNPZkxlbmd0aEZvclNlY3VyaXR5U2lnbmF0dXJlIQ==");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L); // 1 hour
    }

    @Test
    void testTokenGenerationAndExtraction() {
        UserEntity userEntity = UserEntity.builder()
                .email("test@example.com")
                .role(Role.ADMIN)
                .status("ACTIVE")
                .build();
        CustomUserDetails userDetails = new CustomUserDetails(userEntity);

        String token = jwtService.generateToken(userDetails);
        assertNotNull(token);
        assertTrue(token.length() > 0);

        String extractedUsername = jwtService.extractUsername(token);
        assertEquals("test@example.com", extractedUsername);

        String extractedRole = jwtService.extractClaim(token, claims -> claims.get("role", String.class));
        assertEquals("ADMIN", extractedRole);
    }

    @Test
    void testTokenValidation() {
        UserEntity userEntity = UserEntity.builder()
                .email("user@example.com")
                .role(Role.CUSTOMER)
                .status("ACTIVE")
                .build();
        CustomUserDetails userDetails = new CustomUserDetails(userEntity);

        String token = jwtService.generateToken(userDetails);
        assertTrue(jwtService.isTokenValid(token, userDetails));

        // Validation fails for different user
        UserEntity anotherUserEntity = UserEntity.builder()
                .email("another@example.com")
                .role(Role.CUSTOMER)
                .status("ACTIVE")
                .build();
        CustomUserDetails anotherUserDetails = new CustomUserDetails(anotherUserEntity);
        assertFalse(jwtService.isTokenValid(token, anotherUserDetails));
    }
}
