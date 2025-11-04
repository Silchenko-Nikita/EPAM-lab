package com.epam.security.auth;

import com.epam.module.entity.User;
import com.epam.storage.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JpaUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void loadUserByUsername_found_returnsUserDetails() {
        String username = "John.Doe";
        String passwordHash = "$2a$10$hash";
        User entity = new User();
        entity.setUsername(username);
        entity.setPassword(passwordHash);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(entity));
        JpaUserDetailsService service = new JpaUserDetailsService(userRepository);

        UserDetails ud = service.loadUserByUsername(username);

        assertNotNull(ud);
        assertEquals(username, ud.getUsername());
        assertEquals(passwordHash, ud.getPassword());
        assertTrue(ud.getAuthorities().isEmpty());
        assertTrue(ud.isAccountNonExpired());
        assertTrue(ud.isAccountNonLocked());
        assertTrue(ud.isCredentialsNonExpired());
        assertTrue(ud.isEnabled());

        verify(userRepository).findByUsername(username);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void loadUserByUsername_notFound_throwsEntityNotFound() {
        String username = "missing";
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        JpaUserDetailsService service = new JpaUserDetailsService(userRepository);

        assertThrows(EntityNotFoundException.class, () -> service.loadUserByUsername(username));

        verify(userRepository).findByUsername(username);
        verifyNoMoreInteractions(userRepository);
    }
}
