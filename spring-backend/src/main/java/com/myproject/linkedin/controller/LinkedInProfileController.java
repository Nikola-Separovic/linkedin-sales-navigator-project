package com.myproject.linkedin.controller;

import com.myproject.linkedin.model.LinkedInProfile;
import com.myproject.linkedin.model.enums.ValidationType;
import com.myproject.linkedin.service.LinkedInProfileService;
import com.myproject.linkedin.validation.XmlValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for LinkedIn Profile management
 * Provides endpoints for CRUD operations and XML validation
 */
@RestController
@RequestMapping("/api/v1/profiles")
@CrossOrigin(origins = "*")
public class LinkedInProfileController {

    @Autowired
    private LinkedInProfileService profileService;

    @Autowired
    private XmlValidationService xmlValidationService;

    /**
     * GET endpoint to retrieve all profiles
     */
    @GetMapping
    public ResponseEntity<List<LinkedInProfile>> getAllProfiles() {
        List<LinkedInProfile> profiles = profileService.getAllProfiles();
        return ResponseEntity.ok(profiles);
    }

    /**
     * GET endpoint to retrieve a profile by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<LinkedInProfile> getProfileById(@PathVariable Long id) {
        LinkedInProfile profile = profileService.getProfileById(id);
        if (profile != null) {
            return ResponseEntity.ok(profile);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * POST endpoint to create a new profile (simple creation without validation)
     */
    @PostMapping
    public ResponseEntity<?> createProfile(@RequestBody ProfileCreationRequest request) {
        try {
            LinkedInProfile profile = profileService.createProfile(request.toProfile(ValidationType.XSD));
            return ResponseEntity.status(HttpStatus.CREATED).body(profile);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to create profile: " + e.getMessage());
        }
    }

    /**
     * POST endpoint to create a new profile with XSD validation
     */
    @PostMapping("/xsd-validation")
    public ResponseEntity<?> createProfileWithXsdValidation(@RequestBody ProfileCreationRequest request) {
        // Provide default XSD schema if none provided
        String xsdSchema = request.getXsdSchema();
        if (xsdSchema == null || xsdSchema.trim().isEmpty()) {
            xsdSchema = """
                <?xml version="1.0" encoding="UTF-8"?>
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                    <xs:element name="linkedinProfile">
                        <xs:complexType>
                            <xs:sequence>
                                <xs:element name="fullName" type="xs:string"/>
                                <xs:element name="headline" type="xs:string"/>
                                <xs:element name="company" type="xs:string"/>
                                <xs:element name="location" type="xs:string"/>
                                <xs:element name="industry" type="xs:string" minOccurs="0"/>
                                <xs:element name="profileUrl" type="xs:anyURI"/>
                            </xs:sequence>
                        </xs:complexType>
                    </xs:element>
                </xs:schema>
                """;
        }
        
        // Validate XML with XSD
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), xsdSchema, ValidationType.XSD);
        
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse(validationResult.getMessage(), validationResult.getErrors()));
        }
        
        // Create profile
        LinkedInProfile profile = profileService.createProfile(request.toProfile(ValidationType.XSD));
        return ResponseEntity.status(HttpStatus.CREATED).body(profile);
    }

    /**
     * POST endpoint to create a new profile with RNG validation
     */
    @PostMapping("/rng-validation")
    public ResponseEntity<?> createProfileWithRngValidation(@RequestBody ProfileCreationRequest request) {
        // Provide default RNG schema if none provided
        String rngSchema = request.getRngSchema();
        if (rngSchema == null || rngSchema.trim().isEmpty()) {
            rngSchema = """
                <?xml version="1.0" encoding="UTF-8"?>
                <grammar xmlns="http://relaxng.org/ns/structure/1.0" datatypeLibrary="http://www.w3.org/2001/XMLSchema-datatypes">
                    <start>
                        <element name="linkedinProfile">
                            <element name="fullName">
                                <text/>
                            </element>
                            <element name="headline">
                                <text/>
                            </element>
                            <element name="company">
                                <text/>
                            </element>
                            <element name="location">
                                <text/>
                            </element>
                            <optional>
                                <element name="industry">
                                    <text/>
                                </element>
                            </optional>
                            <element name="profileUrl">
                                <text/>
                            </element>
                        </element>
                    </start>
                </grammar>
                """;
        }
        
        // Validate XML with RNG
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), rngSchema, ValidationType.RNG);
        
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse(validationResult.getMessage(), validationResult.getErrors()));
        }
        
        // Create profile
        LinkedInProfile profile = profileService.createProfile(request.toProfile(ValidationType.RNG));
        return ResponseEntity.status(HttpStatus.CREATED).body(profile);
    }

    /**
     * PUT endpoint to update an existing profile
     */
    @PutMapping("/{id}")
    public ResponseEntity<LinkedInProfile> updateProfile(@PathVariable Long id, @RequestBody LinkedInProfile profile) {
        profile.setId(id);
        LinkedInProfile updatedProfile = profileService.updateProfile(profile);
        if (updatedProfile != null) {
            return ResponseEntity.ok(updatedProfile);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * DELETE endpoint to delete a profile
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        boolean deleted = profileService.deleteProfile(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET endpoint to search profiles by criteria
     */
    @GetMapping("/search")
    public ResponseEntity<List<LinkedInProfile>> searchProfiles(
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String industry) {
        
        List<LinkedInProfile> profiles = profileService.searchProfiles(company, location, industry);
        return ResponseEntity.ok(profiles);
    }

    /**
     * Request DTO for profile creation
     */
    public static class ProfileCreationRequest {
        private String fullName;
        private String headline;
        private String company;
        private String location;
        private String industry;
        private String profileUrl;
        private String xmlContent;
        private String xsdSchema;
        private String rngSchema;

        // Getters and setters
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        
        public String getHeadline() { return headline; }
        public void setHeadline(String headline) { this.headline = headline; }
        
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public String getIndustry() { return industry; }
        public void setIndustry(String industry) { this.industry = industry; }
        
        public String getProfileUrl() { return profileUrl; }
        public void setProfileUrl(String profileUrl) { this.profileUrl = profileUrl; }
        
        public String getXmlContent() { return xmlContent; }
        public void setXmlContent(String xmlContent) { this.xmlContent = xmlContent; }
        
        public String getXsdSchema() { return xsdSchema; }
        public void setXsdSchema(String xsdSchema) { this.xsdSchema = xsdSchema; }
        
        public String getRngSchema() { return rngSchema; }
        public void setRngSchema(String rngSchema) { this.rngSchema = rngSchema; }

        public LinkedInProfile toProfile(ValidationType validationType) {
            return new LinkedInProfile(fullName, headline, company, location, 
                                    industry, profileUrl, xmlContent, validationType);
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