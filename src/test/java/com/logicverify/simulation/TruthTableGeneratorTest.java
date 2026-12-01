
package com.logicverify.simulation;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TruthTableGeneratorTest {

    private final TruthTableGenerator generator =
        new TruthTableGenerator();

    // Create a full-adder circuit
    private Circuit createFullAdder() {

        Circuit circuit = new Circuit();

        // Primary inputs
        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("B", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("CIN", NodeType.INPUT, null)
        );

        // Logic gates
        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new XorGate())
        );

        circuit.addNode(
            new CircuitNode("G2", NodeType.GATE, new XorGate())
        );

        circuit.addNode(
            new CircuitNode("G3", NodeType.GATE, new AndGate())
        );

        circuit.addNode(
            new CircuitNode("G4", NodeType.GATE, new AndGate())
        );

        circuit.addNode(
            new CircuitNode("G5", NodeType.GATE, new OrGate())
        );

        // Primary outputs
        circuit.addNode(
            new CircuitNode("SUM", NodeType.OUTPUT, null)
        );

        circuit.addNode(
            new CircuitNode("COUT", NodeType.OUTPUT, null)
        );

        // First XOR gate
        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G1", 1));

        // Second XOR gate
        circuit.addConnection(new Connection("G1", "G2", 0));
        circuit.addConnection(new Connection("CIN", "G2", 1));

        // First AND gate
        circuit.addConnection(new Connection("A", "G3", 0));
        circuit.addConnection(new Connection("B", "G3", 1));

        // Second AND gate
        circuit.addConnection(new Connection("G1", "G4", 0));
        circuit.addConnection(new Connection("CIN", "G4", 1));

        // OR gate
        circuit.addConnection(new Connection("G3", "G5", 0));
        circuit.addConnection(new Connection("G4", "G5", 1));

        // Output connections
        circuit.addConnection(new Connection("G2", "SUM", 0));
        circuit.addConnection(new Connection("G5", "COUT", 0));

        return circuit;
    }

    @Test
    void testTotalCombinations() {

        List<TruthTableRow> rows =
            generator.generate(createFullAdder());

        assertEquals(8, rows.size());
    }

    @Test
    void testUniqueInputCombinations() {

        List<TruthTableRow> rows =
            generator.generate(createFullAdder());

        Set<Map<String, Boolean>> combinations =
            new HashSet<>();

        for (TruthTableRow row : rows) {
            combinations.add(row.getInputs());
        }

        assertEquals(8, combinations.size());
    }

    @Test
    void testFullAdderOutputs() {

        List<TruthTableRow> rows =
            generator.generate(createFullAdder());

        for (TruthTableRow row : rows) {

            boolean a = row.getInputs().get("A");
            boolean b = row.getInputs().get("B");
            boolean cin = row.getInputs().get("CIN");

            int total = (a ? 1 : 0)
                      + (b ? 1 : 0)
                      + (cin ? 1 : 0);

            boolean expectedSum = total % 2 == 1;
            boolean expectedCarry = total >= 2;

            assertEquals(
                Map.of(
                    "SUM", expectedSum,
                    "COUT", expectedCarry
                ),
                row.getOutputs(),
                "Incorrect output for " + row.getInputs()
            );
        }
    }

    @Test
    void testCombinationOrder() {

        List<TruthTableRow> rows =
            generator.generate(createFullAdder());

        for (int i = 0; i < 8; i++) {

            Map<String, Boolean> expected = Map.of(
                "A", ((i >> 2) & 1) == 1,
                "B", ((i >> 1) & 1) == 1,
                "CIN", (i & 1) == 1
            );

            assertEquals(expected, rows.get(i).getInputs());
        }
    }

    @Test
    void testImmutableTruthTableRow() {

        TruthTableRow row = new TruthTableRow(
            Map.of("A", true),
            Map.of("Y", false)
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> row.getInputs().put("A", false)
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> row.getOutputs().put("Y", true)
        );
    }

    @Test
    void testDefensiveCopy() {

        Map<String, Boolean> inputs = new HashMap<>();
        Map<String, Boolean> outputs = new HashMap<>();

        inputs.put("A", true);
        outputs.put("Y", false);

        TruthTableRow row =
            new TruthTableRow(inputs, outputs);

        inputs.put("A", false);
        outputs.put("Y", true);

        assertEquals(
            Map.of("A", true),
            row.getInputs()
        );

        assertEquals(
            Map.of("Y", false),
            row.getOutputs()
        );
    }

    @Test
    void testInvalidCircuit() {

        assertThrows(
            IllegalStateException.class,
            () -> generator.generate(new Circuit())
        );
    }

    @Test
    void testMaximumInputLimit() {

        Circuit circuit = new Circuit();

        for (int i = 0; i < 17; i++) {

            circuit.addNode(
                new CircuitNode(
                    "I" + i,
                    NodeType.INPUT,
                    null
                )
            );
        }

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addConnection(
            new Connection("I0", "Y", 0)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> generator.generate(circuit)
        );
    }

    @Test
    void testSingleInputCircuit() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new NotGate())
        );

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("G1", "Y", 0));

        List<TruthTableRow> rows =
            generator.generate(circuit);

        assertEquals(2, rows.size());

        assertEquals(
            Map.of("Y", true),
            rows.get(0).getOutputs()
        );

        assertEquals(
            Map.of("Y", false),
            rows.get(1).getOutputs()
        );
    }
}
