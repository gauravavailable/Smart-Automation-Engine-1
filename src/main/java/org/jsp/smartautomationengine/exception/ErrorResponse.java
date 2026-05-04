package org.jsp.smartautomationengine.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Standard error response format")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    @Schema(description = "Timestamp when the error occurred", example = "2024-01-01T12:00:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Error type", example = "Validation Failed")
    private String error;

    @Schema(description = "Error message", example = "Request validation failed")
    private String message;

    @Schema(description = "Detailed error information")
    private Map<String, String> details;

    @Schema(description = "Request path", example = "/api/v1/workflows/upload")
    private String path;
}
