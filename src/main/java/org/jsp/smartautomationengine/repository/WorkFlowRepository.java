package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigInteger;

public interface WorkFlowRepository extends JpaRepository<WorkFlowModel, BigInteger> {
}
