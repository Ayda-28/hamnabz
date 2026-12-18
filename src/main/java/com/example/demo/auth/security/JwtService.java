
package com.example.demo.auth.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    /** حداقل طول کلید HS256 بر حسب بایت (۲۵۶ بیت). */
    private static final int MIN_SECRET_BYTES = 32;

    /**
     * fail-fast: اگر jwt.secret خالی یا کوتاه‌تر از ۳۲ بایت باشد، برنامه
     * همان ابتدای اجرا متوقف می‌شود، نه هنگام اولین ورود کاربر.
     */
    @PostConstruct
    void validateSecret() {
        if (secretKey == null
                || secretKey.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "jwt.secret باید حداقل " + MIN_SECRET_BYTES + " بایت باشد؛ آن را در "
                            + "application-local.properties یا متغیر JWT_SECRET تنظیم کنید.");
        }
    }

    public Long extractUserId(String token) {
        return Long.parseLong(extractClaim(token, Claims::getSubject));
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(Long userId, UserDetails userDetails) {
        return generateToken(new HashMap<>(), userId, userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, Long userId, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(String.valueOf(userId)) // سابجکت حالا ID است
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails, Long userId) {
        final Long extractedId = extractUserId(token);
        return (extractedId.equals(userId)) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token).getPayload();
    }

    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
}