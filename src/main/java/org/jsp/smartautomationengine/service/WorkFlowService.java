package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.UpdateStatusDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.jsp.smartautomationengine.entity.WorkFlowModel;

import java.util.List;

public interface WorkFlowService {

    AppResponseDto processSaveUpload(List<WorkFlowDto> dto);

    AppResponseDto processUpdateStatus(UpdateStatusDto dto);

    WorkFlowModel getWorkflowbyIdandtId(String workflowId, String tenantId);

    List<WorkFlowModel> getWorkflowsByTenant(String tenantId);

    boolean deleteWorkflow(String workflowCode, String tenantId);

}
