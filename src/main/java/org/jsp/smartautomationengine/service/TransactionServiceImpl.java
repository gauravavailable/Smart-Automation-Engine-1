package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.entity.NodeConfig;
import org.jsp.smartautomationengine.entity.NodeExecutionContext;
import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.jsp.smartautomationengine.entity.WorkflowTransactionContext;
import org.jsp.smartautomationengine.repository.NodeConfigRepo;
import org.jsp.smartautomationengine.repository.NodeRepository;
import org.jsp.smartautomationengine.repository.WorkFlowRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;

public class TransactionServiceImpl implements TransactionService {

    @Autowired
    WorkFlowServiceImpl workFlowService;
    @Autowired
    WorkFlowRepository workFlowRepository;
    @Autowired
    NodeRepository nodeRepository;
    @Autowired
    NodeConfigRepo nodeConfigRepo;


    @Override
    public void execute(WorkflowTransactionContext context) {
        WorkFlowModel workFlowModel = context.getWorkFlowModel();
        List<NodeConfig> startNodes = workFlowModel.getStratNodes();
        List<NodeConfig> otherNodes = workFlowModel.getOtherNodes();

        if (startNodes != null && !startNodes.isEmpty()) {
            if (context.getCurrentNodeExecutionContextMap() == null) {
                context.setCurrentNodeExecutionContextMap(new HashMap<>());
            }
            for (NodeConfig node : startNodes) {
                NodeExecutionContext nodeExecutionContext = new NodeExecutionContext();
                nodeExecutionContext.setCurrentNodeConfig(node);
                nodeExecutionContext.setWorkflowTransactionEntity(context.getWorkflowTransactionEntity());
                nodeExecutionContext.setTransactionDataMap(new HashMap<>());
                nodeExecutionContext.setExecutionStatus("STARTED");
                nodeExecutionContext.setPreviousExecutedNodeConfig(null);
                nodeExecutionContext.setNextExecutedNodeConfig(node.getOutgoingNode());
                context.getCurrentNodeExecutionContextMap().put(node.getNodeId(), nodeExecutionContext);
            }
        }
        for (NodeConfig node : otherNodes) {
            NodeExecutionContext nodeExecutionContext = getNodeExecutionContext(context, node);
            context.getCurrentNodeExecutionContextMap().put(node.getNodeId(), nodeExecutionContext);
        }
    }

    private static @NonNull NodeExecutionContext getNodeExecutionContext(WorkflowTransactionContext context, NodeConfig node) {
        NodeExecutionContext nodeExecutionContext = new NodeExecutionContext();
        List<NodeConfig> incomingNode = node.getIncomingNode();
        if (incomingNode != null) {
            nodeExecutionContext.setPreviousExecutedNodeConfig(incomingNode.get(0));
        }

        nodeExecutionContext.setCurrentNodeConfig(node);
        nodeExecutionContext.setWorkflowTransactionEntity(context.getWorkflowTransactionEntity());
        nodeExecutionContext.setTransactionDataMap(new HashMap<>());
        nodeExecutionContext.setExecutionStatus("NOT_STARTED");
        nodeExecutionContext.setNextExecutedNodeConfig(node.getOutgoingNode());
        return nodeExecutionContext;
    }
}
