package com.epam.security.jwt;

import com.epam.security.auth.RevokedTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import jakarta.servlet.FilterChain;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {
    @Mock
    JwtService jwtService;

    @Mock
    UserDetailsService userDetailsService;

    @Mock
    RevokedTokenService revoked;

    @Mock
    FilterChain chain;

    @Mock
    Jws<Claims> jws;

    @Mock
    Claims claims;

    private Jws<Claims> mockJws(String jti, String subject) {
        when(jws.getBody()).thenReturn(claims);
        when(claims.getId()).thenReturn(jti);
        return jws;
    }

    @AfterEach
    void clean() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_setsAuthentication_whenTokenValidAndNotRevoked() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userDetailsService, revoked);
        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();

        String token = "aaa.bbb.ccc";
        req.addHeader("Authorization", "Bearer " + token);

        var jws = mockJws("jti-123", "Alice");
        when(claims.getSubject()).thenReturn("Alice");
        when(jwtService.parse(token)).thenReturn(jws);
        when(revoked.isRevoked("jti-123")).thenReturn(false);

        var userDetails = new User("Alice", "x", List.of());
        when(userDetailsService.loadUserByUsername("Alice")).thenReturn(userDetails);

        filter.doFilter(req, res, chain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth, "Authentication must be set");
        assertEquals(userDetails, auth.getPrincipal());
        assertNull(auth.getCredentials());
        assertTrue(auth.getAuthorities().isEmpty());
        assertNotNull(auth.getDetails());

        verify(jwtService).parse(token);
        verify(revoked).isRevoked("jti-123");
        verify(userDetailsService).loadUserByUsername("Alice");
        verify(chain, times(1)).doFilter(req, res);
    }

    @Test
    void doFilter_doesNotAuthenticate_whenTokenRevoked() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userDetailsService, revoked);
        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();
        String token = "revoked.token";
        req.addHeader("Authorization", "Bearer " + token);

        var jws = mockJws("jti-revoked", "Bob");
        when(jwtService.parse(token)).thenReturn(jws);
        when(revoked.isRevoked("jti-revoked")).thenReturn(true);

        filter.doFilter(req, res, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(chain).doFilter(req, res);
    }

    @Test
    void doFilter_doesNothing_whenNoAuthorizationHeader() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userDetailsService, revoked);
        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilter(req, res, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, revoked, userDetailsService);
        verify(chain).doFilter(req, res);
    }

    @Test
    void doFilter_doesNothing_whenHeaderWithoutBearerPrefix() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userDetailsService, revoked);
        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();

        req.addHeader("Authorization", "Token abc");

        filter.doFilter(req, res, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, revoked, userDetailsService);
        verify(chain).doFilter(req, res);
    }

    @Test
    void doFilter_doesNothing_whenParseThrows() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userDetailsService, revoked);
        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();

        String token = "bad.token";
        req.addHeader("Authorization", "Bearer " + token);
        when(jwtService.parse(token)).thenThrow(new JwtException("invalid"));

        filter.doFilter(req, res, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(revoked, never()).isRevoked(anyString());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(chain).doFilter(req, res);
    }
}
