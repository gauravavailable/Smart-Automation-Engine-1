package org.jsp.smartautomationengine.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NodeConfig {
    private String nodeId;
    private String nodeType;
    private List<NodeConfig> incomingNode;
    private List<NodeConfig> outgoingNode;
    private Map<String,String> nodeProperties;
}
