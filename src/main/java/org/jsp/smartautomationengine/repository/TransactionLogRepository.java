package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.WorkflowTransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigInteger;

public interface TransactionLogRepository extends JpaRepository<WorkflowTransactionLog, BigInteger> {
}
