
package com.paarr.dto;

import java.time.Instant;
import lombok.Data;

@Data
public class ApiResponse<T> {

    private boolean success;
    private int statusCode;
    private String message;
    private T data;
    private Instant timestamp;

    public ApiResponse(boolean success, int statusCode,
                       String message, T data) {

        this.success = success;
        this.statusCode = statusCode;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now();
    }
}
