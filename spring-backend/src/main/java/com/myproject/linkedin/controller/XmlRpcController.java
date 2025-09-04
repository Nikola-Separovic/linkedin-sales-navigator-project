package com.myproject.linkedin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * XML-RPC Controller for temperature service
 * Integrates with DHMZ weather service to get real temperature data
 */
@RestController
@RequestMapping("/api/v1/xmlrpc")
@CrossOrigin(origins = "*")
public class XmlRpcController {

    @Autowired
    private RestTemplate restTemplate;

    /**
     * GET endpoint for temperature service
     * Integrates with DHMZ weather service
     */
    @GetMapping("/temperature")
    public ResponseEntity<?> getTemperature(@RequestParam String city) {
        try {
            // Fetch real weather data from DHMZ
            String dhmzUrl = "https://vrijeme.hr/hrvatska_n.xml";
            String weatherXml = restTemplate.getForObject(dhmzUrl, String.class);
            
            if (weatherXml == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Failed to fetch weather data from DHMZ");
                return ResponseEntity.internalServerError().body(errorResponse);
            }
            
            // Parse XML and find matching cities
            List<Map<String, Object>> matchingCities = parseWeatherXml(weatherXml, city);
            
            Map<String, Object> response = new HashMap<>();
            response.put("serviceType", "XML-RPC");
            response.put("city", city);
            response.put("matchingCities", matchingCities);
            response.put("resultCount", matchingCities.size());
            response.put("timestamp", System.currentTimeMillis());
            
            if (matchingCities.isEmpty()) {
                response.put("message", "No cities found matching: " + city);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Temperature service failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Parses DHMZ weather XML and finds cities matching the search term
     */
    private List<Map<String, Object>> parseWeatherXml(String weatherXml, String searchCity) throws Exception {
        List<Map<String, Object>> matchingCities = new ArrayList<>();
        
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(weatherXml.getBytes()));
        
        // Parse DHMZ XML structure
        NodeList cityNodes = document.getElementsByTagName("Grad");
        
        for (int i = 0; i < cityNodes.getLength(); i++) {
            Element cityElement = (Element) cityNodes.item(i);
            
            String cityName = getElementText(cityElement, "GradIme");
            String temperature = getElementText(cityElement, "Temp");
            String humidity = getElementText(cityElement, "Vlaga");
            String description = getElementText(cityElement, "Vrijeme");
            
            // Check if city name contains the search term (case-insensitive)
            if (cityName != null && cityName.toLowerCase().contains(searchCity.toLowerCase())) {
                Map<String, Object> cityData = new HashMap<>();
                cityData.put("cityName", cityName);
                cityData.put("temperature", temperature + "°C");
                cityData.put("humidity", humidity + "%");
                cityData.put("description", description);
                
                matchingCities.add(cityData);
            }
        }
        
        return matchingCities;
    }

    /**
     * Helper method to get text content from XML element
     */
    private String getElementText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return "";
    }
}
