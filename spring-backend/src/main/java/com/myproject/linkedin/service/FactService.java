package com.myproject.linkedin.service;

import com.myproject.linkedin.model.Fact;
import com.myproject.linkedin.model.enums.ValidationType;
import com.myproject.linkedin.repository.FactRepository;
import com.myproject.linkedin.validation.XmlValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

/**
 * Service class for Fact business logic
 * Handles CRUD operations and external API integration
 */
@Service
public class FactService {
    
    private static final Logger logger = LoggerFactory.getLogger(FactService.class);
    
    @Autowired
    private FactRepository factRepository;
    
    @Autowired
    private XmlValidationService xmlValidationService;
    
    @Value("${rapidapi.host:linkedin-sales-navigator-no-cookies-required.p.rapidapi.com}")
    private String rapidApiHost;
    
    @Value("${rapidapi.key:}")
    private String rapidApiKey;
    
    @Value("${rapidapi.uselessfacts.endpoint:/uselessfacts}")
    private String uselessfactsEndpoint;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    /**
     * Get all facts
     */
    public List<Fact> getAllFacts() {
        return factRepository.findAll();
    }
    
    /**
     * Get fact by ID
     */
    public Optional<Fact> getFactById(Long id) {
        return factRepository.findById(id);
    }
    
    /**
     * Create a new fact
     */
    public Fact createFact(Fact fact) {
        return factRepository.save(fact);
    }
    
    /**
     * Update an existing fact
     */
    public Optional<Fact> updateFact(Long id, Fact factDetails) {
        return factRepository.findById(id)
                .map(existingFact -> {
                    existingFact.setText(factDetails.getText());
                    existingFact.setSource(factDetails.getSource());
                    existingFact.setSourceUrl(factDetails.getSourceUrl());
                    existingFact.setLanguage(factDetails.getLanguage());
                    existingFact.setPermalink(factDetails.getPermalink());
                    existingFact.setXmlContent(factDetails.getXmlContent());
                    existingFact.setValidatorType(factDetails.getValidatorType());
                    return factRepository.save(existingFact);
                });
    }
    
    /**
     * Delete a fact
     */
    public boolean deleteFact(Long id) {
        if (factRepository.existsById(id)) {
            factRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    /**
     * Search facts by text
     */
    public List<Fact> searchFacts(String searchTerm) {
        return factRepository.searchByText(searchTerm);
    }
    
    /**
     * Fetches a random fact from the external Uselessfacts API
     * Falls back to a mock fact if the API is unavailable
     */
    public Fact getRandomFactFromApi() {
        // Check if we have a valid API key
        if (rapidApiKey == null || rapidApiKey.trim().isEmpty()) {
            logger.warn("RapidAPI key is missing, returning mock fact");
            return createMockFact();
        }
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-RapidAPI-Key", rapidApiKey);
            headers.set("X-RapidAPI-Host", rapidApiHost);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            String url = "https://" + rapidApiHost + uselessfactsEndpoint;
            
            ResponseEntity<UselessfactsResponse> response = restTemplate.exchange(
                url, 
                HttpMethod.GET, 
                entity, 
                UselessfactsResponse.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                UselessfactsResponse apiResponse = response.getBody();
                
                // Check if fact already exists
                Optional<Fact> existingFact = factRepository.findByExternalId(apiResponse.getId());
                if (existingFact.isPresent()) {
                    logger.info("Fact already exists in database: {}", apiResponse.getId());
                    return existingFact.get();
                }
                
                // Create new fact
                Fact newFact = Fact.builder()
                    .externalId(apiResponse.getId())
                    .text(apiResponse.getText())
                    .source(apiResponse.getSource())
                    .sourceUrl(apiResponse.getSourceUrl())
                    .language(apiResponse.getLanguage())
                    .permalink(apiResponse.getPermalink())
                    .xmlContent(convertToXml(apiResponse))
                    .validatorType(ValidationType.XSD) // Default to XSD validation
                    .build();
                
                return factRepository.save(newFact);
            }
            
        } catch (Exception e) {
            logger.error("Error fetching random fact from API: {}", e.getMessage(), e);
        }
        
        // Fallback to mock fact if API fails
        logger.info("Falling back to mock fact due to API failure");
        return createMockFact();
    }
    
    /**
     * Creates a mock fact for testing when external API is unavailable
     */
    private Fact createMockFact() {
        String mockId = "mock_" + System.currentTimeMillis();
        String mockText = "This is a mock fact for testing purposes. The external Uselessfacts API is currently unavailable.";
        String mockSource = "mock-source";
        String mockLanguage = "en";
        
        // Check if mock fact already exists
        Optional<Fact> existingMockFact = factRepository.findByExternalId(mockId);
        if (existingMockFact.isPresent()) {
            return existingMockFact.get();
        }
        
        Fact mockFact = Fact.builder()
            .externalId(mockId)
            .text(mockText)
            .source(mockSource)
            .sourceUrl("")
            .language(mockLanguage)
            .permalink("")
            .xmlContent(convertToXml(new UselessfactsResponse(mockId, mockText, mockSource, "", mockLanguage, "")))
            .validatorType(ValidationType.XSD)
            .build();
        
        return factRepository.save(mockFact);
    }
    
    /**
     * Convert API response to XML format
     */
    private String convertToXml(UselessfactsResponse response) {
        return String.format("""
            <?xml version="1.0" encoding="UTF-8"?>
            <fact>
                <id>%s</id>
                <text>%s</text>
                <source>%s</source>
                <sourceUrl>%s</sourceUrl>
                <language>%s</language>
                <permalink>%s</permalink>
            </fact>
            """, 
            response.getId(),
            escapeXml(response.getText()),
            escapeXml(response.getSource()),
            escapeXml(response.getSourceUrl()),
            response.getLanguage(),
            escapeXml(response.getPermalink())
        );
    }
    
    /**
     * Escape XML special characters
     */
    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&apos;");
    }
    
    /**
     * Validate fact XML content
     */
    public XmlValidationService.ValidationResult validateFactXml(String xmlContent, String schema, ValidationType validationType) {
        return xmlValidationService.validateXml(xmlContent, schema, validationType);
    }
    
    /**
     * Inner class for Uselessfacts API response mapping
     */
    public static class UselessfactsResponse {
        private String id;
        private String text;
        private String source;
        private String sourceUrl;
        private String language;
        private String permalink;
        
        // Getters and setters
        public UselessfactsResponse(String id, String text, String source, String sourceUrl, String language, String permalink) {
            this.id = id;
            this.text = text;
            this.source = source;
            this.sourceUrl = sourceUrl;
            this.language = language;
            this.permalink = permalink;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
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
    }
}
