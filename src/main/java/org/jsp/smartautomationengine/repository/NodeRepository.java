package org.jsp.smartautomationengine.repository;

import org.jsp.smartautomationengine.entity.NodeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NodeRepository extends JpaRepository<NodeModel, Integer> {

}
