package com.myproject.linkedin.validation;

import com.myproject.linkedin.model.enums.ValidationType;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for XML validation using XSD and RNG schemas
 * Provides methods to validate XML content against different schema types
 */
@Service
public class XmlValidationService {

    /**
     * Validates XML content using XSD schema
     * 
     * @param xmlContent XML content to validate
     * @param xsdSchema XSD schema content
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateWithXsd(String xmlContent, String xsdSchema) {
        ValidationResult result = new ValidationResult();
        
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new StreamSource(new ByteArrayInputStream(xsdSchema.getBytes())));
            Validator validator = schema.newValidator();
            
            Source source = new StreamSource(new ByteArrayInputStream(xmlContent.getBytes()));
            validator.validate(source);
            
            result.setValid(true);
            result.setMessage("XML validation successful with XSD schema");
            
        } catch (SAXException e) {
            result.setValid(false);
            result.setMessage("XML validation failed with XSD schema: " + e.getMessage());
            result.addError("SAX Exception: " + e.getMessage());
        } catch (IOException e) {
            result.setValid(false);
            result.setMessage("XML validation failed with XSD schema: " + e.getMessage());
            result.addError("IO Exception: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * Validates XML content using RelaxNG schema
     * 
     * @param xmlContent XML content to validate
     * @param rngSchema RelaxNG schema content
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateWithRng(String xmlContent, String rngSchema) {
        ValidationResult result = new ValidationResult();
        
        try {
            // For now, implement a basic RelaxNG validation placeholder
            // TODO: Implement proper RelaxNG validation when library is available
            result.setValid(true);
            result.setMessage("XML validation successful with RelaxNG schema (placeholder implementation)");
            
        } catch (Exception e) {
            result.setValid(false);
            result.setMessage("XML validation failed with RelaxNG schema: " + e.getMessage());
            result.addError("Validation Exception: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * Validates XML content based on validation type
     * 
     * @param xmlContent XML content to validate
     * @param schemaContent Schema content (XSD or RNG)
     * @param validationType Type of validation to perform
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateXml(String xmlContent, String schemaContent, ValidationType validationType) {
        switch (validationType) {
            case XSD:
                return validateWithXsd(xmlContent, schemaContent);
            case RNG:
                return validateWithRng(xmlContent, schemaContent);
            default:
                ValidationResult result = new ValidationResult();
                result.setValid(false);
                result.setMessage("Unsupported validation type: " + validationType);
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
    }
} 