package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.WorkflowTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigInteger;

public interface TransactionRepository extends JpaRepository<WorkflowTransactionEntity, BigInteger> {
}
