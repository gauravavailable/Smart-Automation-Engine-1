package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.entity.NodeExecutionContext;
import org.jsp.smartautomationengine.entity.WorkflowTransactionContext;

public interface NodeExecutionService {
    void process(WorkflowTransactionContext txContext, NodeExecutionContext executionContext);
}
