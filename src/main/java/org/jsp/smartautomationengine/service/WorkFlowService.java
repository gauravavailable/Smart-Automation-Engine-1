package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.UpdateStatusDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;

import java.util.List;


public interface WorkFlowService {

    AppResponseDto processSaveUpload(List<WorkFlowDto> dto);

    AppResponseDto processUpdateStatus(UpdateStatusDto dto);

//    AppResponseDto getWorkflowByWorkFlowIdAndTenantId(String WorkFlowId,String tenantId);

}
