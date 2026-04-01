package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.Optional;

@Repository
public interface WorkFlowRepository extends JpaRepository<WorkFlowModel, BigInteger> {

    public Optional<WorkFlowModel> findByWorkFlowCodeAndStatusFlag(String wf, String status);

    public Optional<WorkFlowModel> findByWorkFlowCodeAndStatusFlagAndWorkFlowId(String wf, String status,  String Id);

}

