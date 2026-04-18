package org.jsp.smartautomationengine.service;

import org.jsp.smartautomationengine.entity.WorkflowTransactionContext;

public interface TransactionService {
    void execute(WorkflowTransactionContext context);
}
