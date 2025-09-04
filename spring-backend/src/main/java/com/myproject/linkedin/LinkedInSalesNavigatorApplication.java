package com.myproject.linkedin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Main Spring Boot application class for LinkedIn Sales Navigator Data Management System
 * This application provides REST APIs, SOAP services, and XML-RPC functionality for
 * managing LinkedIn profiles, jobs, and leads with XML validation capabilities.
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.myproject.linkedin", "com.myproject.linkedin.controller"})
public class LinkedInSalesNavigatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(LinkedInSalesNavigatorApplication.class, args);
    }
} 