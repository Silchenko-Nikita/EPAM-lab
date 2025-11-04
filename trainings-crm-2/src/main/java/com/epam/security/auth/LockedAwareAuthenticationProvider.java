package com.epam.security.auth;

import com.epam.security.bruteforce.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LockedAwareAuthenticationProvider implements AuthenticationProvider {
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService attempts;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String rawPassword = authentication.getCredentials().toString();

        if (attempts.isLocked(username)) {
            throw new LockedException("Account is temporarily locked due to failed login attempts. Try again later.");
        }

        UserDetails user = userDetailsService.loadUserByUsername(username);
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            attempts.onFailure(username);
            throw new BadCredentialsException("Invalid username or password");
        }

        attempts.onSuccess(username);
        return new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword(), user.getAuthorities());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
