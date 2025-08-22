package com.example.MyWebservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class MockControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnProcessedNameAndAge() throws Exception {
        // Given a JSON request payload
        String requestBody = "{ \"name\": \"Rohit Bansal\", \"age\": 25 }";

        // When we send a POST request to the /python endpoint
        mockMvc.perform(post("/mock/python")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                // Then the response should have a 200 OK status
                .andExpect(status().isOk())
                // And the status message should be correct
                .andExpect(jsonPath("$.status").value("200 OK"))
                // And the body should match the expected values
                // The name is converted to uppercase and the key is "name"
                .andExpect(jsonPath("$.responseBody.name").value("ROHIT BANSAL"))
                .andExpect(jsonPath("$.responseBody.age").value(25))
                .andExpect(jsonPath("$.responseBody.Name").value("Reetika"));
    }
}