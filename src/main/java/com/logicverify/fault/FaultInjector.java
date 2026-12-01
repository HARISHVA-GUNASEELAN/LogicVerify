
package com.logicverify.fault;

public class FaultInjector {

    public boolean applyFault(
            String nodeId,
            boolean normalValue,
            Fault fault) {

        // No fault specified
        if (fault == null) {
            return normalValue;
        }

        // Fault does not belong to this node
        if (!fault.getNodeId().equals(nodeId)) {
            return normalValue;
        }

        // Apply the selected fault
        return switch (fault.getType()) {

            case STUCK_AT_0 -> false;

            case STUCK_AT_1 -> true;

            case BIT_FLIP -> !normalValue;
        };
    }
}
