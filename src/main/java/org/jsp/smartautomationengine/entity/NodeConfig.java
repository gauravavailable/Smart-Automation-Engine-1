package org.jsp.smartautomationengine.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jsp.smartautomationengine.service.ListToJsonConverter;
import org.jsp.smartautomationengine.service.MapToJsonConverter;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "sa_node_config")
public class NodeConfig {
    @Id
    @Column(name = "node_Id")
    private String nodeId;

    @Column(name = "node_Type")
    private String nodeType;

    @Convert(converter = ListToJsonConverter.class)
    @Column(name = "incoming_Node", columnDefinition = "TEXT")
    private List<NodeConfig> incomingNode;

    @Convert(converter = ListToJsonConverter.class)
    @Column(name = "outgoing_Node", columnDefinition = "TEXT")
    private List<NodeConfig> outgoingNode;

    @Convert(converter = MapToJsonConverter.class)
    @Column(name = "node_properties", columnDefinition = "TEXT")
    private Map<String, String> nodeProperties;
}
