package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.entity.NodeConfig;
import org.jsp.smartautomationengine.entity.NodeModel;
import org.jsp.smartautomationengine.repository.NodeConfigRepo;
import org.jsp.smartautomationengine.repository.NodeRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.WorkflowMessage;
import org.jsp.smartautomationengine.mq.WorkflowMessageProducer;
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
    @Autowired
    WorkFlowRepository repo;
    Logger logger = LoggerFactory.getLogger(WorkFlowServiceImpl.class);
    @Autowired
    NodeRepository nodeRepo;
    @Autowired
    NodeConfigBuilder nodeConfigBuilder;
    @Autowired
    NodeConfigRepo nodeConfigRepo;
    
    @Autowired
    private WorkflowMessageProducer messageProducer;

    @Override
    public AppResponseDto processSaveUpload(List<WorkFlowDto> dto) {
        try {
            List<WorkFlowModel> collect = dto.stream().map(modeldata -> {

                Optional<WorkFlowModel> exist = repo.findByWorkFlowCodeAndStatusFlag(modeldata.getWorkflowcode(), "DRAFT");
                WorkFlowModel workFlowModel;
                if (exist.isPresent()) {
                    workFlowModel = exist.get();
                    workFlowModel.setSourceData(modeldata.getSourcedata());
                    workFlowModel.setTenantId(modeldata.getTenantId());
                    workFlowModel.setWorkFlowName(modeldata.getWorkflowname());
                    workFlowModel.setUniqueField(modeldata.getUniquefield());
                    workFlowModel.setEntityCode(modeldata.getEntitycode());
                } else {
                    workFlowModel = new WorkFlowModel();
                    workFlowModel.setAltkey(generateAltKey());
                    workFlowModel.setWorkFlowCode(modeldata.getWorkflowcode());
                    workFlowModel.setSourceData(modeldata.getSourcedata());
                    workFlowModel.setTenantId(modeldata.getTenantId());
                    workFlowModel.setWorkFlowName(modeldata.getWorkflowname());
                    workFlowModel.setUniqueField(modeldata.getUniquefield());
                    workFlowModel.setEntityCode(modeldata.getEntitycode());
                    workFlowModel.setWorkFlowId(modeldata.getWorkflowcode() + "_" + workFlowModel.getWorkFlowVersion());
                }
                return workFlowModel;
            }).collect(Collectors.toList());


            List<WorkFlowModel> savedWorkflows = repo.saveAll(collect);
            
            // Send messages to Redis MQ for asynchronous processing
            savedWorkflows.forEach(workflow -> {
                try {
                    WorkflowMessage message = WorkflowMessage.builder()
                            .messageType("WORKFLOW_PROCESS")
                            .workflowCode(workflow.getWorkFlowCode())
                            .tenantId(workflow.getTenantId())
                            .workflowId(workflow.getWorkFlowId())
                            .sourceData(workflow.getSourceData())
                            .build();
                    
                    messageProducer.sendMessage(message);
                    logger.info("Sent workflow {} to message queue for processing", workflow.getWorkFlowCode());
                    
                } catch (Exception e) {
                    logger.error("Failed to send workflow {} to message queue", workflow.getWorkFlowCode(), e);
                }
            });
            
            return new AppResponseDto("200", null, "Success", savedWorkflows);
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
            draft.setWorkFlowVersion(Integer.valueOf(String.valueOf(bigInteger)) + 1);
            draft.setWorkFlowId(draft.getWorkFlowId() + "_" + draft.getWorkFlowVersion());
            repo.save(draft);

            List<NodeModel> nodeList = parse(draft.getSourceData(), draft.getWorkFlowId(), draft.getTenantId());
            nodeRepo.saveAll(nodeList);

            WorkFlowModel flowModel = getWorkflowbyIdandtId(draft.getWorkFlowId(), draft.getTenantId());
            List<NodeConfig> nodeConfig = nodeConfigBuilder.getNodeConfig(flowModel.getNodeProperties());
            nodeConfigRepo.saveAll(nodeConfig);

            return new AppResponseDto("200", null, "success", null);
        } catch (Exception e) {
            return new AppResponseDto("500", e.getMessage(), "failure", null);
        }

    }

    @Cacheable(value = "workflows", key = "#wfId + '_' + #tID")
    public WorkFlowModel getWorkflowbyIdandtId(String wfId, String tID) {
        WorkFlowModel byWorkflowIDAndTenantID = repo.findByWorkFlowIdAndTenantId(wfId, tID);
        List<NodeModel> nodeModelList = nodeRepo.findByWorkflowIdAndTenantId(wfId, tID);
        byWorkflowIDAndTenantID.setNodeProperties(nodeModelList);
        return byWorkflowIDAndTenantID;
    }

    public BigInteger generateAltKey() {
        return new BigInteger(ThreadLocalRandom.current().nextInt(Integer.MAX_VALUE) + "");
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

    @Override
    @Cacheable(value = "workflows-by-tenant", key = "#tenantId")
    public List<WorkFlowModel> getWorkflowsByTenant(String tenantId) {
        try {
            return repo.findByTenantId(tenantId);
        } catch (Exception e) {
            logger.error("Error retrieving workflows for tenant: {}", tenantId, e);
            throw new RuntimeException("Error retrieving workflows", e);
        }
    }

    @Override
    @CacheEvict(value = {"workflows", "workflows-by-tenant"}, key = "#workflowCode + '_' + #tenantId")
    public boolean deleteWorkflow(String workflowCode, String tenantId) {
        try {
            WorkFlowModel workflow = repo.findByWorkFlowCodeAndTenantId(workflowCode, tenantId);
            if (workflow != null) {
                // Send deletion message to queue for asynchronous processing
                WorkflowMessage message = WorkflowMessage.builder()
                        .messageType("WORKFLOW_DELETE")
                        .workflowCode(workflowCode)
                        .tenantId(tenantId)
                        .workflowId(workflow.getWorkFlowId())
                        .priority("HIGH")
                        .build();
                
                messageProducer.sendPriorityMessage(message);
                logger.info("Sent deletion message for workflow {} to message queue", workflowCode);
                
                repo.delete(workflow);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("Error deleting workflow: {} for tenant: {}", workflowCode, tenantId, e);
            throw new RuntimeException("Error deleting workflow", e);
        }
    }
}
