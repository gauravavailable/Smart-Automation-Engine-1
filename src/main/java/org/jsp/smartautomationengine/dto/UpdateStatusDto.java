package org.jsp.smartautomationengine.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateStatusDto {

    @NotBlank(message = "Workflow ID is required")
    private String workflowId;

    @NotBlank(message = "Workflow code is required")
    private String workflowCode;

    @NotBlank(message = "Status flag is required")
    private String statusFlag;
}
