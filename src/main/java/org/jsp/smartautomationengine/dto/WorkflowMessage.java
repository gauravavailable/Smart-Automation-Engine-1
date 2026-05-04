package org.jsp.smartautomationengine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Workflow message for Redis MQ processing")
public class WorkflowMessage {

    @Schema(description = "Unique message identifier", example = "msg_123456")
    private String messageId;

    @Schema(description = "Message type", example = "WORKFLOW_PROCESS", allowableValues = {"WORKFLOW_PROCESS", "WORKFLOW_STATUS_UPDATE", "WORKFLOW_DELETE"})
    private String messageType;

    @Schema(description = "Workflow code", example = "WF001")
    private String workflowCode;

    @Schema(description = "Tenant ID", example = "tenant1")
    private String tenantId;

    @Schema(description = "Workflow ID", example = "WF001_1")
    private String workflowId;

    @Schema(description = "Source data for workflow processing")
    private String sourceData;

    @Schema(description = "Additional metadata for processing")
    private Map<String, Object> metadata;

    @Schema(description = "Message creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Message priority", example = "NORMAL", allowableValues = {"LOW", "NORMAL", "HIGH", "URGENT"})
    private String priority;

    @Schema(description = "Maximum retry attempts", example = "3")
    private Integer maxRetries;

    @Schema(description = "Current retry attempt", example = "0")
    private Integer retryCount;

    @Schema(description = "Processing timeout in seconds", example = "300")
    private Integer timeoutSeconds;

    public WorkflowMessage(String messageType, String workflowCode, String tenantId) {
        this.messageType = messageType;
        this.workflowCode = workflowCode;
        this.tenantId = tenantId;
        this.createdAt = LocalDateTime.now();
        this.priority = "NORMAL";
        this.maxRetries = 3;
        this.retryCount = 0;
        this.timeoutSeconds = 300;
        this.messageId = "msg_" + System.currentTimeMillis() + "_" + workflowCode;
    }
}
