package org.jsp.smartautomationengine.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@Component
@AllArgsConstructor
@NoArgsConstructor
public class NodeExecutionContext implements Cloneable {
    private String executionStatus;
    private NodeConfig currentNodeConfig;
    private NodeConfig previousExecutedNodeConfig;
    private List<NodeConfig> nextExecutedNodeConfig;
    private Date executionStart;
    private Date executionEnd;
    private WorkFlowModel workFlowModel;
    private WorkflowTransactionEntity workflowTransactionEntity;
    private Map<String, Object> transactionDataMap;
    private NodeExecutionResult nodeExecutionResult;

    @Override
    public NodeExecutionContext clone() {
        try {
            NodeExecutionContext clone = (NodeExecutionContext) super.clone();

            clone.currentNodeConfig = this.currentNodeConfig != null ? this.currentNodeConfig.clone() : null;
            clone.previousExecutedNodeConfig = this.previousExecutedNodeConfig != null ? this.previousExecutedNodeConfig.clone() : null;

            if (this.nextExecutedNodeConfig != null) {
                clone.nextExecutedNodeConfig = new ArrayList<>();
                for (NodeConfig node : this.nextExecutedNodeConfig) {
                    clone.nextExecutedNodeConfig.add(node != null ? node.clone() : null);
                }
            }

            clone.executionStart = this.executionStart != null ? (Date) this.executionStart.clone() : null;
            clone.executionEnd = this.executionEnd != null ? (Date) this.executionEnd.clone() : null;

            clone.workFlowModel = this.workFlowModel != null ? this.workFlowModel.clone() : null;
            clone.workflowTransactionEntity = this.workflowTransactionEntity != null
                    ? this.workflowTransactionEntity.clone() : null;

            clone.transactionDataMap = this.transactionDataMap != null
                    ? new HashMap<>(this.transactionDataMap)
                    : null;
            clone.nodeExecutionResult = this.nodeExecutionResult != null
                    ? this.nodeExecutionResult.clone()
                    : null;

            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

}
