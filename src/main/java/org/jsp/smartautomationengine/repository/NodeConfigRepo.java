package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.NodeConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.List;

@Repository
public interface NodeConfigRepo extends JpaRepository<NodeConfig, BigInteger> {

    public NodeConfig findByNodeIdAndIsStartNodeTrue(String nodeId);

    public List<NodeConfig> findByIsStartNodeFalse();
}
