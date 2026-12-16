package com.example.demo.shared.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** NFR-01 / NFR-03 / NFR-08: فیلتر JWT باید فقط کاربر معتبر و فعال را احراز هویت کند. */
class JwtAuthenticationFilterTest {

    private static final String SECRET = "test-secret-key-at-least-32-bytes-long!!";
    private static final long USER_ID = 7L;
    private static final String USER_NAME = "7";

    private JwtService jwtService;
    private CustomUserDetailsService users;
    private FilterChain chain;
    private JwtAuthenticationFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        jwtService = newService(60_000L);
        users = mock(CustomUserDetailsService.class);
        chain = mock(FilterChain.class);
        filter = new JwtAuthenticationFilter(jwtService, users);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private static JwtService newService(long expirationMillis) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", SECRET);
        ReflectionTestUtils.setField(service, "jwtExpiration", expirationMillis);
        return service;
    }

    /** کاربر بیمار با وضعیت فعال یا غیرفعال، با شناسه‌ی USER_ID. */
    private static UserDetails user(boolean enabled) {
        return new User(USER_NAME, "hash", enabled, true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_PATIENT")));
    }

    private void withBearer(String token) {
        request.addHeader("Authorization", "Bearer " + token);
    }

    private void run() throws Exception {
        filter.doFilter(request, response, chain);
    }

    private void assertNotAuthenticated() {
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void noAuthorizationHeader_continuesWithoutAuthentication() throws Exception {
        run();
        assertNotAuthenticated();
        verify(chain).doFilter(request, response);
        verifyNoInteractions(users);
    }

    @Test
    void nonBearerHeader_isIgnored() throws Exception {
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");
        run();
        assertNotAuthenticated();
        verify(chain).doFilter(request, response);
        verifyNoInteractions(users);
    }

    @Test
    void validToken_ofEnabledUser_setsAuthentication() throws Exception {
        withBearer(jwtService.generateToken(USER_ID, user(true)));
        when(users.loadUserByUsername(USER_NAME)).thenReturn(user(true));

        run();

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals(USER_NAME, auth.getName());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT")));
        verify(chain).doFilter(request, response);
    }

    @Test
    void validToken_ofDisabledUser_doesNotAuthenticate() throws Exception {
        withBearer(jwtService.generateToken(USER_ID, user(false)));
        when(users.loadUserByUsername(USER_NAME)).thenReturn(user(false));

        run();

        assertNotAuthenticated();
        verify(chain).doFilter(request, response);
    }

    @Test
    void expiredToken_doesNotAuthenticate_butChainContinues() throws Exception {
        withBearer(newService(-1_000L).generateToken(USER_ID, user(true)));

        run();

        assertNotAuthenticated();
        verify(chain).doFilter(request, response);
        verifyNoInteractions(users);
    }

    @Test
    void tokenSignedWithAnotherKey_doesNotAuthenticate() throws Exception {
        String forged = Jwts.builder()
                .subject(String.valueOf(USER_ID))
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor("another-secret-key-at-least-32-bytes-long".getBytes(StandardCharsets.UTF_8)))
                .compact();
        withBearer(forged);

        run();

        assertNotAuthenticated();
        verify(chain).doFilter(request, response);
        verifyNoInteractions(users);
    }

    @Test
    void malformedBearerToken_doesNotAuthenticate() throws Exception {
        withBearer("not-a-jwt");

        run();

        assertNotAuthenticated();
        verify(chain).doFilter(request, response);
    }

    @Test
    void tokenOfDeletedUser_doesNotAuthenticate() throws Exception {
        withBearer(jwtService.generateToken(USER_ID, user(true)));
        when(users.loadUserByUsername(USER_NAME)).thenThrow(new UsernameNotFoundException("کاربر یافت نشد"));

        run();

        assertNotAuthenticated();
        verify(chain).doFilter(request, response);
    }

    @Test
    void alreadyAuthenticatedRequest_isNotReloaded() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("99", null, List.of()));
        withBearer(jwtService.generateToken(USER_ID, user(true)));

        run();

        assertEquals("99", SecurityContextHolder.getContext().getAuthentication().getName());
        verifyNoInteractions(users);
    }
}