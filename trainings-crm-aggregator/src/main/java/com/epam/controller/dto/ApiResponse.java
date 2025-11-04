package com.epam.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse {
    private int status;
    private String message;
    private Map<String, Object> details;

    public static ApiResponse of(int status, String message, Object body) {
        return new ApiResponse(status, message, Map.of("data", body));
    }

    public static ApiResponse empty(int status, String message) {
        return new ApiResponse(status, message, Map.of());
    }
}
