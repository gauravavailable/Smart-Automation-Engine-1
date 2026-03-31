package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.jsp.smartautomationengine.repository.WorkFlowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class WorkFlowServiceImpl implements WorkFlowService {

    @Autowired
    WorkFlowRepository workFlowRepository;

    @Override
    public AppResponseDto processSaveUpload(List<WorkFlowDto> dto) {

        try {
            List<WorkFlowModel> collect = dto.stream().map(modeldata -> {
                WorkFlowModel workFlowModel = new WorkFlowModel();
                workFlowModel.setAltkey(generateAltKey());
                workFlowModel.setWorkFlowCode(modeldata.getWorkflowcode());
                workFlowModel.setSourceData(modeldata.getSourcedata());
                workFlowModel.setTenantId(modeldata.getTendedid());
                workFlowModel.setWorkFlowName(modeldata.getWorkflowname());
                workFlowModel.setTenantId(modeldata.getUniquefield());
                workFlowModel.setCode(modeldata.getEntitycode());
                workFlowModel.setWorkFlowVersion(0);
                workFlowModel.setWorkFlowId(modeldata.getWorkflowcode() + "_" + workFlowModel.getWorkFlowVersion());
                return workFlowModel;
            }).collect(Collectors.toList());
            return new AppResponseDto("200", null, "Sucess", workFlowRepository.saveAll(collect));
        } catch (Exception e) {
            return new AppResponseDto("500", e.getMessage(), "failure", null);
        }
    }

    private BigInteger generateAltKey() {
        return new BigInteger(ThreadLocalRandom.current().nextInt(Integer.MAX_VALUE) + "");
    }


}


