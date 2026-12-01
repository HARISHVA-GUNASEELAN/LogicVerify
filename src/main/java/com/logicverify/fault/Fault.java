
package com.logicverify.fault;

public class Fault {

    private final String nodeId;

    private final FaultType type;

    public Fault(String nodeId, FaultType type) {

        if (nodeId == null || nodeId.isBlank()) {
            throw new IllegalArgumentException(
                "Fault node ID cannot be empty"
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                "Fault type cannot be null"
            );
        }

        this.nodeId = nodeId;
        this.type = type;
    }

    public String getNodeId() {
        return nodeId;
    }

    public FaultType getType() {
        return type;
    }

    @Override
    public String toString() {
        return nodeId + " - " + type;
    }
}
