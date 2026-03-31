package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.springframework.stereotype.Service;

import java.util.List;


public interface WorkFlowService {

    AppResponseDto processSaveUpload(List<WorkFlowDto> dto);
}
