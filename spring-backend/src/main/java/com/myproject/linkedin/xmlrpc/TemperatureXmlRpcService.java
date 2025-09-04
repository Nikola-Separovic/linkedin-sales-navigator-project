package com.myproject.linkedin.xmlrpc;

import org.apache.xmlrpc.server.PropertyHandlerMapping;
import org.apache.xmlrpc.server.XmlRpcServer;
import org.apache.xmlrpc.server.XmlRpcServerConfigImpl;
import org.apache.xmlrpc.webserver.WebServer;
import org.springframework.stereotype.Service;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * XML-RPC service for temperature data from DHMZ (Croatian Meteorological and Hydrological Service)
 * Provides methods to retrieve current temperature by city name
 */
@Service
public class TemperatureXmlRpcService {

    private static final String DHMZ_URL = "https://vrijeme.hr/hrvatska_n.xml";
    private WebServer webServer;

    /**
     * Starts the XML-RPC server
     */
    public void startServer() {
        try {
            webServer = new WebServer(8081);
            XmlRpcServer xmlRpcServer = webServer.getXmlRpcServer();
            
            PropertyHandlerMapping phm = new PropertyHandlerMapping();
            phm.addHandler("TemperatureService", this.getClass());
            
            xmlRpcServer.setHandlerMapping(phm);
            
            XmlRpcServerConfigImpl serverConfig = (XmlRpcServerConfigImpl) xmlRpcServer.getConfig();
            serverConfig.setEnabledForExtensions(true);
            serverConfig.setContentLengthOptional(false);
            
            webServer.start();
            System.out.println("XML-RPC Temperature Server started on port 8081");
            
        } catch (Exception e) {
            System.err.println("Error starting XML-RPC server: " + e.getMessage());
        }
    }

    /**
     * Stops the XML-RPC server
     */
    public void stopServer() {
        if (webServer != null) {
            webServer.shutdown();
            System.out.println("XML-RPC Temperature Server stopped");
        }
    }

    /**
     * XML-RPC method to get temperature by city name
     * 
     * @param cityName Name of the city (can be partial)
     * @return List of temperature data for matching cities
     */
    public List<Map<String, Object>> getTemperatureByCity(String cityName) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try {
            // Fetch temperature data from DHMZ
            List<CityTemperature> temperatures = fetchTemperatureData();
            
            // Filter cities by name (case-insensitive partial match)
            String searchTerm = cityName.toLowerCase();
            for (CityTemperature temp : temperatures) {
                if (temp.getCityName().toLowerCase().contains(searchTerm)) {
                    Map<String, Object> cityData = new HashMap<>();
                    cityData.put("cityName", temp.getCityName());
                    cityData.put("temperature", temp.getTemperature());
                    cityData.put("unit", temp.getUnit());
                    cityData.put("description", temp.getDescription());
                    cityData.put("timestamp", temp.getTimestamp());
                    
                    results.add(cityData);
                }
            }
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve temperature data: " + e.getMessage());
            results.add(error);
        }
        
        return results;
    }

    /**
     * XML-RPC method to get all available cities and temperatures
     * 
     * @return List of all city temperature data
     */
    public List<Map<String, Object>> getAllTemperatures() {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try {
            List<CityTemperature> temperatures = fetchTemperatureData();
            
            for (CityTemperature temp : temperatures) {
                Map<String, Object> cityData = new HashMap<>();
                cityData.put("cityName", temp.getCityName());
                cityData.put("temperature", temp.getTemperature());
                cityData.put("unit", temp.getUnit());
                cityData.put("description", temp.getDescription());
                cityData.put("timestamp", temp.getTimestamp());
                
                results.add(cityData);
            }
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve temperature data: " + e.getMessage());
            results.add(error);
        }
        
        return results;
    }

    /**
     * Fetches temperature data from DHMZ XML feed
     */
    private List<CityTemperature> fetchTemperatureData() throws Exception {
        List<CityTemperature> temperatures = new ArrayList<>();
        
        URL url = new URL(DHMZ_URL);
        try (InputStream inputStream = url.openStream()) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            org.w3c.dom.Document document = builder.parse(inputStream);
            
            // Parse XML structure (adjust based on actual DHMZ XML format)
            org.w3c.dom.NodeList cityNodes = document.getElementsByTagName("city");
            
            for (int i = 0; i < cityNodes.getLength(); i++) {
                org.w3c.dom.Element cityElement = (org.w3c.dom.Element) cityNodes.item(i);
                
                String cityName = getElementText(cityElement, "name");
                String temperature = getElementText(cityElement, "temperature");
                String description = getElementText(cityElement, "description");
                
                if (cityName != null && !cityName.trim().isEmpty()) {
                    CityTemperature cityTemp = new CityTemperature();
                    cityTemp.setCityName(cityName.trim());
                    cityTemp.setTemperature(temperature != null ? temperature.trim() : "N/A");
                    cityTemp.setUnit("°C");
                    cityTemp.setDescription(description != null ? description.trim() : "");
                    cityTemp.setTimestamp(java.time.LocalDateTime.now().toString());
                    
                    temperatures.add(cityTemp);
                }
            }
        }
        
        return temperatures;
    }

    /**
     * Helper method to get text content of an XML element
     */
    private String getElementText(org.w3c.dom.Element parent, String tagName) {
        org.w3c.dom.NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return null;
    }

    /**
     * Inner class to hold city temperature data
     */
    private static class CityTemperature {
        private String cityName;
        private String temperature;
        private String unit;
        private String description;
        private String timestamp;

        // Getters and setters
        public String getCityName() { return cityName; }
        public void setCityName(String cityName) { this.cityName = cityName; }
        
        public String getTemperature() { return temperature; }
        public void setTemperature(String temperature) { this.temperature = temperature; }
        
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    }
} 