
package com.logicverify.simulation;

import com.logicverify.circuit.*;

import java.util.*;

public class TruthTableGenerator {

    private final CircuitSimulator simulator =
        new CircuitSimulator();

    private final CircuitValidator validator =
        new CircuitValidator();

    private static final int MAX_INPUTS = 16;

    public List<TruthTableRow> generate(Circuit circuit) {

        // Validate the circuit
        validator.validate(circuit);

        // Identify primary input nodes
        List<String> inputIds = new ArrayList<>();

        for (CircuitNode node : circuit.getNodes()) {

            if (node.getType() == NodeType.INPUT) {
                inputIds.add(node.getId());
            }
        }

        int n = inputIds.size();

        // Prevent excessively large truth tables
        if (n > MAX_INPUTS) {
            throw new IllegalArgumentException(
                "Truth table supports a maximum of "
                + MAX_INPUTS + " inputs"
            );
        }

        int totalCombinations = 1 << n;

        List<TruthTableRow> truthTable =
            new ArrayList<>();

        // Generate all binary combinations
        for (int i = 0; i < totalCombinations; i++) {

            Map<String, Boolean> inputs =
                new LinkedHashMap<>();

            for (int j = 0; j < n; j++) {

                boolean value =
                    ((i >> (n - j - 1)) & 1) == 1;

                inputs.put(inputIds.get(j), value);
            }

            // Simulate the circuit
            Map<String, Boolean> outputs =
                simulator.simulate(circuit, inputs);

            // Store the truth table row
            truthTable.add(
                new TruthTableRow(inputs, outputs)
            );
        }

        return truthTable;
    }
}
