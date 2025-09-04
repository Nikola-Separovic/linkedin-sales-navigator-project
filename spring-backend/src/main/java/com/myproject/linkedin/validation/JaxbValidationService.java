package com.myproject.linkedin.validation;

import com.myproject.linkedin.model.enums.ValidationType;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for JAXB-based XML validation
 * Provides methods to validate XML content using JAXB with XSD schemas
 */
@Service
public class JaxbValidationService {

    /**
     * Validates XML content using JAXB with XSD schema
     * 
     * @param xmlContent XML content to validate
     * @param xsdSchema XSD schema content
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateWithJaxb(String xmlContent, String xsdSchema) {
        ValidationResult result = new ValidationResult();
        
        try {
            // Create schema from XSD
            SchemaFactory factory = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");
            Schema schema = factory.newSchema(new StreamSource(new ByteArrayInputStream(xsdSchema.getBytes())));
            
            // Create JAXB context for LinkedIn profile
            JAXBContext context = JAXBContext.newInstance(LinkedInProfile.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            // Set schema for validation during unmarshalling
            unmarshaller.setSchema(schema);
            
            // Attempt to unmarshal XML (this will validate against schema)
            Source source = new StreamSource(new ByteArrayInputStream(xmlContent.getBytes()));
            LinkedInProfile profile = (LinkedInProfile) unmarshaller.unmarshal(source);
            
            result.setValid(true);
            result.setMessage("XML validation successful with JAXB and XSD schema");
            result.addInfo("Unmarshalled profile: " + profile.getFullName());
            
        } catch (JAXBException e) {
            result.setValid(false);
            result.setMessage("JAXB validation failed: " + e.getMessage());
            result.addError("JAXB Exception: " + e.getMessage());
        } catch (SAXException e) {
            result.setValid(false);
            result.setMessage("Schema validation failed: " + e.getMessage());
            result.addError("SAX Exception: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * Validates XML content based on validation type
     * 
     * @param xmlContent XML content to validate
     * @param schemaContent Schema content (XSD)
     * @param validationType Type of validation to perform
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateXml(String xmlContent, String schemaContent, ValidationType validationType) {
        if (validationType == ValidationType.XSD) {
            return validateWithJaxb(xmlContent, schemaContent);
        } else {
            ValidationResult result = new ValidationResult();
            result.setValid(false);
            result.setMessage("JAXB validation only supports XSD schemas");
            result.addError("Unsupported validation type: " + validationType);
            return result;
        }
    }

    /**
     * Inner class to hold validation results
     */
    public static class ValidationResult {
        private boolean valid;
        private String message;
        private List<String> errors = new ArrayList<>();
        private List<String> info = new ArrayList<>();

        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public List<String> getErrors() {
            return errors;
        }

        public void addError(String error) {
            this.errors.add(error);
        }

        public List<String> getInfo() {
            return info;
        }

        public void addInfo(String info) {
            this.info.add(info);
        }
    }

    /**
     * JAXB-annotated class for LinkedIn profile
     */
    @jakarta.xml.bind.annotation.XmlRootElement(name = "linkedinProfile")
    public static class LinkedInProfile {
        private String fullName;
        private String headline;
        private String company;
        private String location;
        private String profileUrl;

        // Getters and setters
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        
        public String getHeadline() { return headline; }
        public void setHeadline(String headline) { this.headline = headline; }
        
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public String getProfileUrl() { return profileUrl; }
        public void setProfileUrl(String profileUrl) { this.profileUrl = profileUrl; }
    }
}
