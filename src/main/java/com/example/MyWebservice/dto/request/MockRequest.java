package com.example.MyWebservice.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Setter
@Getter
public class MockRequest {

    @NotBlank(message = "Name cannot be blank")  // null or empty not allowed
    private String name;

    @Min(value = 1, message = "Age must be greater than 0") // age >= 1
    private int age;

    private boolean active;

    @NotNull(message = "Tags list cannot be null")
    @Size(min = 1, message = "At least one tag is required")
    private List<String> tags;

    @NotNull(message = "Metadata cannot be null")
    private Map<String, String> metadata;
}