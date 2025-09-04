package com.myproject.linkedin.controller;

import com.myproject.linkedin.model.LinkedInLead;
import com.myproject.linkedin.model.enums.ValidationType;
import com.myproject.linkedin.service.LinkedInLeadService;
import com.myproject.linkedin.validation.XmlValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for LinkedIn Lead management
 * Provides endpoints for CRUD operations and XML validation
 */
@RestController
@RequestMapping("/api/v1/leads")
@CrossOrigin(origins = "*")
public class LinkedInLeadController {

    @Autowired
    private LinkedInLeadService leadService;

    @Autowired
    private XmlValidationService xmlValidationService;

    /**
     * GET endpoint to retrieve all leads
     */
    @GetMapping
    public ResponseEntity<List<LinkedInLead>> getAllLeads() {
        List<LinkedInLead> leads = leadService.getAllLeads();
        return ResponseEntity.ok(leads);
    }

    /**
     * GET endpoint to retrieve a lead by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<LinkedInLead> getLeadById(@PathVariable Long id) {
        LinkedInLead lead = leadService.getLeadById(id);
        if (lead != null) {
            return ResponseEntity.ok(lead);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * POST endpoint to create a new lead with XSD validation
     */
    @PostMapping("/xsd-validation")
    public ResponseEntity<?> createLeadWithXsdValidation(@RequestBody LeadCreationRequest request) {
        // Validate XML with XSD
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), request.getXsdSchema(), ValidationType.XSD);
        
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse(validationResult.getMessage(), validationResult.getErrors()));
        }
        
        // Create lead
        LinkedInLead lead = leadService.createLead(request.toLead(ValidationType.XSD));
        return ResponseEntity.status(HttpStatus.CREATED).body(lead);
    }

    /**
     * POST endpoint to create a new lead with RNG validation
     */
    @PostMapping("/rng-validation")
    public ResponseEntity<?> createLeadWithRngValidation(@RequestBody LeadCreationRequest request) {
        // Validate XML with RNG
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), request.getRngSchema(), ValidationType.RNG);
        
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse(validationResult.getMessage(), validationResult.getErrors()));
        }
        
        // Create lead
        LinkedInLead lead = leadService.createLead(request.toLead(ValidationType.RNG));
        return ResponseEntity.status(HttpStatus.CREATED).body(lead);
    }

    /**
     * PUT endpoint to update an existing lead
     */
    @PutMapping("/{id}")
    public ResponseEntity<LinkedInLead> updateLead(@PathVariable Long id, @RequestBody LinkedInLead lead) {
        lead.setId(id);
        LinkedInLead updatedLead = leadService.updateLead(lead);
        if (updatedLead != null) {
            return ResponseEntity.ok(updatedLead);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * DELETE endpoint to delete a lead
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLead(@PathVariable Long id) {
        boolean deleted = leadService.deleteLead(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET endpoint to search leads by criteria
     */
    @GetMapping("/search")
    public ResponseEntity<List<LinkedInLead>> searchLeads(
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String status) {
        
        List<LinkedInLead> leads = leadService.searchLeads(company, location, industry, status);
        return ResponseEntity.ok(leads);
    }

    /**
     * GET endpoint to find leads by lead score range
     */
    @GetMapping("/score-range")
    public ResponseEntity<List<LinkedInLead>> getLeadsByScoreRange(
            @RequestParam Integer minScore,
            @RequestParam Integer maxScore) {
        
        List<LinkedInLead> leads = leadService.findByLeadScoreRange(minScore, maxScore);
        return ResponseEntity.ok(leads);
    }

    /**
     * Request DTO for lead creation
     */
    public static class LeadCreationRequest {
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String company;
        private String jobTitle;
        private String industry;
        private String location;
        private Integer leadScore;
        private String status;
        private String xmlContent;
        private String xsdSchema;
        private String rngSchema;

        // Getters and setters
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        
        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        
        public String getIndustry() { return industry; }
        public void setIndustry(String industry) { this.industry = industry; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public Integer getLeadScore() { return leadScore; }
        public void setLeadScore(Integer leadScore) { this.leadScore = leadScore; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getXmlContent() { return xmlContent; }
        public void setXmlContent(String xmlContent) { this.xmlContent = xmlContent; }
        
        public String getXsdSchema() { return xsdSchema; }
        public void setXsdSchema(String xsdSchema) { this.xsdSchema = xsdSchema; }
        
        public String getRngSchema() { return rngSchema; }
        public void setRngSchema(String rngSchema) { this.rngSchema = rngSchema; }

        public LinkedInLead toLead(ValidationType validationType) {
            return new LinkedInLead(firstName, lastName, email, phone, company, jobTitle, 
                                  industry, location, leadScore, status, xmlContent, validationType);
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