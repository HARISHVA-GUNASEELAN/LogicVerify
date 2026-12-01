
package com.logicverify.fault;

import com.logicverify.circuit.Circuit;
import com.logicverify.simulation.CircuitSimulator;

import java.util.Map;

public class FaultSimulator {

    private final CircuitSimulator simulator =
        new CircuitSimulator();

    public Map<String, Boolean> simulateNormal(
            Circuit circuit,
            Map<String, Boolean> inputs) {

        return simulator.simulate(circuit, inputs);
    }

    public Map<String, Boolean> simulateFaulty(
            Circuit circuit,
            Map<String, Boolean> inputs,
            Fault fault) {

        if (fault == null) {
            throw new IllegalArgumentException(
                "Fault cannot be null"
            );
        }

        return simulator.simulate(
            circuit,
            inputs,
            fault
        );
    }
}
