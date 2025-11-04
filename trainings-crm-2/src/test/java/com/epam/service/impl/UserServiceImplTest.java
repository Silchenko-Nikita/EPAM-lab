package com.epam.service.impl;

import com.epam.module.dto.ChangeLoginRequest;
import com.epam.module.entity.User;
import com.epam.storage.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private ChangeLoginRequest changeLoginRequest;

    @BeforeEach
    void setUp() {
        changeLoginRequest = new ChangeLoginRequest();
        changeLoginRequest.setUsername("John.Doe");
        changeLoginRequest.setOldPassword("oldPass123");
        changeLoginRequest.setNewPassword("newPass456");
    }

    @Test
    void updatePassword_success_returnsTrue_andSavesEncoded() {
        User user = new User();
        user.setUsername("John.Doe");
        user.setPassword("hashedOld1");

        when(userRepository.findByUsername("John.Doe")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass123", "hashedOld1")).thenReturn(true);
        when(passwordEncoder.encode("newPass456")).thenReturn("hashedNew1");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        boolean result = userService.updatePassword(changeLoginRequest);

        assertTrue(result);
        assertEquals("hashedNew1", user.getPassword());

        verify(userRepository).findByUsername("John.Doe");
        verify(passwordEncoder).matches("oldPass123", "hashedOld1");
        verify(passwordEncoder).encode("newPass456");
        verify(userRepository).save(user);
        verifyNoMoreInteractions(userRepository, passwordEncoder);
    }

    @Test
    void updatePassword_wrongOld_returnsFalse_andDoesNotSave() {
        User user = new User();
        user.setUsername("John.Doe");
        user.setPassword("hashedOld1");

        when(userRepository.findByUsername("John.Doe")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass123", "hashedOld1")).thenReturn(false);

        boolean result = userService.updatePassword(changeLoginRequest);

        assertFalse(result);
        assertEquals("hashedOld1", user.getPassword());
        verify(userRepository).findByUsername("John.Doe");
        verify(passwordEncoder).matches("oldPass123", "hashedOld1");
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updatePassword_userNotFound_throwsEntityNotFoundException() {
        when(userRepository.findByUsername("John.Doe")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.updatePassword(changeLoginRequest));

        verify(userRepository).findByUsername("John.Doe");
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(passwordEncoder);
    }
}
