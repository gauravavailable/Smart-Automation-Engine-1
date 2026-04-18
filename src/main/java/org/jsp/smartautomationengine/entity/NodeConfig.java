package org.jsp.smartautomationengine.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jsp.smartautomationengine.service.ListToNodeConfigConverter;
import org.jsp.smartautomationengine.service.MapToJsonConverter;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "sa_node_config")
public class NodeConfig implements Cloneable {
    @Id
    @Column(name = "alt_key")
    private BigInteger altKey = generateAltKey();

    @Column(name = "node_Id")
    private String nodeId;

    @Column(name = "node_Type")
    private String nodeType;

    @Column(name = "is_start_node")
    private Boolean isStartNode;

    @Column(name = "is_end_node")
    private Boolean isEndNode;

    @Convert(converter = MapToJsonConverter.class)
    @Column(name = "node_properties", columnDefinition = "TEXT")
    private Map<String, String> nodeProperties;

    @JsonIgnore
    @Convert(converter = ListToNodeConfigConverter.class)
    @Column(name = "incoming_Node")
    private List<NodeConfig> incomingNode;

    @JsonIgnore
    @Convert(converter = ListToNodeConfigConverter.class)
    @Column(name = "outgoing_Node")
    private List<NodeConfig> outgoingNode;

    public BigInteger generateAltKey() {
        return new BigInteger(ThreadLocalRandom.current().nextInt(Integer.MAX_VALUE) + "");
    }

    @Override
    public NodeConfig clone() {
        try {
            NodeConfig clone = (NodeConfig) super.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}

