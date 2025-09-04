package com.myproject.linkedin.controller;

import org.springframework.web.bind.annotation.*;

/**
 * Health Check Controller
 * Provides simple health check endpoint for testing
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthController {

    /**
     * GET endpoint for health check
     * Returns simple status message
     */
    @GetMapping("/health")
    public String health() {
        return "LinkedIn Sales Navigator Backend is running!";
    }
} 