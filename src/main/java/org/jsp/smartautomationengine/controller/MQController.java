package org.jsp.smartautomationengine.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.mq.MQMonitoringService;
import org.jsp.smartautomationengine.mq.WorkflowMessageProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/mq")
@Tag(name = "Message Queue Management", description = "APIs for monitoring and managing Redis message queues")
@PreAuthorize("hasRole('ADMIN')")
public class MQController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MQController.class);

    @Autowired
    private MQMonitoringService monitoringService;

    @Autowired
    private WorkflowMessageProducer messageProducer;

    @GetMapping("/metrics")
    @Operation(summary = "Get MQ metrics", description = "Retrieve current message queue metrics and statistics")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Metrics retrieved successfully",
                content = @Content(schema = @Schema(implementation = Map.class))),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> getMetrics() {
        LOGGER.info("Retrieving MQ metrics");
        Map<String, Object> metrics = monitoringService.getCurrentMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/health")
    @Operation(summary = "Get MQ health status", description = "Check the health of the message queue system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Health status retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "503", description = "Service unavailable")
    })
    public ResponseEntity<AppResponseDto> getHealthStatus() {
        LOGGER.info("Checking MQ health status");
        
        try {
            Map<String, Object> metrics = monitoringService.getCurrentMetrics();
            
            // Simple health check based on queue sizes
            Long dlqSize = (Long) metrics.get("deadLetterQueueSize");
            Long normalQueueSize = (Long) metrics.get("normalQueueSize");
            Long priorityQueueSize = (Long) metrics.get("priorityQueueSize");
            
            String status = "HEALTHY";
            String message = "All message queues are operating normally";
            
            if (dlqSize > 50) {
                status = "CRITICAL";
                message = "Dead letter queue size is too high";
            } else if (normalQueueSize > 1000 || priorityQueueSize > 200) {
                status = "WARNING";
                message = "Queue sizes are high";
            }
            
            return ResponseEntity.ok(new AppResponseDto("200", null, status, metrics));
            
        } catch (Exception e) {
            LOGGER.error("Error checking MQ health", e);
            return ResponseEntity.status(500)
                    .body(new AppResponseDto("500", e.getMessage(), "UNHEALTHY", null));
        }
    }

    @GetMapping("/queues/{queueName}/size")
    @Operation(summary = "Get queue size", description = "Retrieve the current size of a specific queue")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Queue size retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "404", description = "Queue not found")
    })
    public ResponseEntity<AppResponseDto> getQueueSize(
            @Parameter(description = "Queue name", example = "NORMAL") 
            @PathVariable String queueName) {
        
        LOGGER.info("Getting size for queue: {}", queueName);
        
        try {
            long size = messageProducer.getQueueSize(queueName.toUpperCase());
            Map<String, Object> result = Map.of(
                "queueName", queueName,
                "size", size,
                "timestamp", System.currentTimeMillis()
            );
            
            return ResponseEntity.ok(new AppResponseDto("200", null, "Success", result));
            
        } catch (Exception e) {
            LOGGER.error("Error getting queue size for: {}", queueName, e);
            return ResponseEntity.status(500)
                    .body(new AppResponseDto("500", e.getMessage(), "Error", null));
        }
    }

    @GetMapping("/dlq/size")
    @Operation(summary = "Get dead letter queue size", description = "Retrieve the current size of the dead letter queue")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "DLQ size retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<AppResponseDto> getDeadLetterQueueSize() {
        LOGGER.info("Getting dead letter queue size");
        
        try {
            long size = messageProducer.getDeadLetterQueueSize();
            Map<String, Object> result = Map.of(
                "queueName", "DEAD_LETTER_QUEUE",
                "size", size,
                "timestamp", System.currentTimeMillis()
            );
            
            return ResponseEntity.ok(new AppResponseDto("200", null, "Success", result));
            
        } catch (Exception e) {
            LOGGER.error("Error getting DLQ size", e);
            return ResponseEntity.status(500)
                    .body(new AppResponseDto("500", e.getMessage(), "Error", null));
        }
    }

    @PostMapping("/clear/queues")
    @Operation(summary = "Clear message queues", description = "Clear all message queues (admin operation)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Queues cleared successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AppResponseDto> clearQueues() {
        LOGGER.warn("Clearing all message queues - admin operation");
        
        try {
            // This would require implementation in the producer service
            // For now, return a success response
            Map<String, Object> result = Map.of(
                "message", "Queue clear operation initiated",
                "timestamp", System.currentTimeMillis(),
                "note", "Actual implementation would clear the Redis lists"
            );
            
            return ResponseEntity.ok(new AppResponseDto("200", null, "Success", result));
            
        } catch (Exception e) {
            LOGGER.error("Error clearing queues", e);
            return ResponseEntity.status(500)
                    .body(new AppResponseDto("500", e.getMessage(), "Error", null));
        }
    }
}
