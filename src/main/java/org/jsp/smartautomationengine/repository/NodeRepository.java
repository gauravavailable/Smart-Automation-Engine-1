package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.NodeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.List;

@Repository
public interface NodeRepository extends JpaRepository<NodeModel, BigInteger> {
    public List<NodeModel> findByWorkflowIDAndTenantID(String wfId,String tId);
}
