package com.myproject.linkedin.controller;

import com.myproject.linkedin.model.Fact;
import com.myproject.linkedin.model.enums.ValidationType;
import com.myproject.linkedin.service.FactService;
import com.myproject.linkedin.validation.XmlValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Fact management
 * Provides CRUD operations and external API integration
 */
@RestController
@RequestMapping("/api/v1/facts")
@CrossOrigin(origins = "*")
public class FactController {

    @Autowired
    private FactService factService;

    @Autowired
    private XmlValidationService xmlValidationService;

    /**
     * GET endpoint to retrieve all facts
     */
    @GetMapping
    public ResponseEntity<List<Fact>> getAllFacts() {
        List<Fact> facts = factService.getAllFacts();
        return ResponseEntity.ok(facts);
    }

    /**
     * GET endpoint to retrieve a fact by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Fact> getFactById(@PathVariable Long id) {
        return factService.getFactById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST endpoint to create a new fact
     */
    @PostMapping
    public ResponseEntity<?> createFact(@RequestBody FactCreationRequest request) {
        try {
            // Create fact without validation
            Fact fact = request.toFact(ValidationType.XSD); // Default to XSD
            Fact savedFact = factService.createFact(fact);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedFact);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to create fact: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST endpoint to create a new fact with XSD validation
     */
    @PostMapping("/xsd-validation")
    public ResponseEntity<?> createFactWithXsdValidation(@RequestBody FactCreationRequest request) {
        // Validate XML with XSD
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), request.getXsdSchema(), ValidationType.XSD);
        
        if (!validationResult.isValid()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "XSD validation failed");
            errorResponse.put("details", validationResult.getMessage());
            errorResponse.put("validationErrors", validationResult.getErrors());
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        // Create fact
        Fact fact = request.toFact(ValidationType.XSD);
        Fact savedFact = factService.createFact(fact);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedFact);
    }

    /**
     * POST endpoint to create a new fact with RNG validation
     */
    @PostMapping("/rng-validation")
    public ResponseEntity<?> createFactWithRngValidation(@RequestBody FactCreationRequest request) {
        // Validate XML with RNG
        XmlValidationService.ValidationResult validationResult = 
            xmlValidationService.validateXml(request.getXmlContent(), request.getRngSchema(), ValidationType.RNG);
        
        if (!validationResult.isValid()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "RNG validation failed");
            errorResponse.put("details", validationResult.getMessage());
            errorResponse.put("validationErrors", validationResult.getErrors());
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        // Create fact
        Fact fact = request.toFact(ValidationType.RNG);
        Fact savedFact = factService.createFact(fact);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedFact);
    }

    /**
     * PUT endpoint to update an existing fact
     */
    @PutMapping("/{id}")
    public ResponseEntity<Fact> updateFact(@PathVariable Long id, @RequestBody Fact factDetails) {
        return factService.updateFact(id, factDetails)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE endpoint to delete a fact
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFact(@PathVariable Long id) {
        if (factService.deleteFact(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET endpoint to search facts
     */
    @GetMapping("/search")
    public ResponseEntity<List<Fact>> searchFacts(@RequestParam String query) {
        List<Fact> facts = factService.searchFacts(query);
        return ResponseEntity.ok(facts);
    }

    /**
     * GET endpoint to fetch a random fact from external API
     */
    @GetMapping("/random")
    public ResponseEntity<?> getRandomFact() {
        try {
            Fact randomFact = factService.getRandomFactFromApi();
            if (randomFact != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Random fact fetched successfully");
                response.put("fact", randomFact);
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Failed to fetch random fact from external API");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error fetching random fact: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Inner class for fact creation requests
     */
    public static class FactCreationRequest {
        private String text;
        private String source;
        private String sourceUrl;
        private String language;
        private String permalink;
        private String xmlContent;
        private String xsdSchema;
        private String rngSchema;

        // Getters and setters
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }

        public String getSourceUrl() { return sourceUrl; }
        public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }

        public String getPermalink() { return permalink; }
        public void setPermalink(String permalink) { this.permalink = permalink; }

        public String getXmlContent() { return xmlContent; }
        public void setXmlContent(String xmlContent) { this.xmlContent = xmlContent; }

        public String getXsdSchema() { return xsdSchema; }
        public void setXsdSchema(String xsdSchema) { this.xsdSchema = xsdSchema; }

        public String getRngSchema() { return rngSchema; }
        public void setRngSchema(String rngSchema) { this.rngSchema = rngSchema; }

        /**
         * Convert request to Fact entity
         */
        public Fact toFact(ValidationType validationType) {
            return Fact.builder()
                    .text(text)
                    .source(source)
                    .sourceUrl(sourceUrl)
                    .language(language)
                    .permalink(permalink)
                    .xmlContent(xmlContent)
                    .validatorType(validationType)
                    .build();
        }
    }
}
