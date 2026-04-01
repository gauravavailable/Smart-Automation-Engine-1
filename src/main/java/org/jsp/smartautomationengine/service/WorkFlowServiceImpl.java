package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.UpdateStatusDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.jsp.smartautomationengine.repository.WorkFlowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class WorkFlowServiceImpl implements WorkFlowService {

    @Autowired
    WorkFlowRepository repo;

    @Override
    public AppResponseDto processSaveUpload(List<WorkFlowDto> dto) {
        try {

            List<WorkFlowModel> collect = dto.stream().map(modeldata -> {

                Optional<WorkFlowModel> exist = repo.findByWorkFlowCodeAndStatusFlag(
                        modeldata.getWorkflowcode(), "DRAFT");
                WorkFlowModel workFlowModel;
                if (exist.isPresent()) {
                    workFlowModel = exist.get();
                    workFlowModel.setSourceData(modeldata.getSourcedata());
                    workFlowModel.setTenantId(modeldata.getTendedid());
                    workFlowModel.setWorkFlowName(modeldata.getWorkflowname());
                    workFlowModel.setUniqueField(modeldata.getUniquefield());
                    workFlowModel.setWorkFlowCode(modeldata.getWorkflowcode());
                } else {

                    workFlowModel = new WorkFlowModel();
                    workFlowModel.setAltkey(generateAltKey());
                    workFlowModel.setWorkFlowCode(modeldata.getWorkflowcode());
                    workFlowModel.setSourceData(modeldata.getSourcedata());
                    workFlowModel.setTenantId(modeldata.getTendedid());
                    workFlowModel.setWorkFlowName(modeldata.getWorkflowname());
                    workFlowModel.setUniqueField(modeldata.getUniquefield());
                    workFlowModel.setWorkFlowCode(modeldata.getEntitycode());
                    workFlowModel.setWorkFlowVersion(0);
                    workFlowModel.setWorkFlowId(modeldata.getEntitycode() + "_" +
                            workFlowModel.getWorkFlowVersion());
                }

                return workFlowModel;
            }).collect(Collectors.toList());


            return new AppResponseDto("200", null, "Sucess", repo.saveAll(collect));
        } catch (Exception e) {
            return new AppResponseDto("500", e.getMessage(), "failure", null);
        }
    }

    @Override
    public AppResponseDto processupdateStatus(UpdateStatusDto dto) {

        Optional<WorkFlowModel> update = repo.findByWorkFlowCodeAndStatusFlagAndWorkFlowId(
                dto.getWorkflowCode(), "DRAFT", dto.getWorkflowid());
        if (update.isPresent()) {
            WorkFlowModel workFlowModel = update.get();
            workFlowModel.setStatusFlag(dto.getStatusFlag());
            workFlowModel.setWorkFlowVersion(workFlowModel.getWorkFlowVersion()+1);
            workFlowModel.setWorkFlowId(dto.getWorkflowid());

            WorkFlowModel savedData = repo.save(workFlowModel);

        }
        else {

        }


        return null;
    }

    public BigInteger generateAltKey() {
        return new BigInteger(ThreadLocalRandom.current().nextInt(Integer.MAX_VALUE) + "");
    }


}

