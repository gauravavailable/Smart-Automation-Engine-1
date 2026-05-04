package org.jsp.smartautomationengine.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkFlowDto {

    @NotBlank(message = "Workflow code is required")
    private String workflowcode;

    @NotBlank(message = "Source data is required")
    private String sourcedata;

    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @NotBlank(message = "Workflow name is required")
    private String workflowname;

    @NotBlank(message = "Unique field is required")
    private String uniquefield;

    @NotBlank(message = "Entity code is required")
    private String entitycode;
}
