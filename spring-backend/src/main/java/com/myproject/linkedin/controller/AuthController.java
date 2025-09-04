package com.myproject.linkedin.controller;

import com.myproject.linkedin.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller for JWT token management
 * Provides login and token refresh endpoints
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * POST endpoint for user authentication
     * Returns JWT access and refresh tokens
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(), 
                    loginRequest.getPassword()
                )
            );

            if (authentication.isAuthenticated()) {
                // Generate tokens
                String accessToken = jwtAuthenticationFilter.generateAccessToken(loginRequest.getUsername());
                String refreshToken = jwtAuthenticationFilter.generateRefreshToken(loginRequest.getUsername());

                // Return tokens
                Map<String, Object> response = new HashMap<>();
                response.put("accessToken", accessToken);
                response.put("refreshToken", refreshToken);
                response.put("tokenType", "Bearer");
                response.put("expiresIn", 86400000); // 24 hours
                response.put("message", "Authentication successful");

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid credentials"));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Authentication failed: " + e.getMessage()));
        }
    }

    /**
     * POST endpoint for token refresh
     * Returns new access token using refresh token
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest refreshRequest) {
        try {
            // Validate refresh token
            if (jwtAuthenticationFilter.validateToken(refreshRequest.getRefreshToken())) {
                String username = jwtAuthenticationFilter.extractUsername(refreshRequest.getRefreshToken());
                
                // Generate new access token
                String newAccessToken = jwtAuthenticationFilter.generateAccessToken(username);

                Map<String, Object> response = new HashMap<>();
                response.put("accessToken", newAccessToken);
                response.put("tokenType", "Bearer");
                response.put("expiresIn", 86400000); // 24 hours
                response.put("message", "Token refreshed successfully");

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid refresh token"));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Token refresh failed: " + e.getMessage()));
        }
    }

    /**
     * GET endpoint to validate token
     * Returns token validity status
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                
                if (jwtAuthenticationFilter.validateToken(token)) {
                    String username = jwtAuthenticationFilter.extractUsername(token);
                    return ResponseEntity.ok(Map.of(
                        "valid", true,
                        "username", username,
                        "message", "Token is valid"
                    ));
                } else {
                    return ResponseEntity.ok(Map.of(
                        "valid", false,
                        "message", "Token is invalid or expired"
                    ));
                }
            } else {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Authorization header missing or invalid"));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Token validation failed: " + e.getMessage()));
        }
    }

    /**
     * Request DTO for login
     */
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    /**
     * Request DTO for token refresh
     */
    public static class RefreshTokenRequest {
        private String refreshToken;

        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    }
} 