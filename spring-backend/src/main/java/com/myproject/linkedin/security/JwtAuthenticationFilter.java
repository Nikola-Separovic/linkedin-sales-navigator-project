package com.myproject.linkedin.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;

/**
 * JWT Authentication Filter for securing REST endpoints
 * Validates JWT tokens and sets authentication context
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    @Value("${jwt.secret}")
    private String secretKeyString;
    
    @Value("${jwt.expiration}")
    private long expirationTime;
    
    @Value("${jwt.refresh-expiration}")
    private long refreshExpirationTime;

    private final UserDetailsService userDetailsService;
    private SecretKey secretKey;

    public JwtAuthenticationFilter(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Initialize secret key if not already done
        if (secretKey == null) {
            initializeSecretKey();
        }
        
        // Skip JWT processing for public endpoints
        String requestURI = request.getRequestURI();
        if (requestURI.startsWith("/api/health") || 
            requestURI.startsWith("/api/auth/") ||
            requestURI.startsWith("/api/v1/facts/random") ||
            requestURI.startsWith("/api/v1/validation/") ||
            requestURI.startsWith("/api/v1/xmlrpc/") ||
            requestURI.startsWith("/api/v1/soap/")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            try {
                if (validateToken(token)) {
                    String username = extractUsername(token);
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    
                    UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                // Token validation failed, continue without authentication
                logger.warn("JWT token validation failed: " + e.getMessage());
            }
        }
        
        filterChain.doFilter(request, response);
    }

    /**
     * Initialize the secret key from configuration
     */
    private void initializeSecretKey() {
        try {
            // Ensure the secret key is at least 64 characters (512 bits) for HS512
            if (secretKeyString.length() < 64) {
                // Pad the secret key to ensure it's long enough for HS512
                StringBuilder paddedSecret = new StringBuilder(secretKeyString);
                while (paddedSecret.length() < 64) {
                    paddedSecret.append(secretKeyString);
                }
                secretKeyString = paddedSecret.substring(0, 64);
            }
            
            this.secretKey = Keys.hmacShaKeyFor(secretKeyString.getBytes());
            logger.info("JWT secret key initialized successfully with length: {}", secretKeyString.length());
        } catch (Exception e) {
            logger.error("Failed to initialize JWT secret key: {}", e.getMessage());
            throw new RuntimeException("JWT secret key initialization failed", e);
        }
    }

    /**
     * Generates a JWT access token
     */
    public String generateAccessToken(String username) {
        return generateToken(username, expirationTime);
    }

    /**
     * Generates a JWT refresh token
     */
    public String generateRefreshToken(String username) {
        return generateToken(username, refreshExpirationTime);
    }

    /**
     * Generates a JWT token with specified expiration time
     */
    private String generateToken(String username, long expirationTime) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationTime);
        
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Validates a JWT token
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Extracts username from JWT token
     */
    public String extractUsername(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
        
        return claims.getSubject();
    }

    /**
     * Extracts expiration date from JWT token
     */
    public Date extractExpiration(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
        
        return claims.getExpiration();
    }

    /**
     * Checks if token is expired
     */
    public boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        return expiration.before(new Date());
    }
} 