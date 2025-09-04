package com.myproject.linkedin.controller;

import com.myproject.linkedin.model.LinkedInJob;
import com.myproject.linkedin.model.enums.ValidationType;
import com.myproject.linkedin.service.LinkedInJobService;
import com.myproject.linkedin.validation.XmlValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for LinkedIn Job management
 * Provides endpoints for CRUD operations and XML validation
 */
@RestController
@RequestMapping("/api/v1/jobs")
@CrossOrigin(origins = "*")
public class LinkedInJobController {

    @Autowired
    private LinkedInJobService jobService;

    @Autowired
    private XmlValidationService xmlValidationService;

    /**
     * GET endpoint to retrieve all jobs
     */
    @GetMapping
    public ResponseEntity<List<LinkedInJob>> getAllJobs() {
        List<LinkedInJob> jobs = jobService.getAllJobs();
        return ResponseEntity.ok(jobs);
    }

    /**
     * GET endpoint to retrieve a job by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<LinkedInJob> getJobById(@PathVariable Long id) {
        LinkedInJob job = jobService.getJobById(id);
        if (job != null) {
            return ResponseEntity.ok(job);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * POST endpoint to create a new job with XSD validation
     */
    @PostMapping("/xsd-validation")
    public ResponseEntity<?> createJobWithXsdValidation(@RequestBody JobCreationRequest request) {
        // Validate XML with XSD
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), request.getXsdSchema(), ValidationType.XSD);
        
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse(validationResult.getMessage(), validationResult.getErrors()));
        }
        
        // Create job
        LinkedInJob job = jobService.createJob(request.toJob(ValidationType.XSD));
        return ResponseEntity.status(HttpStatus.CREATED).body(job);
    }

    /**
     * POST endpoint to create a new job with RNG validation
     */
    @PostMapping("/rng-validation")
    public ResponseEntity<?> createJobWithRngValidation(@RequestBody JobCreationRequest request) {
        // Validate XML with RNG
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), request.getRngSchema(), ValidationType.RNG);
        
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse(validationResult.getMessage(), validationResult.getErrors()));
        }
        
        // Create job
        LinkedInJob job = jobService.createJob(request.toJob(ValidationType.RNG));
        return ResponseEntity.status(HttpStatus.CREATED).body(job);
    }

    /**
     * PUT endpoint to update an existing job
     */
    @PutMapping("/{id}")
    public ResponseEntity<LinkedInJob> updateJob(@PathVariable Long id, @RequestBody LinkedInJob job) {
        job.setId(id);
        LinkedInJob updatedJob = jobService.updateJob(job);
        if (updatedJob != null) {
            return ResponseEntity.ok(updatedJob);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * DELETE endpoint to delete a job
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        boolean deleted = jobService.deleteJob(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET endpoint to search jobs by criteria
     */
    @GetMapping("/search")
    public ResponseEntity<List<LinkedInJob>> searchJobs(
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String experienceLevel) {
        
        List<LinkedInJob> jobs = jobService.searchJobs(company, location, jobType, experienceLevel);
        return ResponseEntity.ok(jobs);
    }

    /**
     * Request DTO for job creation
     */
    public static class JobCreationRequest {
        private String jobTitle;
        private String company;
        private String location;
        private String jobType;
        private String experienceLevel;
        private String description;
        private String requirements;
        private String jobUrl;
        private String xmlContent;
        private String xsdSchema;
        private String rngSchema;

        // Getters and setters
        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public String getJobType() { return jobType; }
        public void setJobType(String jobType) { this.jobType = jobType; }
        
        public String getExperienceLevel() { return experienceLevel; }
        public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getRequirements() { return requirements; }
        public void setRequirements(String requirements) { this.requirements = requirements; }
        
        public String getJobUrl() { return jobUrl; }
        public void setJobUrl(String jobUrl) { this.jobUrl = jobUrl; }
        
        public String getXmlContent() { return xmlContent; }
        public void setXmlContent(String xmlContent) { this.xmlContent = xmlContent; }
        
        public String getXsdSchema() { return xsdSchema; }
        public void setXsdSchema(String xsdSchema) { this.xsdSchema = xsdSchema; }
        
        public String getRngSchema() { return rngSchema; }
        public void setRngSchema(String rngSchema) { this.rngSchema = rngSchema; }

        public LinkedInJob toJob(ValidationType validationType) {
            return new LinkedInJob(jobTitle, company, location, jobType, experienceLevel, 
                                 description, requirements, jobUrl, xmlContent, validationType);
        }
    }

    /**
     * Response DTO for validation errors
     */
    public static class ValidationErrorResponse {
        private String message;
        private List<String> errors;

        public ValidationErrorResponse(String message, List<String> errors) {
            this.message = message;
            this.errors = errors;
        }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public List<String> getErrors() { return errors; }
        public void setErrors(List<String> errors) { this.errors = errors; }
    }
} 