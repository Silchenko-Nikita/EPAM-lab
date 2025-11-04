package com.epam.controller;

import com.epam.exception.GlobalExceptionHandler;
import com.epam.module.dto.ChangeLoginRequest;
import com.epam.monitoring.metrics.CustomMetrics;
import com.epam.security.auth.RevokedTokenService;
import com.epam.security.jwt.JwtService;
import com.epam.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

import java.util.Date;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private RevokedTokenService revoked;

    @Mock
    private JwtService jwtService;

    @Mock
    private CustomMetrics metrics;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_success_returnsToken() throws Exception {
        String username = "john";
        String password = "secret";
        Authentication auth = new UsernamePasswordAuthenticationToken(username, null);

        when(authManager.authenticate(any(Authentication.class))).thenReturn(auth);
        when(jwtService.createToken(eq(username), eq(Map.of()))).thenReturn("jwt-token");

        mockMvc.perform(get("/api/v1/auth")
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.details.data.token").value("jwt-token"));

        verify(metrics).incrementLoginCounter();
        verify(metrics).recordCustomTimer(anyLong());
        verify(authManager).authenticate(argThat(a ->
                a instanceof UsernamePasswordAuthenticationToken t
                        && username.equals(t.getName())
                        && password.equals(t.getCredentials())));
        verify(jwtService).createToken(username, Map.of());
    }

    @Test
    void login_locked_returns401() throws Exception {
        when(authManager.authenticate(any(Authentication.class)))
                .thenThrow(new LockedException("locked"));

        mockMvc.perform(get("/api/v1/auth")
                        .param("username", "u")
                        .param("password", "p"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Account is locked"));

        verify(metrics).incrementLoginCounter();
    }

    @Test
    void login_badCredentials_returns401() throws Exception {
        when(authManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("bad"));

        mockMvc.perform(get("/api/v1/auth")
                        .param("username", "u")
                        .param("password", "p"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void changePassword_success_returns200() throws Exception {
        ChangeLoginRequest req = new ChangeLoginRequest();
        req.setUsername("John.Doe");
        req.setOldPassword("oldpass123");
        req.setNewPassword("newpass123");

        when(userService.updatePassword(any(ChangeLoginRequest.class))).thenReturn(true);

        mockMvc.perform(put("/api/v1/auth/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Password updated"));
    }

    @Test
    void changePassword_wrongCredentials_returns400() throws Exception {
        ChangeLoginRequest req = new ChangeLoginRequest();
        req.setUsername("John.Doe");
        req.setOldPassword("oldpass123");
        req.setNewPassword("newpass123");
        when(userService.updatePassword(any(ChangeLoginRequest.class))).thenReturn(false);

        mockMvc.perform(put("/api/v1/auth/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Wrong credentials"));
    }

    @Test
    void logout_withBearer_revokes_andReturns200() throws Exception {
        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        Claims claims = mock(Claims.class);
        when(jws.getBody()).thenReturn(claims);
        when(claims.getId()).thenReturn("jti-123");
        when(claims.getExpiration()).thenReturn(new Date(System.currentTimeMillis() + 3600_000));
        when(jwtService.parse("abc.def.ghi")).thenReturn(jws);

        mockMvc.perform(get("/api/v1/auth/logout")
                        .header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Successfully logged out"));

        verify(jwtService).parse("abc.def.ghi");
        verify(revoked).revoke(eq("jti-123"), anyLong());
    }

    @Test
    void logout_withoutBearer_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/auth/logout"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Missing required request header"));

        verifyNoInteractions(jwtService, revoked);
    }

    @Test
    void logout_malformedBearer_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/auth/logout").header("Authorization", "BLABLA abc.def.ghi"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("No valid Authorization header"));

        verifyNoInteractions(jwtService, revoked);
    }
}
