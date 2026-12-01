
package com.logicverify.verification;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CircuitVerifierTest {

    private final CircuitVerifier verifier =
        new CircuitVerifier();

    // Create a configurable half-adder circuit
    private Circuit createHalfAdder(LogicGate carryGate) {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("B", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new XorGate())
        );

        circuit.addNode(
            new CircuitNode("G2", NodeType.GATE, carryGate)
        );

        circuit.addNode(
            new CircuitNode("SUM", NodeType.OUTPUT, null)
        );

        circuit.addNode(
            new CircuitNode("CARRY", NodeType.OUTPUT, null)
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G1", 1));

        circuit.addConnection(new Connection("A", "G2", 0));
        circuit.addConnection(new Connection("B", "G2", 1));

        circuit.addConnection(new Connection("G1", "SUM", 0));
        circuit.addConnection(new Connection("G2", "CARRY", 0));

        return circuit;
    }

    // Create reference test vectors
    private List<TestVector> createTestVectors() {

        return List.of(

            new TestVector(
                "TV001",
                Map.of("A", false, "B", false),
                Map.of("SUM", false, "CARRY", false)
            ),

            new TestVector(
                "TV002",
                Map.of("A", false, "B", true),
                Map.of("SUM", true, "CARRY", false)
            ),

            new TestVector(
                "TV003",
                Map.of("A", true, "B", false),
                Map.of("SUM", true, "CARRY", false)
            ),

            new TestVector(
                "TV004",
                Map.of("A", true, "B", true),
                Map.of("SUM", false, "CARRY", true)
            )
        );
    }

    @Test
    void testSuccessfulVerification() {

        Circuit circuit = createHalfAdder(new AndGate());

        TestVector vector = createTestVectors().get(0);

        VerificationResult result =
            verifier.verify(circuit, vector);

        assertTrue(result.isPassed());
        assertEquals("PASS", result.getStatus());
        assertEquals(0, result.getMismatchCount());
        assertTrue(result.getMismatches().isEmpty());
    }

    @Test
    void testFailedVerification() {

        Circuit circuit = createHalfAdder(new OrGate());

        TestVector vector = createTestVectors().get(1);

        VerificationResult result =
            verifier.verify(circuit, vector);

        assertFalse(result.isPassed());
        assertEquals("FAIL", result.getStatus());
        assertEquals(1, result.getMismatchCount());
    }

    @Test
    void testMismatchDetails() {

        Circuit circuit = createHalfAdder(new OrGate());

        VerificationResult result = verifier.verify(
            circuit,
            createTestVectors().get(1)
        );

        OutputMismatch mismatch =
            result.getMismatches().get(0);

        assertEquals("CARRY", mismatch.getOutputId());
        assertFalse(mismatch.getExpected());
        assertTrue(mismatch.getActual());
    }

    @Test
    void testMultipleOutputMismatches() {

        TestVector vector = new TestVector(
            "TV001",
            Map.of("A", true, "B", true),
            Map.of("SUM", false, "CARRY", true)
        );

        VerificationResult result =
            new VerificationResult(
                vector,
                Map.of("SUM", true, "CARRY", false)
            );

        assertFalse(result.isPassed());
        assertEquals(2, result.getMismatchCount());
    }

    @Test
    void testCorrectCircuitBatchVerification() {

        Circuit circuit = createHalfAdder(new AndGate());

        List<VerificationResult> results =
            verifier.verifyAll(circuit, createTestVectors());

        assertEquals(4, results.size());

        assertTrue(
            results.stream()
                .allMatch(VerificationResult::isPassed)
        );
    }

    @Test
    void testIncorrectCircuitBatchVerification() {

        Circuit circuit = createHalfAdder(new OrGate());

        List<VerificationResult> results =
            verifier.verifyAll(circuit, createTestVectors());

        long passed = results.stream()
            .filter(VerificationResult::isPassed)
            .count();

        assertEquals(4, results.size());
        assertEquals(2, passed);
        assertEquals(2, results.size() - passed);
    }

    @Test
    void testInvalidExpectedOutputId() {

        Circuit circuit = createHalfAdder(new AndGate());

        TestVector vector = new TestVector(
            "TV001",
            Map.of("A", true, "B", true),
            Map.of("INVALID", true)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> verifier.verify(circuit, vector)
        );
    }

    @Test
    void testMissingExpectedOutput() {

        Circuit circuit = createHalfAdder(new AndGate());

        TestVector vector = new TestVector(
            "TV001",
            Map.of("A", true, "B", true),
            Map.of("SUM", false)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> verifier.verify(circuit, vector)
        );
    }

    @Test
    void testMissingInput() {

        Circuit circuit = createHalfAdder(new AndGate());

        TestVector vector = new TestVector(
            "TV001",
            Map.of("A", true),
            Map.of("SUM", false, "CARRY", true)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> verifier.verify(circuit, vector)
        );
    }

    @Test
    void testNullCircuit() {

        assertThrows(
            IllegalArgumentException.class,
            () -> verifier.verify(
                null,
                createTestVectors().get(0)
            )
        );
    }

    @Test
    void testNullTestVector() {

        Circuit circuit = createHalfAdder(new AndGate());

        assertThrows(
            IllegalArgumentException.class,
            () -> verifier.verify(circuit, null)
        );
    }

    @Test
    void testEmptyTestVectorList() {

        Circuit circuit = createHalfAdder(new AndGate());

        assertThrows(
            IllegalArgumentException.class,
            () -> verifier.verifyAll(circuit, List.of())
        );
    }

    @Test
    void testImmutableTestVector() {

        TestVector vector = createTestVectors().get(0);

        assertThrows(
            UnsupportedOperationException.class,
            () -> vector.getInputs().put("A", true)
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> vector.getExpectedOutputs().put("SUM", true)
        );
    }

    @Test
    void testImmutableVerificationResult() {

        VerificationResult result = verifier.verify(
            createHalfAdder(new OrGate()),
            createTestVectors().get(1)
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> result.getActualOutputs().put("SUM", false)
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> result.getMismatches().clear()
        );
    }

    @Test
    void testInvalidTestVectorId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new TestVector(
                "",
                Map.of("A", true),
                Map.of("Y", false)
            )
        );
    }

    @Test
    void testInvalidOutputMismatch() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new OutputMismatch("Y", true, true)
        );
    }
}
