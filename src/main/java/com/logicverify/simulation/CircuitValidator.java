
package com.logicverify.simulation;

import com.logicverify.circuit.*;

import java.util.List;

public class CircuitValidator {

    private final TopologicalSorter sorter =
        new TopologicalSorter();

    public List<String> validate(Circuit circuit) {

        // Check for null circuit
        if (circuit == null) {
            throw new IllegalArgumentException(
                "Circuit cannot be null"
            );
        }

        // Check for empty circuit
        if (circuit.getNodeCount() == 0) {
            throw new IllegalStateException(
                "Circuit is empty"
            );
        }

        int inputCount = 0;
        int outputCount = 0;

        for (CircuitNode node : circuit.getNodes()) {

            if (node.getType() == NodeType.INPUT) {
                inputCount++;
            }

            if (node.getType() == NodeType.OUTPUT) {
                outputCount++;
            }

            int requiredInputs = node.getInputCount();

            int connectedInputs = circuit
                .getIncomingConnections(node.getId())
                .size();

            // Check whether all input pins are connected
            if (requiredInputs != connectedInputs) {

                throw new IllegalStateException(
                    "Incomplete connections for node: "
                    + node.getId()
                    + ". Expected: " + requiredInputs
                    + ", Connected: " + connectedInputs
                );
            }
        }

        // Check for primary inputs
        if (inputCount == 0) {
            throw new IllegalStateException(
                "Circuit must contain at least one input"
            );
        }

        // Check for primary outputs
        if (outputCount == 0) {
            throw new IllegalStateException(
                "Circuit must contain at least one output"
            );
        }

        // Detect cycles and return execution order
        return sorter.sort(circuit);
    }
}
