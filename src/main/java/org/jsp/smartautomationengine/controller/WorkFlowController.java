package org.jsp.smartautomationengine.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.UpdateStatusDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.jsp.smartautomationengine.service.WorkFlowServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workflows")
@Tag(name = "Workflow Management", description = "APIs for managing workflow configurations")
public class WorkFlowController {

    public static final Logger LOGGER = LoggerFactory.getLogger(WorkFlowController.class);
    
    @Autowired
    private WorkFlowServiceImpl service;

    @PostMapping("/upload")
    @Operation(summary = "Upload workflow configurations", description = "Save or update workflow configurations from BPMN data")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Workflows uploaded successfully",
                content = @Content(schema = @Schema(implementation = AppResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AppResponseDto> saveUpload(
            @Valid @RequestBody List<WorkFlowDto> dto) {
        LOGGER.info("Received request to upload {} workflows", dto.size());
        AppResponseDto response = service.processSaveUpload(dto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/status")
    @Operation(summary = "Update workflow status", description = "Update workflow status from DRAFT to ACTIVE")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status updated successfully",
                content = @Content(schema = @Schema(implementation = AppResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Workflow not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AppResponseDto> updateStatus(
            @Valid @RequestBody UpdateStatusDto dto) {
        LOGGER.info("Received request to update status for workflow: {}", dto.getWorkflowCode());
        AppResponseDto response = service.processUpdateStatus(dto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{workflowCode}")
    @Operation(summary = "Get workflow by code", description = "Retrieve workflow details by workflow code")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Workflow retrieved successfully",
                content = @Content(schema = @Schema(implementation = WorkFlowModel.class))),
        @ApiResponse(responseCode = "404", description = "Workflow not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<WorkFlowModel> getWorkflowByCode(
            @Parameter(description = "Workflow code") @PathVariable String workflowCode,
            @Parameter(description = "Tenant ID") @RequestParam String tenantId) {
        LOGGER.info("Retrieving workflow: {} for tenant: {}", workflowCode, tenantId);
        WorkFlowModel workflow = service.getWorkflowbyIdandtId(workflowCode, tenantId);
        if (workflow == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(workflow);
    }

    @GetMapping("/tenant/{tenantId}")
    @Operation(summary = "Get workflows by tenant", description = "Retrieve all workflows for a specific tenant")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Workflows retrieved successfully",
                content = @Content(schema = @Schema(implementation = WorkFlowModel.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<WorkFlowModel>> getWorkflowsByTenant(
            @Parameter(description = "Tenant ID") @PathVariable String tenantId) {
        LOGGER.info("Retrieving all workflows for tenant: {}", tenantId);
        List<WorkFlowModel> workflows = service.getWorkflowsByTenant(tenantId);
        return ResponseEntity.ok(workflows);
    }

    @DeleteMapping("/{workflowCode}")
    @Operation(summary = "Delete workflow", description = "Delete a workflow by code and tenant ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Workflow deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Workflow not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> deleteWorkflow(
            @Parameter(description = "Workflow code") @PathVariable String workflowCode,
            @Parameter(description = "Tenant ID") @RequestParam String tenantId) {
        LOGGER.info("Deleting workflow: {} for tenant: {}", workflowCode, tenantId);
        boolean deleted = service.deleteWorkflow(workflowCode, tenantId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
