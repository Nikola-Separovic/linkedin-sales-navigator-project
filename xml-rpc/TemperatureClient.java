import org.apache.xmlrpc.client.XmlRpcClient;
import org.apache.xmlrpc.client.XmlRpcClientConfigImpl;
import org.apache.xmlrpc.client.XmlRpcCommonsTransportFactory;

import java.net.URL;
import java.util.List;
import java.util.Map;

/**
 * XML-RPC Client for Temperature Service
 * Demonstrates how to call the XML-RPC temperature service
 */
public class TemperatureClient {

    private static final String SERVER_URL = "http://localhost:8081";
    private static final String HANDLER_NAME = "TemperatureService";

    private XmlRpcClient client;

    public TemperatureClient() {
        try {
            // Configure XML-RPC client
            XmlRpcClientConfigImpl config = new XmlRpcClientConfigImpl();
            config.setServerURL(new URL(SERVER_URL));
            config.setEnabledForExtensions(true);
            config.setConnectionTimeout(60 * 1000);
            config.setReplyTimeout(60 * 1000);

            // Create client with Commons HTTP transport
            client = new XmlRpcClient();
            client.setTransportFactory(new XmlRpcCommonsTransportFactory(client));
            client.setConfig(config);

        } catch (Exception e) {
            System.err.println("Error initializing XML-RPC client: " + e.getMessage());
        }
    }

    /**
     * Get temperature for a specific city
     */
    public List<Map<String, Object>> getTemperatureByCity(String cityName) {
        try {
            Object[] params = new Object[]{cityName};
            Object result = client.execute(HANDLER_NAME + ".getTemperatureByCity", params);
            
            if (result instanceof List) {
                return (List<Map<String, Object>>) result;
            } else {
                System.err.println("Unexpected result type: " + result.getClass().getName());
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("Error calling getTemperatureByCity: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get all available temperatures
     */
    public List<Map<String, Object>> getAllTemperatures() {
        try {
            Object result = client.execute(HANDLER_NAME + ".getAllTemperatures", new Object[]{});
            
            if (result instanceof List) {
                return (List<Map<String, Object>>) result;
            } else {
                System.err.println("Unexpected result type: " + result.getClass().getName());
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("Error calling getAllTemperatures: " + e.getMessage());
            return null;
        }
    }

    /**
     * Main method to demonstrate usage
     */
    public static void main(String[] args) {
        TemperatureClient client = new TemperatureClient();
        
        System.out.println("=== LinkedIn Sales Navigator Temperature Service Client ===\n");
        
        // Get temperature for Zagreb
        System.out.println("Getting temperature for Zagreb:");
        List<Map<String, Object>> zagrebTemp = client.getTemperatureByCity("Zagreb");
        if (zagrebTemp != null) {
            for (Map<String, Object> temp : zagrebTemp) {
                System.out.println("City: " + temp.get("cityName"));
                System.out.println("Temperature: " + temp.get("temperature") + " " + temp.get("unit"));
                System.out.println("Description: " + temp.get("description"));
                System.out.println("Timestamp: " + temp.get("timestamp"));
                System.out.println();
            }
        }
        
        // Get all temperatures
        System.out.println("Getting all available temperatures:");
        List<Map<String, Object>> allTemps = client.getAllTemperatures();
        if (allTemps != null) {
            System.out.println("Found " + allTemps.size() + " cities:");
            for (Map<String, Object> temp : allTemps) {
                System.out.println("- " + temp.get("cityName") + ": " + 
                                 temp.get("temperature") + " " + temp.get("unit"));
            }
        }
        
        // Search for cities containing "Split"
        System.out.println("\nSearching for cities containing 'Split':");
        List<Map<String, Object>> splitTemps = client.getTemperatureByCity("Split");
        if (splitTemps != null) {
            for (Map<String, Object> temp : splitTemps) {
                System.out.println("City: " + temp.get("cityName"));
                System.out.println("Temperature: " + temp.get("temperature") + " " + temp.get("unit"));
                System.out.println();
            }
        }
    }
} 