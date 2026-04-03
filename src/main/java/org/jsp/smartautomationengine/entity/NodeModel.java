package org.jsp.smartautomationengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jsp.smartautomationengine.service.ListToJsonConverter;
import org.jsp.smartautomationengine.service.MapToJsonConverter;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

// sax parser
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

@Table(name = "sa_wf_node")
public class NodeModel extends BaseEntity {

    @Id
    @Column(name = "alt_key")
    private BigInteger altKey;

    @Column(name = "node_id")
    private String nodeId;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "node_type")
    private String nodeType;

    @Column(name = "workflow_Id")
    private String workflowId;

//    @Column(name = "incoming_node")
//    private List<String> incomingNode;
//
//    @Column(name = "outgoing_node")
//    private List<String> outgoingNode;
//
//    @Column(name = "node_Properties")
//    private Map<String, String> nodeProperties;

    @Convert(converter = ListToJsonConverter.class)
    @Column(name = "outgoing_nodes", columnDefinition = "TEXT")
    private List<String> outgoingNodes;
    @Convert(converter = ListToJsonConverter.class)
    @Column(name = "incoming_nodes", columnDefinition = "TEXT")
    private List<String> incomingNodes;

    @Convert(converter = MapToJsonConverter.class)
    @Column(name = "node_properties", columnDefinition = "TEXT")
    private Map<String, String> nodeProperties;

}
