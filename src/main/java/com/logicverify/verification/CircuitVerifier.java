
package com.logicverify.verification;

import com.logicverify.circuit.*;
import com.logicverify.simulation.CircuitSimulator;

import java.util.*;

public class CircuitVerifier {

    private final CircuitSimulator simulator =
        new CircuitSimulator();

    // Verify a single test vector
    public VerificationResult verify(
            Circuit circuit,
            TestVector testVector) {

        if (circuit == null) {
            throw new IllegalArgumentException(
                "Circuit cannot be null"
            );
        }

        if (testVector == null) {
            throw new IllegalArgumentException(
                "Test vector cannot be null"
            );
        }

        // Identify circuit output nodes
        Set<String> outputIds = new LinkedHashSet<>();

        for (CircuitNode node : circuit.getNodes()) {

            if (node.getType() == NodeType.OUTPUT) {
                outputIds.add(node.getId());
            }
        }

        // Validate expected output IDs
        if (!outputIds.equals(
                testVector.getExpectedOutputs().keySet())) {

            throw new IllegalArgumentException(
                "Expected output IDs must match circuit outputs"
            );
        }

        // Execute circuit simulation
        Map<String, Boolean> actualOutputs =
            simulator.simulate(
                circuit,
                testVector.getInputs()
            );

        // Compare and return verification result
        return new VerificationResult(
            testVector,
            actualOutputs
        );
    }

    // Verify multiple test vectors
    public List<VerificationResult> verifyAll(
            Circuit circuit,
            List<TestVector> testVectors) {

        if (circuit == null) {
            throw new IllegalArgumentException(
                "Circuit cannot be null"
            );
        }

        if (testVectors == null || testVectors.isEmpty()) {

            throw new IllegalArgumentException(
                "Test vector list cannot be empty"
            );
        }

        List<VerificationResult> results =
            new ArrayList<>();

        for (TestVector vector : testVectors) {

            results.add(
                verify(circuit, vector)
            );
        }

        return List.copyOf(results);
    }
}
