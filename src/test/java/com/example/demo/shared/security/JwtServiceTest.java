package com.example.demo.shared.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** NFR-01: صدور و اعتبارسنجی توکن JWT (امضا، انقضا، هویت کاربر). */
class JwtServiceTest {

    private static final String SECRET = "test-secret-key-at-least-32-bytes-long!!";
    private static final long ONE_MINUTE = 60_000L;

    private JwtService jwtService;
    private final UserDetails details = new User("7", "hash", List.of());

    @BeforeEach
    void setUp() {
        jwtService = newService(ONE_MINUTE);
    }

    private static JwtService newService(long expirationMillis) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", SECRET);
        ReflectionTestUtils.setField(service, "jwtExpiration", expirationMillis);
        return service;
    }

    @Test
    void generatedToken_carriesUserIdAsSubject() {
        String token = jwtService.generateToken(7L, details);
        assertEquals(7L, jwtService.extractUserId(token));
    }

    @Test
    void tokenIsAccepted_forTheSameUser() {
        String token = jwtService.generateToken(7L, details);
        assertTrue(jwtService.isTokenValid(token, details, 7L));
    }

    @Test
    void tokenIsRejected_forAnotherUser() {
        String token = jwtService.generateToken(7L, details);
        assertFalse(jwtService.isTokenValid(token, details, 8L));
    }

    @Test
    void extraClaims_areStoredInTheToken() {
        String token = jwtService.generateToken(Map.of("role", "DOCTOR"), 7L, details);
        assertEquals("DOCTOR", jwtService.extractClaim(token, claims -> claims.get("role", String.class)));
    }

    @Test
    void expiredToken_isRejected() {
        String expired = newService(-1_000L).generateToken(7L, details);
        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(expired, details, 7L));
    }

    @Test
    void tokenSignedWithAnotherKey_isRejected() {
        String forged = Jwts.builder()
                .subject("7")
                .expiration(new Date(System.currentTimeMillis() + ONE_MINUTE))
                .signWith(Keys.hmacShaKeyFor("another-secret-key-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8)))
                .compact();
        assertThrows(JwtException.class, () -> jwtService.extractUserId(forged));
    }

    @Test
    void unsignedToken_isRejected() {
        String unsigned = Jwts.builder().subject("7").compact();
        assertThrows(JwtException.class, () -> jwtService.extractUserId(unsigned));
    }

    @Test
    void malformedToken_isRejected() {
        assertThrows(JwtException.class, () -> jwtService.extractUserId("not-a-jwt"));
    }
}
