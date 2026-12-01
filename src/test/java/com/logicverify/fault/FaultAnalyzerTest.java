
package com.logicverify.fault;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class FaultAnalyzerTest {

    private final FaultAnalyzer analyzer =
        new FaultAnalyzer();

    private Circuit createNandCircuit() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("B", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new AndGate())
        );

        circuit.addNode(
            new CircuitNode("G2", NodeType.GATE, new NotGate())
        );

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G1", 1));
        circuit.addConnection(new Connection("G1", "G2", 0));
        circuit.addConnection(new Connection("G2", "Y", 0));

        return circuit;
    }

    private List<Map<String, Boolean>> createInputs() {

        return List.of(
            Map.of("A", false, "B", false),
            Map.of("A", false, "B", true),
            Map.of("A", true, "B", false),
            Map.of("A", true, "B", true)
        );
    }

    @Test
    void testFaultGeneration() {

        List<Fault> faults =
            analyzer.generateFaults(createNandCircuit());

        assertEquals(15, faults.size());

        long gateFaults = faults.stream()
            .filter(f -> f.getNodeId().equals("G1"))
            .count();

        assertEquals(3, gateFaults);
    }

    @Test
    void testUniqueFaultGeneration() {

        List<Fault> faults =
            analyzer.generateFaults(createNandCircuit());

        Set<String> uniqueFaults = new HashSet<>();

        for (Fault fault : faults) {
            uniqueFaults.add(fault.toString());
        }

        assertEquals(faults.size(), uniqueFaults.size());
    }

    @Test
    void testSingleFaultDetection() {

        FaultDetectionResult result =
            analyzer.analyzeFault(
                createNandCircuit(),
                new Fault("G1", FaultType.STUCK_AT_0),
                createInputs()
            );

        assertTrue(result.isDetected());
        assertEquals(1, result.getDetectionCount());
        assertEquals(4, result.getTotalTestVectors());
        assertEquals(25.0, result.getDetectionRate(), 0.001);
    }

    @Test
    void testDetectingInputValues() {

        FaultDetectionResult result =
            analyzer.analyzeFault(
                createNandCircuit(),
                new Fault("G1", FaultType.STUCK_AT_0),
                createInputs()
            );

        assertEquals(
            Map.of("A", true, "B", true),
            result.getDetectingInputs().get(0)
        );
    }

    @Test
    void testUndetectedFault() {

        FaultDetectionResult result =
            analyzer.analyzeFault(
                createNandCircuit(),
                new Fault("G1", FaultType.STUCK_AT_1),
                List.of(Map.of("A", true, "B", true))
            );

        assertFalse(result.isDetected());
        assertEquals(0, result.getDetectionCount());
        assertEquals(0.0, result.getDetectionRate(), 0.001);
    }

    @Test
    void testLimitedFaultCoverage() {

        FaultCoverageReport report =
            analyzer.analyze(
                createNandCircuit(),
                List.of(Map.of("A", true, "B", true))
            );

        assertEquals(15, report.getTotalFaults());
        assertEquals(10, report.getDetectedFaults());
        assertEquals(5, report.getUndetectedFaults());

        assertEquals(
            66.6667,
            report.getFaultCoverage(),
            0.001
        );
    }

    @Test
    void testExhaustiveFaultCoverage() {

        FaultCoverageReport report =
            analyzer.analyzeAll(createNandCircuit());

        assertEquals(15, report.getTotalFaults());
        assertEquals(15, report.getDetectedFaults());
        assertEquals(0, report.getUndetectedFaults());

        assertEquals(
            100.0,
            report.getFaultCoverage(),
            0.001
        );
    }

    @Test
    void testUndetectableUnusedInputFaults() {

        Circuit circuit = createNandCircuit();

        circuit.addNode(
            new CircuitNode("C", NodeType.INPUT, null)
        );

        FaultCoverageReport report =
            analyzer.analyzeAll(circuit);

        assertEquals(18, report.getTotalFaults());
        assertEquals(15, report.getDetectedFaults());
        assertEquals(3, report.getUndetectedFaults());

        assertEquals(
            83.3333,
            report.getFaultCoverage(),
            0.001
        );

        assertTrue(
            report.getUndetectedResults().stream()
                .allMatch(result ->
                    result.getFault()
                        .getNodeId().equals("C")
                )
        );
    }

    @Test
    void testEmptyTestInputs() {

        assertThrows(
            IllegalArgumentException.class,
            () -> analyzer.analyze(
                createNandCircuit(),
                List.of()
            )
        );
    }

    @Test
    void testNullCircuit() {

        assertThrows(
            IllegalArgumentException.class,
            () -> analyzer.generateFaults(null)
        );
    }

    @Test
    void testImmutableCoverageReport() {

        FaultCoverageReport report =
            analyzer.analyzeAll(createNandCircuit());

        assertThrows(
            UnsupportedOperationException.class,
            () -> report.getResults().clear()
        );
    }

    @Test
    void testImmutableDetectingInputs() {

        FaultDetectionResult result =
            analyzer.analyzeFault(
                createNandCircuit(),
                new Fault("G1", FaultType.STUCK_AT_0),
                createInputs()
            );

        assertThrows(
            UnsupportedOperationException.class,
            () -> result.getDetectingInputs().clear()
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> result.getDetectingInputs()
                .get(0).put("A", false)
        );
    }
}
