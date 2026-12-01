
package com.logicverify.report;

import com.logicverify.circuit.*;
import com.logicverify.gates.AndGate;
import com.logicverify.verification.*;
import com.logicverify.fault.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    private final ReportGenerator generator =
        new ReportGenerator();

    private Circuit createAndCircuit() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("I1", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("I2", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode(
                "G1",
                NodeType.GATE,
                new AndGate()
            )
        );

        circuit.addNode(
            new CircuitNode("O1", NodeType.OUTPUT, null)
        );

        circuit.addConnection(
            new Connection("I1", "G1", 0)
        );

        circuit.addConnection(
            new Connection("I2", "G1", 1)
        );

        circuit.addConnection(
            new Connection("G1", "O1", 0)
        );

        return circuit;
    }

    private VerificationResult createResult(
            boolean expected,
            boolean actual) {

        TestVector vector = new TestVector(
            "TV001",
            Map.of("I1", true, "I2", true),
            Map.of("O1", expected)
        );

        return new VerificationResult(
            vector,
            Map.of("O1", actual)
        );
    }

    @Test
    void shouldGenerateCircuitSummary() {

        String report = generator.generateTextReport(
            createAndCircuit(),
            List.of(),
            null
        );

        assertTrue(report.contains("Total Nodes: 4"));

        assertTrue(report.contains("Logic Gates: 1"));

        assertTrue(report.contains("Connections: 3"));
    }

    @Test
    void shouldGeneratePassingVerificationReport() {

        String report = generator.generateTextReport(
            createAndCircuit(),
            List.of(createResult(true, true)),
            null
        );

        assertTrue(
            report.contains("Overall Status: PASS")
        );

        assertTrue(
            report.contains("Pass Rate: 100.00%")
        );
    }

    @Test
    void shouldGenerateFailingVerificationReport() {

        String report = generator.generateTextReport(
            createAndCircuit(),
            List.of(createResult(true, false)),
            null
        );

        assertTrue(
            report.contains("Overall Status: FAIL")
        );

        assertTrue(report.contains("Mismatch:"));
    }

    @Test
    void shouldGenerateFaultCoverageReport() {

        Circuit circuit = createAndCircuit();

        FaultCoverageReport faultReport =
            new FaultAnalyzer().analyzeAll(circuit);

        String report = generator.generateTextReport(
            circuit,
            List.of(),
            faultReport
        );

        assertTrue(
            report.contains("Total Faults: 12")
        );

        assertTrue(
            report.contains("Fault Coverage: 100.00%")
        );
    }

    @Test
    void shouldHandleMissingAnalysisResults() {

        String report = generator.generateTextReport(
            createAndCircuit(),
            List.of(),
            null
        );

        assertTrue(
            report.contains("Verification not performed")
        );

        assertTrue(
            report.contains("Fault analysis not performed")
        );
    }

    @Test
    void shouldGenerateVerificationCsv() {

        String csv =
            generator.generateVerificationCsv(
                List.of(createResult(true, false))
            );

        assertTrue(csv.contains("\"Test ID\""));

        assertTrue(csv.contains("\"TV001\""));

        assertTrue(csv.contains("\"FAIL\""));
    }

    @Test
    void shouldGenerateFaultCsv() {

        FaultCoverageReport report =
            new FaultAnalyzer().analyzeAll(
                createAndCircuit()
            );

        String csv = generator.generateFaultCsv(
            report
        );

        assertTrue(csv.contains("\"Node ID\""));

        assertTrue(csv.contains("\"STUCK_AT_0\""));

        assertTrue(csv.contains("\"DETECTED\""));
    }

    @Test
    void shouldEscapeEmbeddedQuotesInCsv() {

        TestVector vector = new TestVector(
            "TV\"001",
            Map.of("I1", true),
            Map.of("O1", true)
        );

        VerificationResult result =
            new VerificationResult(
                vector,
                Map.of("O1", true)
            );

        String csv =
            generator.generateVerificationCsv(
                List.of(result)
            );

        assertTrue(
            csv.contains("\"TV\"\"001\"")
        );
    }

    @Test
    void shouldRejectNullCircuit() {

        assertThrows(
            IllegalArgumentException.class,
            () -> generator.generateTextReport(
                null,
                List.of(),
                null
            )
        );
    }

    @Test
    void shouldRejectEmptyVerificationCsv() {

        assertThrows(
            IllegalArgumentException.class,
            () -> generator.generateVerificationCsv(
                List.of()
            )
        );
    }

    @Test
    void shouldRejectNullFaultReport() {

        assertThrows(
            IllegalArgumentException.class,
            () -> generator.generateFaultCsv(null)
        );
    }
}
