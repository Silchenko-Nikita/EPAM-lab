package com.epam.controller;

import com.epam.module.dto.*;
import com.epam.monitoring.metrics.CustomMetrics;
import com.epam.security.auth.RevokedTokenService;
import com.epam.security.jwt.JwtService;
import com.epam.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authManager;
    private final RevokedTokenService revoked;
    private final JwtService jwtService;
    private final CustomMetrics metrics;
    private final UserService userService;

    @GetMapping("")
    @Operation(
            summary = "Login as trainee or trainer",
            description = "Verifies user's (trainee or trainer) credentials on the given data",
            security = {}
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
    })
    public ResponseEntity<ApiResponse> login(@RequestParam String username,
                                             @RequestParam String password) {
        long start = System.nanoTime();
        metrics.incrementLoginCounter();

        Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        String token = jwtService.createToken(authentication.getName(), Map.of());

        metrics.recordCustomTimer(System.nanoTime() - start);
        return ResponseEntity.ok(ApiResponse.of(200, "Login successful", Map.of("token", token)));
    }

    @PutMapping("/password")
    @Operation(
            summary = "Change user password",
            description = "Changes user's (trainee or trainer) password on the given data"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
    })
    public ResponseEntity<ApiResponse> changeLogin(@Valid @RequestBody ChangeLoginRequest changeLoginRequest) {
        if (userService.updatePassword(changeLoginRequest)) {
            return ResponseEntity.ok(ApiResponse.empty(200, "Password updated"));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.empty(400, "Wrong credentials"));
    }

    @GetMapping("/logout")
    @Operation(
            summary = "Logout",
            description = "Logout"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logout successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ApiResponse> logout(@RequestHeader("Authorization") String auth) {
        if (auth != null && auth.startsWith("Bearer ")) {
            var token = auth.substring(7);
            var jws = jwtService.parse(token);
            String jti = jws.getBody().getId();
            long exp = jws.getBody().getExpiration().getTime();
            revoked.revoke(jti, exp);

            return ResponseEntity.ok(ApiResponse.empty(200, "Successfully logged out"));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.empty(400, "No valid Authorization header"));
    }
}
