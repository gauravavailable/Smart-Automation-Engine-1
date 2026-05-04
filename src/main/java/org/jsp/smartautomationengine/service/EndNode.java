package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.entity.NodeExecutionContext;
import org.jsp.smartautomationengine.entity.WorkflowTransactionContext;
import org.springframework.stereotype.Service;

@Service
public class EndNode extends NodeExecutionImpl {
    @Override
    public void process(WorkflowTransactionContext txContext, NodeExecutionContext executionContext) {

    }
}
