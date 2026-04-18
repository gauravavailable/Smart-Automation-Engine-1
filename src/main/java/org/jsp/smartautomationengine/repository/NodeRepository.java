package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.NodeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.List;

@Repository
public interface NodeRepository extends JpaRepository<NodeModel, BigInteger> {
    List<NodeModel> findByWorkflowIdAndTenantId(String workflowId, String tenantId);
    List<NodeModel> findByWorkflowId(String workflowId);
}
