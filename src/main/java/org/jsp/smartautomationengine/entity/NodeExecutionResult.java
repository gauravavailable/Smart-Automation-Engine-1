package org.jsp.smartautomationengine.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Data
public class NodeExecutionResult implements Cloneable {
    private Boolean executionResult;
    private String executionStatus;
    private String remarks;

    @Override
    public NodeExecutionResult clone() {
        try {
            NodeExecutionResult clone = (NodeExecutionResult) super.clone();

            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
