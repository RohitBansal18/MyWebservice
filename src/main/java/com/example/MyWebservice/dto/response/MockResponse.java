package com.example.MyWebservice.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

public class MockResponse {
    private String message;
    private String status;
    private Map<String, Object> responseBody;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, Object> getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(Map<String, Object> responseBody) {
        this.responseBody = responseBody;
    }
}
