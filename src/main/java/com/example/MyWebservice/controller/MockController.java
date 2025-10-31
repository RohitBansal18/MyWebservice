package com.example.MyWebservice.controller;
import com.example.MyWebservice.dto.request.Customers;
import com.example.MyWebservice.dto.request.FrontEndRequest;
import com.example.MyWebservice.dto.request.MockRequest;
import com.example.MyWebservice.dto.response.FrontEndResponse;
import com.example.MyWebservice.dto.response.MockResponse;
import com.example.MyWebservice.service.PythonService;
import com.example.MyWebservice.util.CreateLargeFile;
import com.example.MyWebservice.util.LinkedListExample;
import com.sun.tools.jconsole.JConsoleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;  // 4xx
import org.springframework.web.client.HttpServerErrorException; // 5xx
import org.springframework.web.client.RestClientException;      // base class
import jakarta.validation.Valid;

import java.util.*;

import com.example.MyWebservice.repository.*;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Array;

@RestController
@RequestMapping("/mock")
public class MockController {

    // Step 2: Inject the new service into your controller.
    private final PythonService pythonService;

    @Autowired
    public MockController(PythonService pythonService) {
        this.pythonService = pythonService;
    }

    private static final Logger logger = LoggerFactory.getLogger(MockController.class);
    @PostMapping("/process")
    public Map<String, Object> processMockRequest(@Validated @RequestBody MockRequest request) {
        Map<String, Object> response = new HashMap<>();

        // ✅ Example: Modify Data
        request.setName(request.getName().toUpperCase()); // Convert name to uppercase
        request.setAge(request.getAge() + 5); // Increase age by 5

        // ✅ Example: Add New Data
        //request.getMetadata().put("processed", "true");

        // ✅ Example: Create a Custom Response
        response.put("message", "Processed successfully");
        response.put("modifiedName", request.getName());
        response.put("updatedAge", request.getAge());
        response.put("metadata", request.getMetadata());

        processLinkedList();

        return response;
    }

    @PostMapping("/python")
    public MockResponse processPythonRequest(@RequestBody MockRequest request) {

        // The MockResponse object we will return.
        MockResponse mockResponse = new MockResponse();

        // Prepare the request body for the Python service.
        Map<String, Object> requestEntity = new HashMap<>();
        requestEntity.put("name", request.getName().toUpperCase());
        requestEntity.put("age", request.getAge());

        // Step 3: Call the service method to handle the external API interaction.
        Map<String, Object> responseBody = pythonService.sendDataToPythonService(requestEntity);

        // Populate the MockResponse object with data from the service call.
        mockResponse.setStatus("200");
        mockResponse.setMessage("Request successfully forwarded to Python service.");
        mockResponse.setResponseBody(responseBody);

        return mockResponse;
    }

    @PostMapping("/frontend")
    public FrontEndResponse processFrontEndRequest(@RequestBody FrontEndRequest request) {

        logger.info("Front End Request", request);
        //read body of request
        FrontEndResponse frontEndResponse = new FrontEndResponse();

        // map request from frontend to local Map to pass to call python delay
        Map<String, Object> requestEntity = new HashMap<>();
        requestEntity.put("policyNo", request.getPolicyNo( ));
        requestEntity.put("customerId", request.getCustomerId());

        try {
            Map<String, Object> responseBody = pythonService.computeUnderwritingDecision(requestEntity);
            logger.info("Response body: {}", responseBody);

            if (responseBody.containsKey("error")) {
                logger.error("Python service responded with error: {}", responseBody);
                frontEndResponse.setYourResult("Python Error: " + responseBody.get("error"));
                frontEndResponse.setUnderWritingDecision(false);
            } else {
                frontEndResponse.setYourResult("Approved");
                frontEndResponse.setUnderWritingDecision(true);
            }

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            // For 4xx and 5xx HTTP responses
            logger.error("HTTP error from Python service: {}", e.getResponseBodyAsString(), e);
            frontEndResponse.setYourResult("HTTP Error: " + e.getRawStatusCode());
            frontEndResponse.setUnderWritingDecision(false);

        } catch (RestClientException e) {
            // For connection failures, timeouts, etc.
            logger.error("Error communicating with Python service", e);
            frontEndResponse.setYourResult("Communication Error");
            frontEndResponse.setUnderWritingDecision(false);

        } catch (Exception e) {
            // Any other unexpected error
            logger.error("Unexpected error", e);
            frontEndResponse.setYourResult("Server Error, Try Later");
            frontEndResponse.setUnderWritingDecision(false);
        }
        return frontEndResponse;

    }

    public void processLinkedList() {
        LinkedListExample<String> listExample = new LinkedListExample<>();

        listExample.push("1");
        listExample.push("2");
        listExample.push("3");
        listExample.push("4");

        System.out.println("Peek item"+listExample.peek());

        System.out.println("Check Empty " + listExample.isEmpty());

        System.out.println("popped item" +listExample.pop());

        System.out.println("Peeked Item" + listExample.peek());

        listExample.toArrayAndPrint();

        //Arrays items = new Array["Rohit", "Reetika", "Dakshita", "Papa", "Mummy"];
        String[] items = new String[]{"Rohit", "Reetika", "Dakshita", "Papa", "Mummy"};

        // Option 1: Using Arrays.stream()
        Arrays.stream(items).forEach(item -> System.out.println("Each Item: " + item));

        // Option 2: Traditional for-each loop
        for (String item : items) {
            System.out.println("Each Item: " + item);
        }
    }

    @GetMapping("/getUser/{id}/{name}")
    public ResponseEntity<Map<String, Object>> fetchUser(@PathVariable Long id, @PathVariable String name) {

        System.out.println("Passed Customer id :" + id + "," + name);
        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("Id", id);
        userDetails.put("Name", name);

        return ResponseEntity.ok(userDetails);
    }

    @Autowired
    private CustomerRepository customerRepository;

    @PostMapping("/create")
    public Customers createCustomer(@Valid @RequestBody Customers customer) {
        return customerRepository.save(customer);
    }

    @GetMapping("/getAllCustomers")
    public List<Customers> getAllCustomers() {
        return customerRepository.findAll();
    }

    @GetMapping("getCustomerById/{id}")
    public ResponseEntity<Customers> getCustomerById(@PathVariable UUID id) {
        Optional<Customers> customer = customerRepository.findById(id);
        return customer.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/uploadFiles")
    public String handleFileUpload(@RequestParam("file") MultipartFile file) {
        logger.info(file.getOriginalFilename());
        if (file.isEmpty()){
            return ("File is empty");
        }
        try {
            String fileName = file.getOriginalFilename();
            System.out.println("Received file :"+fileName);
            CreateLargeFile createLargeFile = new CreateLargeFile(file.getOriginalFilename(), 500);
            return "File uploaded successfully: " + fileName + " (" + file.getSize() + " bytes)";
        } catch (Exception e) {
            return "Failed to upload file" + e.getMessage();
        }
    }
}
