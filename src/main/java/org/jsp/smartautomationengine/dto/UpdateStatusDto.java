package org.jsp.smartautomationengine.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateStatusDto {

    private String workflowid;
    private String workflowCode;
    private String statusFlag;
}
