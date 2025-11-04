package com.epam.security.auth;

import com.epam.security.bruteforce.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.RememberMeAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LockedAwareAuthenticationProviderTest {
    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LoginAttemptService attempts;

    private LockedAwareAuthenticationProvider provider;

    @BeforeEach
    void setUp() {
        provider = new LockedAwareAuthenticationProvider(userDetailsService, passwordEncoder, attempts);
    }

    @Test
    void authenticate_whenLocked_throwsLockedException_andSkipsUserLoad() {
        String username = "Alice";
        var auth = new UsernamePasswordAuthenticationToken(username, "secret");

        when(attempts.isLocked(username)).thenReturn(true);

        LockedException ex = assertThrows(LockedException.class, () -> provider.authenticate(auth));
        assertTrue(ex.getMessage().toLowerCase().contains("locked"));

        verify(attempts).isLocked(username);
        verifyNoInteractions(userDetailsService, passwordEncoder);
        verify(attempts, never()).onFailure(anyString());
        verify(attempts, never()).onSuccess(anyString());
    }

    @Test
    void authenticate_whenBadPassword_callsOnFailure_andThrowsBadCredentials() {
        String username = "Bob";
        String raw = "wrong";
        String stored = "{bcrypt}....";
        var auth = new UsernamePasswordAuthenticationToken(username, raw);

        UserDetails user = new User(username, stored, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        when(attempts.isLocked(username)).thenReturn(false);
        when(userDetailsService.loadUserByUsername(username)).thenReturn(user);
        when(passwordEncoder.matches(raw, stored)).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(auth));

        verify(attempts).isLocked(username);
        verify(userDetailsService).loadUserByUsername(username);
        verify(passwordEncoder).matches(raw, stored);
        verify(attempts).onFailure(username);
        verify(attempts, never()).onSuccess(anyString());
    }

    @Test
    void authenticate_whenOk_callsOnSuccess_andReturnsAuthenticatedToken() {
        String username = "Carol";
        String raw = "pass123";
        String stored = "$2a$10$hash";
        var auth = new UsernamePasswordAuthenticationToken(username, raw);

        var authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        UserDetails user = new User(username, stored, authorities);

        when(attempts.isLocked(username)).thenReturn(false);
        when(userDetailsService.loadUserByUsername(username)).thenReturn(user);
        when(passwordEncoder.matches(raw, stored)).thenReturn(true);

        var result = (UsernamePasswordAuthenticationToken) provider.authenticate(auth);

        assertNotNull(result);
        assertTrue(result.isAuthenticated());
        assertEquals(username, result.getPrincipal());
        assertEquals(stored, result.getCredentials());
        assertIterableEquals(authorities, result.getAuthorities());

        verify(attempts).onSuccess(username);
        verify(attempts, never()).onFailure(anyString());
    }

    @Test
    void supports_onlyUsernamePasswordAuthenticationToken() {
        assertTrue(provider.supports(UsernamePasswordAuthenticationToken.class));
        assertFalse(provider.supports(RememberMeAuthenticationToken.class));
        assertFalse(provider.supports(Object.class));
    }
}
