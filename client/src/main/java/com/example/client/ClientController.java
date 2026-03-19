package com.example.client;

import com.netflix.discovery.EurekaClient;
import com.netflix.appinfo.InstanceInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
public class ClientController {

    private final EurekaClient eurekaClient;
    private final RestTemplate restTemplate;
    private final Random random = new Random();

    public ClientController(EurekaClient eurekaClient, RestTemplate restTemplate) {
        this.eurekaClient = eurekaClient;
        this.restTemplate = restTemplate;
    }

    /**
     * Discovers all instances of "greeting-service" from Eureka,
     * picks one at random, and forwards the request.
     */
    @GetMapping("/call-service")
    public Map<String, Object> callService() {
        // 1. Query Eureka for all registered instances of "greeting-service"
        List<InstanceInfo> instances = eurekaClient
                .getApplication("greeting-service")
                .getInstances();

        if (instances.isEmpty()) {
            return Map.of("error", "No instances of greeting-service found in Eureka!");
        }

        // 2. Pick a random instance
        InstanceInfo chosen = instances.get(random.nextInt(instances.size()));
        String url = "http://" + chosen.getIPAddr() + ":" + chosen.getPort() + "/greet";

        // 3. Call the chosen instance
        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        // 4. Return response with discovery metadata
        return Map.of(
            "discoveredInstances", instances.size(),
            "chosenInstance", chosen.getInstanceId(),
            "chosenUrl", url,
            "serviceResponse", response != null ? response : Map.of()
        );
    }

    /**
     * Lists all discovered instances without calling them.
     */
    @GetMapping("/instances")
    public Map<String, Object> listInstances() {
        List<InstanceInfo> instances = eurekaClient
                .getApplication("greeting-service")
                .getInstances();

        List<Map<String, Object>> instanceList = instances.stream()
                .map(i -> Map.<String, Object>of(
                    "instanceId", i.getInstanceId(),
                    "host", i.getIPAddr(),
                    "port", i.getPort(),
                    "status", i.getStatus().toString()
                ))
                .toList();

        return Map.of(
            "serviceName", "greeting-service",
            "instanceCount", instances.size(),
            "instances", instanceList
        );
    }
}
