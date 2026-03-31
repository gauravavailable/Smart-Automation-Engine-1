package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
@Repository
public interface WorkFlowRepository extends JpaRepository<WorkFlowModel, BigInteger> {
}
