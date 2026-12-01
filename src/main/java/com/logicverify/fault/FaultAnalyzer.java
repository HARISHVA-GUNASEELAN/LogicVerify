
package com.logicverify.fault;

import com.logicverify.circuit.*;
import com.logicverify.simulation.*;

import java.util.*;

public class FaultAnalyzer {

    private final FaultSimulator simulator =
        new FaultSimulator();

    private final TruthTableGenerator generator =
        new TruthTableGenerator();

    // Generate all possible single-node faults
    public List<Fault> generateFaults(Circuit circuit) {

        if (circuit == null) {
            throw new IllegalArgumentException(
                "Circuit cannot be null"
            );
        }

        List<Fault> faults = new ArrayList<>();

        for (CircuitNode node : circuit.getNodes()) {

            for (FaultType type : FaultType.values()) {

                faults.add(
                    new Fault(node.getId(), type)
                );
            }
        }

        return List.copyOf(faults);
    }

    // Analyze a single fault using supplied test inputs
    public FaultDetectionResult analyzeFault(
            Circuit circuit,
            Fault fault,
            List<Map<String, Boolean>> testInputs) {

        if (fault == null) {
            throw new IllegalArgumentException(
                "Fault cannot be null"
            );
        }

        if (testInputs == null || testInputs.isEmpty()) {

            throw new IllegalArgumentException(
                "Test inputs cannot be empty"
            );
        }

        List<Map<String, Boolean>> detectingInputs =
            new ArrayList<>();

        for (Map<String, Boolean> inputs : testInputs) {

            Map<String, Boolean> normalOutputs =
                simulator.simulateNormal(circuit, inputs);

            Map<String, Boolean> faultyOutputs =
                simulator.simulateFaulty(
                    circuit,
                    inputs,
                    fault
                );

            if (!normalOutputs.equals(faultyOutputs)) {

                detectingInputs.add(inputs);
            }
        }

        return new FaultDetectionResult(
            fault,
            testInputs.size(),
            detectingInputs
        );
    }

    // Analyze all faults using supplied test inputs
    public FaultCoverageReport analyze(
            Circuit circuit,
            List<Map<String, Boolean>> testInputs) {

        if (testInputs == null || testInputs.isEmpty()) {

            throw new IllegalArgumentException(
                "Test inputs cannot be empty"
            );
        }

        List<Fault> faults = generateFaults(circuit);

        List<FaultDetectionResult> results =
            new ArrayList<>();

        for (Fault fault : faults) {

            results.add(
                analyzeFault(circuit, fault, testInputs)
            );
        }

        return new FaultCoverageReport(results);
    }

    // Exhaustive fault analysis
    public FaultCoverageReport analyzeAll(Circuit circuit) {

        List<TruthTableRow> truthTable =
            generator.generate(circuit);

        List<Map<String, Boolean>> testInputs =
            new ArrayList<>();

        for (TruthTableRow row : truthTable) {

            testInputs.add(row.getInputs());
        }

        return analyze(circuit, testInputs);
    }
}
