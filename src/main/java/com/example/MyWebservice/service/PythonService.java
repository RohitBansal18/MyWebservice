package com.example.MyWebservice.service;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.Map;


// Step 1: Create a new Service class to encapsulate the external API logic.
@Service
public class PythonService {

    private static final Logger logger = LoggerFactory.getLogger(PythonService.class);

    //private final RestTemplate restTemplate = new RestTemplate();

    private final RestTemplate restTemplate;

    public PythonService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // The @Value annotation injects the value of the property "python.service.uri" from application.properties.
    // This makes the URI configurable for different environments without changing the code.
    @Value("${python.service.uri}")
    private String pythonServiceUri;

    public Map<String, Object> sendDataToPythonService(Map<String, Object> requestData) {
        // Prepare the headers for the HTTP request.
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestData, headers);


        try {
            // Make the call and get the response.
            ResponseEntity<Map> responseEntity = restTemplate.exchange(pythonServiceUri, HttpMethod.POST, httpEntity, Map.class);
            logger.info("Response Status Code: {}", responseEntity.getStatusCode());
            logger.info("Response Body: {}", responseEntity.getBody());
            return responseEntity.getBody();
        } catch (Exception e) {
            logger.error("An error occurred while calling the Python service.", e);
            // You can return an error map or throw a custom exception here.
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to communicate with Python service.");
            errorResponse.put("details", e.getMessage());
            return errorResponse;
        }
    }


    // The @Value annotation injects the value of the property "python.service.uri" from application.properties.
    // This makes the URI configurable for different environments without changing the code.
    @Value("${python.compute.service.uri}")
    private String pythonComputeServiceUri;
    public  Map<String, Object> computeUnderwritingDecision(Map<String, Object> requestData) {
        // Prepare the header for the HTTP request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestData, headers);

        try {
            // Make the call and get the response.
            ResponseEntity<Map> responseEntity = restTemplate.exchange(pythonComputeServiceUri, HttpMethod.POST, httpEntity, Map.class);
            logger.info("Response Status Code: {}", responseEntity.getStatusCode());
            logger.info("Response Body: {}", responseEntity.getBody());
            return responseEntity.getBody();
        } catch (Exception e) {
            logger.error("An error occurred while calling the Python service.", e);
            // You can return an error map or throw a custom exception here.
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to communicate with Python service.");
            errorResponse.put("details", e.getMessage());
            return errorResponse;
        }

    }
}