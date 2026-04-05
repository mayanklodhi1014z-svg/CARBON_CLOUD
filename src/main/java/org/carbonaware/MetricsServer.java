package org.carbonaware;

import org.cloudbus.cloudsim.datacenters.Datacenter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Simulates a metrics server that queries external real-time data
 * or simulation data to find the lowest carbon intensity datacenter.
 */
public class MetricsServer {

    private Datacenter dirtyDc; // Representing a region like "us-east"
    private Datacenter cleanDc; // Representing a region like "us-west"

    private final HttpClient client;

    public MetricsServer() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    public void setDatacenters(Datacenter dirtyDc, Datacenter cleanDc) {
        this.dirtyDc = dirtyDc;
        this.cleanDc = cleanDc;
    }

    /**
     * Determines which datacenter currently has lower carbon emissions
     * by making an HTTP call to our FastAPI Python service.
     */
    public Datacenter getGreenestDatacenter() {
        double dirtyIntensity = fetchIntensity("us-east");
        double cleanIntensity = fetchIntensity("us-west");

        System.out.printf("[MetricsServer] Fetched Signals HTTP -> us-east: %.1f gCO2/kWh, us-west: %.1f gCO2/kWh%n", 
                dirtyIntensity, cleanIntensity);

        if (cleanIntensity <= dirtyIntensity) {
            System.out.println("[MetricsServer] Dispatching to strictly cleaner datacenter: " + cleanDc.getName());
            return cleanDc;
        } else {
            System.out.println("[MetricsServer] Dispatching to datacenter: " + dirtyDc.getName());
            return dirtyDc;
        }
    }

    /**
     * Helper method to fetch the intensity from local FastAPI server
     */
    private double fetchIntensity(String region) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8000/intensity/" + region))
                    .GET()
                    .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Simple JSON Parsing: Match "carbon_intensity": 150.0
                String json = response.body();
                String[] parts = json.split("\"carbon_intensity\":");
                if (parts.length > 1) {
                    String val = parts[1].split(",")[0].trim().replace("}", "");
                    return Double.parseDouble(val);
                }
            }
        } catch (Exception e) {
            System.err.println("[MetricsServer] API Unreachable (" + region + "). Defaulting high penalty.");
        }
        return 1000.0; // Default penalty if unreachable
    }
}

