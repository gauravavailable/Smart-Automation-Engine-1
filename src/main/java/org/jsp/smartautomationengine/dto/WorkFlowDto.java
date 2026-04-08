package org.jsp.smartautomationengine.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WorkFlowDto {

    private String workflowcode;
    private String sourcedata;
    private String tendedid;
    private String workflowname;
    private String uniquefield;
    private String entitycode;
}
