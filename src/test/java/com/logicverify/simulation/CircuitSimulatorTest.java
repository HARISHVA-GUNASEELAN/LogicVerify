
package com.logicverify.simulation;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CircuitSimulatorTest {

    private final CircuitSimulator simulator =
        new CircuitSimulator();

    // Create an AND circuit
    private Circuit createAndCircuit() {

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
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G1", 1));
        circuit.addConnection(new Connection("G1", "Y", 0));

        return circuit;
    }

    // Create a NAND circuit using AND and NOT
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

    // Create a half-adder circuit
    private Circuit createHalfAdder() {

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
            new CircuitNode("G2", NodeType.GATE, new AndGate())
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

    @ParameterizedTest
    @CsvSource({
        "false, false, false",
        "false, true,  false",
        "true,  false, false",
        "true,  true,  true"
    })
    void testAndCircuit(
            boolean a, boolean b, boolean expected) {

        Map<String, Boolean> outputs = simulator.simulate(
            createAndCircuit(),
            Map.of("A", a, "B", b)
        );

        assertEquals(Map.of("Y", expected), outputs);
    }

    @ParameterizedTest
    @CsvSource({
        "false, false, true",
        "false, true,  true",
        "true,  false, true",
        "true,  true,  false"
    })
    void testNandCircuit(
            boolean a, boolean b, boolean expected) {

        Map<String, Boolean> outputs = simulator.simulate(
            createNandCircuit(),
            Map.of("A", a, "B", b)
        );

        assertEquals(Map.of("Y", expected), outputs);
    }

    @ParameterizedTest
    @CsvSource({
        "false, false, false, false",
        "false, true,  true,  false",
        "true,  false, true,  false",
        "true,  true,  false, true"
    })
    void testHalfAdder(
            boolean a,
            boolean b,
            boolean expectedSum,
            boolean expectedCarry) {

        Map<String, Boolean> outputs = simulator.simulate(
            createHalfAdder(),
            Map.of("A", a, "B", b)
        );

        assertEquals(
            Map.of(
                "SUM", expectedSum,
                "CARRY", expectedCarry
            ),
            outputs
        );
    }

    @Test
    void testMissingInput() {

        assertThrows(
            IllegalArgumentException.class,
            () -> simulator.simulate(
                createAndCircuit(),
                Map.of("A", true)
            )
        );
    }

    @Test
    void testInvalidInputNode() {

        assertThrows(
            IllegalArgumentException.class,
            () -> simulator.simulate(
                createAndCircuit(),
                Map.of(
                    "A", true,
                    "B", false,
                    "X", true
                )
            )
        );
    }

    @Test
    void testGateAsInput() {

        assertThrows(
            IllegalArgumentException.class,
            () -> simulator.simulate(
                createAndCircuit(),
                Map.of(
                    "A", true,
                    "B", true,
                    "G1", false
                )
            )
        );
    }

    @Test
    void testNullInputs() {

        assertThrows(
            IllegalArgumentException.class,
            () -> simulator.simulate(
                createAndCircuit(),
                null
            )
        );
    }

    @Test
    void testRepeatedSimulation() {

        Circuit circuit = createAndCircuit();

        Map<String, Boolean> first = simulator.simulate(
            circuit,
            Map.of("A", true, "B", true)
        );

        Map<String, Boolean> second = simulator.simulate(
            circuit,
            Map.of("A", false, "B", true)
        );

        assertEquals(Map.of("Y", true), first);
        assertEquals(Map.of("Y", false), second);
    }

    @Test
    void testInvalidCircuit() {

        Circuit circuit = new Circuit();

        assertThrows(
            IllegalStateException.class,
            () -> simulator.simulate(circuit, Map.of())
        );
    }
}
