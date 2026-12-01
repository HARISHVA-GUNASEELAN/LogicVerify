
package com.logicverify.simulation;

import com.logicverify.circuit.*;
import com.logicverify.fault.*;

import java.util.*;

public class CircuitSimulator {

    private final CircuitValidator validator =
        new CircuitValidator();

    private final FaultInjector injector =
        new FaultInjector();

    // Normal simulation
    public Map<String, Boolean> simulate(
            Circuit circuit,
            Map<String, Boolean> inputs) {

        return simulate(circuit, inputs, null);
    }

    // Fault-enabled simulation
    public Map<String, Boolean> simulate(
            Circuit circuit,
            Map<String, Boolean> inputs,
            Fault fault) {

        List<String> order =
            validator.validate(circuit);

        if (inputs == null) {
            throw new IllegalArgumentException(
                "Input values cannot be null"
            );
        }

        // Validate fault location
        if (fault != null &&
                circuit.getNode(fault.getNodeId()) == null) {

            throw new IllegalArgumentException(
                "Invalid fault node: " + fault.getNodeId()
            );
        }

        // Validate input IDs
        for (String id : inputs.keySet()) {

            CircuitNode node = circuit.getNode(id);

            if (node == null ||
                    node.getType() != NodeType.INPUT) {

                throw new IllegalArgumentException(
                    "Invalid input node: " + id
                );
            }
        }

        Map<String, Boolean> values = new HashMap<>();

        Map<String, Boolean> outputs =
            new LinkedHashMap<>();

        // Evaluate nodes in topological order
        for (String id : order) {

            CircuitNode node = circuit.getNode(id);

            boolean result;

            switch (node.getType()) {

                case INPUT -> {

                    if (inputs.get(id) == null) {
                        throw new IllegalArgumentException(
                            "Missing input value for: " + id
                        );
                    }

                    result = inputs.get(id);
                }

                case GATE -> {

                    boolean[] gateInputs =
                        new boolean[node.getInputCount()];

                    for (Connection connection :
                            circuit.getIncomingConnections(id)) {

                        String sourceId =
                            connection.getSourceId();

                        int pin = connection.getInputPin();

                        gateInputs[pin] =
                            values.get(sourceId);
                    }

                    result = node.getGate()
                        .evaluate(gateInputs);
                }

                case OUTPUT -> {

                    Connection connection =
                        circuit.getIncomingConnections(id).get(0);

                    result = values.get(
                        connection.getSourceId()
                    );
                }

                default -> throw new IllegalStateException(
                    "Unsupported node type"
                );
            }

            // Apply fault before storing the signal
            result = injector.applyFault(id, result, fault);

            values.put(id, result);

            // Store primary output values
            if (node.getType() == NodeType.OUTPUT) {
                outputs.put(id, result);
            }
        }

        return outputs;
    }
}
