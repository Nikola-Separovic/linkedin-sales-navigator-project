package com.myproject.linkedin.controller;

import com.myproject.linkedin.validation.XmlValidationService;
import com.myproject.linkedin.validation.JaxbValidationService;
import com.myproject.linkedin.validation.RelaxNgValidationService;
import com.myproject.linkedin.model.enums.ValidationType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * General Validation Controller for XML validation endpoints
 * Provides endpoints for XSD, RNG, and JAXB validation
 */
@RestController
@RequestMapping("/api/v1/validation")
@CrossOrigin(origins = "*")
public class ValidationController {

    @Autowired
    private XmlValidationService xmlValidationService;

    @Autowired
    private JaxbValidationService jaxbValidationService;

    @Autowired
    private RelaxNgValidationService relaxNgValidationService;

    /**
     * POST endpoint for XSD validation
     */
    @PostMapping("/xsd")
    public ResponseEntity<?> validateXmlWithXsd(@RequestBody String xmlContent) {
        try {
            // Provide a default XSD schema for LinkedIn profile validation
            String defaultXsdSchema = """
                <?xml version="1.0" encoding="UTF-8"?>
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                    <xs:element name="linkedinProfile">
                        <xs:complexType>
                            <xs:sequence>
                                <xs:element name="fullName" type="xs:string"/>
                                <xs:element name="headline" type="xs:string"/>
                                <xs:element name="company" type="xs:string"/>
                                <xs:element name="location" type="xs:string"/>
                                <xs:element name="profileUrl" type="xs:anyURI"/>
                            </xs:sequence>
                        </xs:complexType>
                    </xs:element>
                </xs:schema>
                """;
            
            XmlValidationService.ValidationResult validationResult = 
                xmlValidationService.validateXml(xmlContent, defaultXsdSchema, ValidationType.XSD);
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", validationResult.isValid());
            response.put("message", validationResult.getMessage());
            response.put("errors", validationResult.getErrors());
            response.put("validationType", "XSD");
            
            if (validationResult.isValid()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("message", "Validation failed: " + e.getMessage());
            errorResponse.put("validationType", "XSD");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * POST endpoint for RNG validation
     */
    @PostMapping("/rng")
    public ResponseEntity<?> validateXmlWithRng(@RequestBody String xmlContent) {
        try {
            // Provide a default RelaxNG schema for LinkedIn profile validation
            String defaultRngSchema = """
                element linkedinProfile {
                  element fullName { text },
                  element headline { text },
                  element company { text },
                  element location { text },
                  element profileUrl { text },
                  element industry { text }?
                }
                """;
            
            RelaxNgValidationService.ValidationResult validationResult = 
                relaxNgValidationService.validateXml(xmlContent, defaultRngSchema, RelaxNgValidationService.ValidationType.RNG);
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", validationResult.isValid());
            response.put("message", validationResult.getMessage());
            response.put("errors", validationResult.getErrors());
            response.put("validationType", "RNG");
            
            if (validationResult.isValid()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("message", "Validation failed: " + e.getMessage());
            errorResponse.put("validationType", "RNG");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * POST endpoint for JAXB validation
     */
    @PostMapping("/jaxb")
    public ResponseEntity<?> validateXmlWithJaxb(@RequestBody String xmlContent) {
        try {
            // Provide a default XSD schema for LinkedIn profile validation
            String defaultXsdSchema = """
                <?xml version="1.0" encoding="UTF-8"?>
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                    <xs:element name="linkedinProfile">
                        <xs:complexType>
                            <xs:sequence>
                                <xs:element name="fullName" type="xs:string"/>
                                <xs:element name="headline" type="xs:string"/>
                                <xs:element name="company" type="xs:string"/>
                                <xs:element name="location" type="xs:string"/>
                                <xs:element name="profileUrl" type="xs:anyURI"/>
                            </xs:sequence>
                        </xs:complexType>
                    </xs:element>
                </xs:schema>
                """;
            
            JaxbValidationService.ValidationResult validationResult = 
                jaxbValidationService.validateXml(xmlContent, defaultXsdSchema, ValidationType.XSD);
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", validationResult.isValid());
            response.put("message", validationResult.getMessage());
            response.put("errors", validationResult.getErrors());
            response.put("info", validationResult.getInfo());
            response.put("validationType", "JAXB");
            
            if (validationResult.isValid()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("message", "Validation failed: " + e.getMessage());
            errorResponse.put("validationType", "JAXB");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * GET endpoint for WSDL
     */
    @GetMapping("/wsdl")
    public ResponseEntity<String> getWSDL() {
        try {
            String wsdlContent = """
                <?xml version="1.0" encoding="UTF-8"?>
                <wsdl:definitions xmlns:wsdl="http://schemas.xmlsoap.org/wsdl/"
                                  xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/"
                                                                     xmlns:tns="http://myproject.com/linkedin/soap"
                                   targetNamespace="http://myproject.com/linkedin/soap">

                    <wsdl:types>
                        <xsd:schema xmlns:xsd="http://www.w3.org/2001/XMLSchema"
                                     targetNamespace="http://myproject.com/linkedin/soap">
                            <xsd:element name="SearchProfilesRequest">
                                <xsd:complexType>
                                    <xsd:sequence>
                                        <xsd:element name="searchTerm" type="xsd:string"/>
                                    </xsd:sequence>
                                </xsd:complexType>
                            </xsd:element>
                            <xsd:element name="SearchProfilesResponse">
                                <xsd:complexType>
                                    <xsd:sequence>
                                        <xsd:element name="serviceType" type="xsd:string"/>
                                        <xsd:element name="resultCount" type="xsd:integer"/>
                                        <xsd:element name="searchTerm" type="xsd:string"/>
                                        <xsd:element name="xmlGenerated" type="xsd:string"/>
                                        <xsd:element name="results" type="tns:ProfileResultsType"/>
                                        <xsd:element name="timestamp" type="xsd:long"/>
                                    </xsd:sequence>
                                </xsd:complexType>
                            </xsd:element>
                        </xsd:schema>
                    </wsdl:types>

                    <wsdl:message name="SearchInput">
                        <wsdl:part name="body" element="tns:SearchProfilesRequest"/>
                    </wsdl:message>
                    
                    <wsdl:message name="SearchOutput">
                        <wsdl:part name="body" element="tns:SearchProfilesResponse"/>
                    </wsdl:message>

                    <wsdl:portType name="LinkedInProfileSearch">
                        <wsdl:operation name="searchProfiles">
                            <wsdl:input message="tns:SearchInput"/>
                            <wsdl:output message="tns:SearchOutput"/>
                        </wsdl:operation>
                    </wsdl:portType>

                    <wsdl:binding name="LinkedInProfileSearchBinding" type="tns:LinkedInProfileSearch">
                        <soap:binding style="document" transport="http://schemas.xmlsoap.org/soap/http"/>
                        <wsdl:operation name="searchProfiles">
                            <soap:operation soapAction="searchProfiles"/>
                            <wsdl:input><soap:body use="literal"/></wsdl:input>
                            <wsdl:output><soap:body use="literal"/></wsdl:output>
                        </wsdl:operation>
                    </wsdl:binding>

                    <wsdl:service name="LinkedInProfileSearchService">
                        <wsdl:port name="LinkedInProfileSearchPort" binding="tns:LinkedInProfileSearchBinding">
                            <soap:address location="http://localhost:8080/ws"/>
                        </wsdl:port>
                    </wsdl:service>
                </wsdl:definitions>
                """;
            
            return ResponseEntity.ok()
                .header("Content-Type", "application/xml")
                .body(wsdlContent);
                
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Error generating WSDL: " + e.getMessage());
        }
    }
}
