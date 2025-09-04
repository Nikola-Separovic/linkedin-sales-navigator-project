package com.myproject.linkedin.validation;

import com.thaiopensource.relaxng.jaxp.CompactSyntaxSchemaFactory;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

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
 * Service for RelaxNG-based XML validation
 * Provides methods to validate XML content using RelaxNG schemas
 */
@Service
public class RelaxNgValidationService {

    /**
     * Validates XML content using RelaxNG schema
     * 
     * @param xmlContent XML content to validate
     * @param rngSchema RelaxNG schema content
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateWithRelaxNg(String xmlContent, String rngSchema) {
        ValidationResult result = new ValidationResult();
        
        try {
            // Create RelaxNG schema factory
            SchemaFactory factory = new CompactSyntaxSchemaFactory();
            
            // Create schema from RelaxNG content
            Schema schema = factory.newSchema(new StreamSource(new ByteArrayInputStream(rngSchema.getBytes())));
            
            // Create validator
            Validator validator = schema.newValidator();
            
            // Create XML source
            Source source = new StreamSource(new ByteArrayInputStream(xmlContent.getBytes()));
            
            // Perform validation
            validator.validate(source);
            
            result.setValid(true);
            result.setMessage("XML validation successful with RelaxNG schema");
            
        } catch (SAXException e) {
            result.setValid(false);
            result.setMessage("RelaxNG validation failed: " + e.getMessage());
            result.addError("SAX Exception: " + e.getMessage());
        } catch (IOException e) {
            result.setValid(false);
            result.setMessage("IO error during RelaxNG validation: " + e.getMessage());
            result.addError("IO Exception: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * Validates XML content based on validation type
     * 
     * @param xmlContent XML content to validate
     * @param schemaContent Schema content (RelaxNG)
     * @param validationType Type of validation to perform
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateXml(String xmlContent, String schemaContent, ValidationType validationType) {
        if (validationType == ValidationType.RNG) {
            return validateWithRelaxNg(xmlContent, schemaContent);
        } else {
            ValidationResult result = new ValidationResult();
            result.setValid(false);
            result.setMessage("RelaxNG validation only supports RNG schemas");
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
     * Validation type enum
     */
    public enum ValidationType {
        XSD, RNG, JAXB
    }
}
