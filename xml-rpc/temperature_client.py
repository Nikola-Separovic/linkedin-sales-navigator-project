#!/usr/bin/env python3
"""
XML-RPC Client for Temperature Service
Demonstrates how to call the XML-RPC temperature service using Python
"""

import xmlrpc.client
import sys

class TemperatureClient:
    """Client for the XML-RPC Temperature Service"""
    
    def __init__(self, server_url="http://localhost:8081"):
        """Initialize the client with server URL"""
        self.server_url = server_url
        self.proxy = xmlrpc.client.ServerProxy(server_url)
    
    def get_temperature_by_city(self, city_name):
        """Get temperature for a specific city"""
        try:
            result = self.proxy.TemperatureService.getTemperatureByCity(city_name)
            return result
        except Exception as e:
            print(f"Error calling getTemperatureByCity: {e}")
            return None
    
    def get_all_temperatures(self):
        """Get all available temperatures"""
        try:
            result = self.proxy.TemperatureService.getAllTemperatures()
            return result
        except Exception as e:
            print(f"Error calling getAllTemperatures: {e}")
            return None
    
    def search_cities(self, search_term):
        """Search for cities containing the search term"""
        try:
            result = self.proxy.TemperatureService.getTemperatureByCity(search_term)
            return result
        except Exception as e:
            print(f"Error searching cities: {e}")
            return None

def print_temperature_data(temperature_data, title):
    """Print temperature data in a formatted way"""
    print(f"\n=== {title} ===")
    
    if not temperature_data:
        print("No data available")
        return
    
    if isinstance(temperature_data, list):
        for temp in temperature_data:
            if isinstance(temp, dict):
                print(f"City: {temp.get('cityName', 'N/A')}")
                print(f"Temperature: {temp.get('temperature', 'N/A')} {temp.get('unit', '')}")
                print(f"Description: {temp.get('description', 'N/A')}")
                print(f"Timestamp: {temp.get('timestamp', 'N/A')}")
                print("-" * 40)
            else:
                print(f"Unexpected data format: {temp}")
    else:
        print(f"Unexpected result type: {type(temperature_data)}")

def main():
    """Main function to demonstrate the client usage"""
    print("LinkedIn Sales Navigator Temperature Service Client")
    print("=" * 55)
    
    # Create client
    client = TemperatureClient()
    
    # Test getting temperature for Zagreb
    zagreb_temp = client.get_temperature_by_city("Zagreb")
    print_temperature_data(zagreb_temp, "Temperature for Zagreb")
    
    # Test getting all temperatures
    all_temps = client.get_all_temperatures()
    if all_temps and isinstance(all_temps, list):
        print(f"\nTotal cities available: {len(all_temps)}")
        print("Cities:")
        for temp in all_temps:
            if isinstance(temp, dict):
                city_name = temp.get('cityName', 'Unknown')
                temperature = temp.get('temperature', 'N/A')
                unit = temp.get('unit', '')
                print(f"  - {city_name}: {temperature} {unit}")
    
    # Test searching for cities containing "Split"
    split_temps = client.search_cities("Split")
    print_temperature_data(split_temps, "Cities containing 'Split'")
    
    # Test searching for cities containing "Dubrovnik"
    dubrovnik_temps = client.search_cities("Dubrovnik")
    print_temperature_data(dubrovnik_temps, "Cities containing 'Dubrovnik'")
    
    # Interactive mode
    print("\n" + "=" * 55)
    print("Interactive Mode - Enter city names to search (or 'quit' to exit)")
    
    while True:
        try:
            city_input = input("\nEnter city name to search: ").strip()
            
            if city_input.lower() in ['quit', 'exit', 'q']:
                print("Goodbye!")
                break
            
            if city_input:
                results = client.get_temperature_by_city(city_input)
                print_temperature_data(results, f"Search results for '{city_input}'")
            else:
                print("Please enter a city name")
                
        except KeyboardInterrupt:
            print("\n\nGoodbye!")
            break
        except Exception as e:
            print(f"Error: {e}")

if __name__ == "__main__":
    main() 