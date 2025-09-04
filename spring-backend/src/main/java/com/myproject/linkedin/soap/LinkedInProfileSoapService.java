package com.myproject.linkedin.soap;

import com.myproject.linkedin.model.LinkedInProfile;
import com.myproject.linkedin.service.LinkedInProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.util.List;

/**
 * SOAP service endpoint for LinkedIn Profile operations
 * Provides XPath-based filtering capabilities for profile data
 */
@Endpoint
public class LinkedInProfileSoapService {

    private static final String NAMESPACE_URI = "http://myproject.com/linkedin/soap";

    @Autowired
    private LinkedInProfileService profileService;

    /**
     * SOAP endpoint to search profiles using XPath expressions
     * Generates XML from database data and filters using XPath
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "searchProfilesRequest")
    @ResponsePayload
    public SearchProfilesResponse searchProfiles(@RequestPayload SearchProfilesRequest request) {
        SearchProfilesResponse response = new SearchProfilesResponse();
        
        try {
            // Get all profiles from database
            List<LinkedInProfile> allProfiles = profileService.getAllProfiles();
            
            // Generate XML from profiles
            String xmlContent = generateProfilesXml(allProfiles);
            
            // Apply XPath filtering
            List<LinkedInProfile> filteredProfiles = filterProfilesWithXPath(xmlContent, request.getSearchTerm());
            
            response.setProfiles(filteredProfiles);
            response.setMessage("Found " + filteredProfiles.size() + " profiles matching search term: " + request.getSearchTerm());
            
        } catch (Exception e) {
            response.setMessage("Error during profile search: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * Generates XML content from a list of profiles
     */
    private String generateProfilesXml(List<LinkedInProfile> profiles) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<profiles>\n");
        
        for (LinkedInProfile profile : profiles) {
            xml.append("  <profile>\n");
            xml.append("    <id>").append(profile.getId()).append("</id>\n");
            xml.append("    <fullName>").append(escapeXml(profile.getFullName())).append("</fullName>\n");
            xml.append("    <headline>").append(escapeXml(profile.getHeadline())).append("</headline>\n");
            xml.append("    <company>").append(escapeXml(profile.getCompany())).append("</company>\n");
            xml.append("    <location>").append(escapeXml(profile.getLocation())).append("</location>\n");
            xml.append("    <industry>").append(escapeXml(profile.getIndustry())).append("</industry>\n");
            xml.append("    <profileUrl>").append(escapeXml(profile.getProfileUrl())).append("</profileUrl>\n");
            xml.append("  </profile>\n");
        }
        
        xml.append("</profiles>");
        return xml.toString();
    }

    /**
     * Filters profiles using XPath expressions
     */
    private List<LinkedInProfile> filterProfilesWithXPath(String xmlContent, String searchTerm) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        
        org.w3c.dom.Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes()));
        
        XPathFactory xPathFactory = XPathFactory.newInstance();
        XPath xPath = xPathFactory.newXPath();
        
        // XPath expression to find profiles containing the search term
        String xpathExpression = "//profile[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '" + 
                               searchTerm.toLowerCase() + "')]";
        
        org.w3c.dom.NodeList nodes = (org.w3c.dom.NodeList) xPath.evaluate(xpathExpression, document, XPathConstants.NODESET);
        
        // Convert filtered XML nodes back to profile objects
        return convertXmlNodesToProfiles(nodes);
    }

    /**
     * Converts XML nodes back to profile objects
     */
    private List<LinkedInProfile> convertXmlNodesToProfiles(org.w3c.dom.NodeList nodes) {
        List<LinkedInProfile> profiles = new java.util.ArrayList<>();
        
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element element = (org.w3c.dom.Element) node;
                
                // Extract profile data from XML elements
                String fullName = getElementText(element, "fullName");
                String headline = getElementText(element, "headline");
                String company = getElementText(element, "company");
                String location = getElementText(element, "location");
                String industry = getElementText(element, "industry");
                String profileUrl = getElementText(element, "profileUrl");
                
                // Create profile object (without ID and other fields for simplicity)
                LinkedInProfile profile = new LinkedInProfile(fullName, headline, company, location, 
                                                           industry, profileUrl, "", null);
                profiles.add(profile);
            }
        }
        
        return profiles;
    }

    /**
     * Helper method to get text content of an XML element
     */
    private String getElementText(org.w3c.dom.Element parent, String tagName) {
        org.w3c.dom.NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return "";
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

    /**
     * SOAP request class
     */
    public static class SearchProfilesRequest {
        private String searchTerm;

        public String getSearchTerm() { return searchTerm; }
        public void setSearchTerm(String searchTerm) { this.searchTerm = searchTerm; }
    }

    /**
     * SOAP response class
     */
    public static class SearchProfilesResponse {
        private List<LinkedInProfile> profiles;
        private String message;

        public List<LinkedInProfile> getProfiles() { return profiles; }
        public void setProfiles(List<LinkedInProfile> profiles) { this.profiles = profiles; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
} 