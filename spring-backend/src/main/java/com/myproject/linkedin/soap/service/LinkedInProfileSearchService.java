package com.myproject.linkedin.soap.service;

import com.myproject.linkedin.model.LinkedInProfile;
import com.myproject.linkedin.repository.LinkedInProfileRepository;
import com.myproject.linkedin.soap.model.wsdl.SearchProfilesResponse;
import com.myproject.linkedin.util.XmlConversionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LinkedInProfileSearchService {

    private final LinkedInProfileRepository linkedInProfileRepository;
    private final XmlConversionUtil xmlConversionUtil;

    public SearchProfilesResponse searchProfiles(String searchTerm) {
        try {
            // Get all profiles from database
            List<LinkedInProfile> allProfiles = linkedInProfileRepository.findAll();
            
            // Convert to XML
            String xmlContent = generateProfilesXml(allProfiles);
            
            // Perform XPath search
            List<LinkedInProfile> matchingProfiles = performXPathSearch(xmlContent, searchTerm);
            
            // Convert results to response format
            SearchProfilesResponse.ProfileResultsType results = new SearchProfilesResponse.ProfileResultsType();
            results.setProfile(matchingProfiles.stream()
                .map(this::convertToProfileType)
                .collect(Collectors.toList()));
            
            SearchProfilesResponse response = new SearchProfilesResponse();
            response.setServiceType("SOAP");
            response.setResultCount(matchingProfiles.size());
            response.setSearchTerm(searchTerm);
            response.setXmlGenerated(xmlContent);
            response.setResults(results);
            response.setTimestamp(System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            throw new RuntimeException("Error searching profiles: " + e.getMessage(), e);
        }
    }

    private String generateProfilesXml(List<LinkedInProfile> profiles) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<linkedinProfiles>\n");
        
        for (LinkedInProfile profile : profiles) {
            xml.append("  <profile>\n");
            xml.append("    <id>").append(profile.getId()).append("</id>\n");
            xml.append("    <fullName>").append(profile.getFullName()).append("</fullName>\n");
            xml.append("    <headline>").append(profile.getHeadline()).append("</headline>\n");
            xml.append("    <company>").append(profile.getCompany()).append("</company>\n");
            xml.append("    <location>").append(profile.getLocation()).append("</location>\n");
            xml.append("    <industry>").append(profile.getIndustry()).append("</industry>\n");
            xml.append("  </profile>\n");
        }
        
        xml.append("</linkedinProfiles>");
        return xml.toString();
    }

    private List<LinkedInProfile> performXPathSearch(String xmlContent, String searchTerm) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes()));
        
        XPathFactory xPathFactory = XPathFactory.newInstance();
        XPath xpath = xPathFactory.newXPath();
        
        // Search in multiple fields
        String xpathExpression = String.format(
            "//profile[contains(translate(fullName, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s') or " +
            "contains(translate(headline, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s') or " +
            "contains(translate(company, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s') or " +
            "contains(translate(industry, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s')]",
            searchTerm.toLowerCase(), searchTerm.toLowerCase(), searchTerm.toLowerCase(), searchTerm.toLowerCase()
        );
        
        NodeList matchingNodes = (NodeList) xpath.evaluate(xpathExpression, document, XPathConstants.NODESET);
        
        List<LinkedInProfile> matchingProfiles = new java.util.ArrayList<>();
        for (int i = 0; i < matchingNodes.getLength(); i++) {
            Element profileElement = (Element) matchingNodes.item(i);
            Long id = Long.parseLong(getElementText(profileElement, "id"));
            String fullName = getElementText(profileElement, "fullName");
            String headline = getElementText(profileElement, "headline");
            String company = getElementText(profileElement, "company");
            String location = getElementText(profileElement, "location");
            String industry = getElementText(profileElement, "industry");
            
            LinkedInProfile profile = new LinkedInProfile();
            profile.setId(id);
            profile.setFullName(fullName);
            profile.setHeadline(headline);
            profile.setCompany(company);
            profile.setLocation(location);
            profile.setIndustry(industry);
            matchingProfiles.add(profile);
        }
        
        return matchingProfiles;
    }

    private String getElementText(Element parent, String tagName) {
        NodeList nodeList = parent.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent();
        }
        return "";
    }

    private SearchProfilesResponse.ProfileType convertToProfileType(LinkedInProfile profile) {
        SearchProfilesResponse.ProfileType profileType = new SearchProfilesResponse.ProfileType();
        profileType.setId(profile.getId());
        profileType.setFullName(profile.getFullName());
        profileType.setHeadline(profile.getHeadline());
        profileType.setCompany(profile.getCompany());
        profileType.setLocation(profile.getLocation());
        profileType.setIndustry(profile.getIndustry());
        return profileType;
    }
}
