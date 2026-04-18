package org.jsp.smartautomationengine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jsp.smartautomationengine.service.NodeConfigBuilder;

import java.math.BigInteger;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "workflow_model_master")
public class WorkFlowModel extends BaseEntity {

    @Id
    @Column(name = "alt_key")
    private BigInteger altkey;

    @Column(name = "entity_Code")
    private String entityCode;

    @Column(name = "work_Flow_Name")
    private String workFlowName;

    @Column(name = "work_Flow_Code")
    private String workFlowCode;

    @Column(name = "work_Flow_Id")
    private String workFlowId;

    @Column(name = "tenant_Id")
    private String tenantId;

    @Column(name = "work_Flow_Version")
    private Integer workFlowVersion = 0;

    @Column(name = "status_Flag")
    private String statusFlag = "DRAFT";

    @Column(name = "source_Data", columnDefinition = "LONGTEXT")
    private String sourceData;

    @Column(name = "unique_field")
    private String uniqueField;

    @Transient
    private List<NodeModel> nodeProperties;

    @Override
    public WorkFlowModel clone() {
        try {
            WorkFlowModel clone = (WorkFlowModel) super.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }


    public List<NodeConfig> getStratNodes() {
        return new NodeConfigBuilder().getNodeConfig(this.nodeProperties).stream()
                .filter(each -> each.getNodeType().equals("STARTEVENT"))
                .collect(Collectors.toList());
    }

    public List<NodeConfig> getOtherNodes() {
        return new NodeConfigBuilder().getNodeConfig(this.nodeProperties).stream()
                .filter(each -> !each.getNodeType().equals("STARTEVENT"))
                .collect(Collectors.toList());
    }
}

