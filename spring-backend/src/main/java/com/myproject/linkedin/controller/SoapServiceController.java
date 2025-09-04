package com.myproject.linkedin.controller;

import com.myproject.linkedin.model.LinkedInProfile;
import com.myproject.linkedin.repository.LinkedInProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SOAP Service Controller for searching facts using XPath
 * Generates XML from database and applies XPath filtering
 */
@RestController
@RequestMapping("/api/v1/soap")
@CrossOrigin(origins = "*")
public class SoapServiceController {

    @Autowired
    private LinkedInProfileRepository linkedInProfileRepository;

    /**
     * POST endpoint for SOAP-style search using XPath
     */
    @PostMapping("/search")
    public ResponseEntity<?> searchSoapService(@RequestBody Map<String, String> request) {
        try {
            String searchTerm = request.get("searchTerm");
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Search term is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Generate XML from LinkedIn profiles database
            String profilesXml = generateProfilesXml();
            
            // Apply XPath search
            List<LinkedInProfile> searchResults = searchProfilesWithXPath(profilesXml, searchTerm);
            
            Map<String, Object> response = new HashMap<>();
            response.put("serviceType", "SOAP");
            response.put("searchTerm", searchTerm);
            response.put("xmlGenerated", profilesXml);
            response.put("results", searchResults);
            response.put("resultCount", searchResults.size());
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "SOAP search failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Generates XML from LinkedIn profiles database
     */
    private String generateProfilesXml() throws Exception {
        List<LinkedInProfile> profiles = linkedInProfileRepository.findAll();
        
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<linkedinProfiles>\n");
        
        for (LinkedInProfile profile : profiles) {
            xmlBuilder.append("  <profile>\n");
            xmlBuilder.append("    <id>").append(profile.getId()).append("</id>\n");
            xmlBuilder.append("    <fullName>").append(escapeXml(profile.getFullName())).append("</fullName>\n");
            xmlBuilder.append("    <headline>").append(escapeXml(profile.getHeadline())).append("</headline>\n");
            xmlBuilder.append("    <company>").append(escapeXml(profile.getCompany())).append("</company>\n");
            xmlBuilder.append("    <location>").append(escapeXml(profile.getLocation())).append("</location>\n");
            xmlBuilder.append("    <industry>").append(escapeXml(profile.getIndustry())).append("</industry>\n");
            xmlBuilder.append("  </profile>\n");
        }
        
        xmlBuilder.append("</linkedinProfiles>");
        return xmlBuilder.toString();
    }

    /**
     * Searches LinkedIn profiles using XPath expressions
     */
    private List<LinkedInProfile> searchProfilesWithXPath(String xmlContent, String searchTerm) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes()));
        
        XPathFactory xPathFactory = XPathFactory.newInstance();
        XPath xpath = xPathFactory.newXPath();
        
        // XPath expression to find profiles containing the search term
        String xpathExpression = String.format(
            "//profile[contains(translate(fullName, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s') or " +
            "contains(translate(headline, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s') or " +
            "contains(translate(company, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s')]",
            searchTerm.toLowerCase(), searchTerm.toLowerCase(), searchTerm.toLowerCase()
        );
        
        NodeList nodes = (NodeList) xpath.evaluate(xpathExpression, document, XPathConstants.NODESET);
        
        List<LinkedInProfile> results = new java.util.ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element profileElement = (Element) nodes.item(i);
            String profileId = profileElement.getElementsByTagName("id").item(0).getTextContent();
            
            // Find the corresponding LinkedInProfile entity
            linkedInProfileRepository.findById(Long.parseLong(profileId)).ifPresent(results::add);
        }
        
        return results;
    }

    /**
     * Escapes XML special characters
     */
    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&apos;");
    }
}
