package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.entity.NodeConfig;
import org.jsp.smartautomationengine.entity.NodeModel;
import org.jsp.smartautomationengine.repository.NodeConfigRepo;
import org.jsp.smartautomationengine.repository.NodeRepository;
import org.springframework.transaction.annotation.Transactional;
import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.UpdateStatusDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.jsp.smartautomationengine.repository.WorkFlowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.xml.sax.InputSource;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.StringReader;
import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class WorkFlowServiceImpl implements WorkFlowService {

    public static final Logger logger = LoggerFactory.getLogger(WorkFlowServiceImpl.class);

    @Autowired
    WorkFlowRepository repo;

    @Autowired
    NodeRepository nodeRepository;

    @Autowired
    NodeConfigBuilder nodeConfigBuilder;

    @Autowired
    NodeConfigRepo nodeConfigRepo;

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
                    workFlowModel.setEntityCode(modeldata.getEntitycode());
                    workFlowModel.setWorkFlowVersion(0);
                    workFlowModel.setWorkFlowId(modeldata.getEntitycode() + "_" + workFlowModel.getWorkFlowVersion());
                }
                return workFlowModel;
            }).collect(Collectors.toList());
            return new AppResponseDto("200", null, "Sucess", repo.saveAll(collect));
        } catch (Exception e) {
            return new AppResponseDto("500", e.getMessage(), "failure", null);
        }
    }

    @Transactional
    @Override
    public AppResponseDto processUpdateStatus(UpdateStatusDto dto) {
        try {
            WorkFlowModel active = repo.findWithLock(dto.getWorkflowCode(), "ACTIVE");
            if (active != null) {
                active.setStatusFlag("INACTIVE");
                repo.save(active);
            }
            WorkFlowModel draft = repo.findWithLock(dto.getWorkflowCode(), "DRAFT");
            draft.setStatusFlag("ACTIVE");
            BigInteger bigInteger = repo.maxVersion(dto.getWorkflowCode());
            logger.debug(" maxVersion:{}", bigInteger);
            draft.setWorkFlowVersion(Integer.parseInt(String.valueOf(bigInteger)) + 1);
            draft.setWorkFlowId(draft.getWorkFlowCode() + "_" + draft.getWorkFlowVersion());
            repo.save(draft);
            List<NodeModel> nodeList = parse(draft.getSourceData(), draft.getWorkFlowId(), draft.getTenantId());
            nodeRepository.saveAll(nodeList);
            WorkFlowModel flowModel = getWorkflowbyIdAndtId(draft.getWorkFlowId(), draft.getTenantId());
            List<NodeConfig> nodeConfig = nodeConfigBuilder.getNodeConfig(flowModel.getNodeProperties());
            nodeConfigRepo.saveAll(nodeConfig);
            return new AppResponseDto("200", null, "success", null);
        } catch (Exception e) {
            return new AppResponseDto("500", e.getMessage(), "failure", null);
        }
    }

    public WorkFlowModel getWorkflowbyIdAndtId(String wfId, String tID) {
        WorkFlowModel byWorkflowIDAndTenantID = repo.findByWorkFlowIdAndTenantId(wfId, tID);
        List<NodeModel> nodeModelList = nodeRepository.findByWorkflowIdAndTenantId(wfId, tID);
        byWorkflowIDAndTenantID.setNodeProperties(nodeModelList);
        return byWorkflowIDAndTenantID;
    }

    @Override
    public AppResponseDto processDeleteStatus(String id) {
        return null;
    }

    public List<NodeModel> parse(String xml, String workflowCode, String tenantId) {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser saxParser = factory.newSAXParser();
            BPMNHandler handler = new BPMNHandler(workflowCode, tenantId);
            saxParser.parse(new InputSource(new StringReader(xml)), handler);
            return handler.getNodes();
        } catch (Exception e) {
            throw new RuntimeException("Error parsing BPMN XML", e);
        }
    }

    public BigInteger generateAltKey() {
        return new BigInteger(ThreadLocalRandom.current().nextInt(Integer.MAX_VALUE) + "");
    }
}



//datamanagerservice--- db operation (jdbc template )
//-- getSingleTransactionData(entityname,selectfield,queryfield,queryfieldvalue,tenantId)

//    -- boolean executeNode(workflowtransactioncontext,nodeexecutioncontext)
//            NodeImplentation  (fasset)
//    --

//    --


