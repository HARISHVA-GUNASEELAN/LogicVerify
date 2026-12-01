
package com.logicverify.fault;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FaultSimulatorTest {

    private final FaultSimulator simulator =
        new FaultSimulator();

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

    private Circuit createMaskingCircuit() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("B", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("C", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new AndGate())
        );

        circuit.addNode(
            new CircuitNode("G2", NodeType.GATE, new AndGate())
        );

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G1", 1));
        circuit.addConnection(new Connection("G1", "G2", 0));
        circuit.addConnection(new Connection("C", "G2", 1));
        circuit.addConnection(new Connection("G2", "Y", 0));

        return circuit;
    }

    @Test
    void testNormalSimulation() {

        Map<String, Boolean> result =
            simulator.simulateNormal(
                createNandCircuit(),
                Map.of("A", true, "B", true)
            );

        assertFalse(result.get("Y"));
    }

    @Test
    void testStuckAtZeroPropagation() {

        Map<String, Boolean> result =
            simulator.simulateFaulty(
                createNandCircuit(),
                Map.of("A", true, "B", true),
                new Fault("G1", FaultType.STUCK_AT_0)
            );

        assertTrue(result.get("Y"));
    }

    @Test
    void testStuckAtOnePropagation() {

        Map<String, Boolean> result =
            simulator.simulateFaulty(
                createNandCircuit(),
                Map.of("A", false, "B", true),
                new Fault("G1", FaultType.STUCK_AT_1)
            );

        assertFalse(result.get("Y"));
    }

    @Test
    void testBitFlipPropagation() {

        Map<String, Boolean> result =
            simulator.simulateFaulty(
                createNandCircuit(),
                Map.of("A", true, "B", true),
                new Fault("G1", FaultType.BIT_FLIP)
            );

        assertTrue(result.get("Y"));
    }

    @Test
    void testInputNodeFault() {

        Map<String, Boolean> result =
            simulator.simulateFaulty(
                createNandCircuit(),
                Map.of("A", true, "B", true),
                new Fault("A", FaultType.STUCK_AT_0)
            );

        assertTrue(result.get("Y"));
    }

    @Test
    void testOutputNodeFault() {

        Map<String, Boolean> result =
            simulator.simulateFaulty(
                createNandCircuit(),
                Map.of("A", true, "B", true),
                new Fault("Y", FaultType.STUCK_AT_1)
            );

        assertTrue(result.get("Y"));
    }

    @Test
    void testFaultMasking() {

        Circuit circuit = createMaskingCircuit();

        Map<String, Boolean> inputs =
            Map.of("A", true, "B", true, "C", false);

        Map<String, Boolean> normal =
            simulator.simulateNormal(circuit, inputs);

        Map<String, Boolean> faulty =
            simulator.simulateFaulty(
                circuit,
                inputs,
                new Fault("G1", FaultType.STUCK_AT_0)
            );

        assertFalse(normal.get("Y"));
        assertEquals(normal, faulty);
    }

    @Test
    void testUnmaskedFault() {

        Circuit circuit = createMaskingCircuit();

        Map<String, Boolean> inputs =
            Map.of("A", true, "B", true, "C", true);

        Map<String, Boolean> normal =
            simulator.simulateNormal(circuit, inputs);

        Map<String, Boolean> faulty =
            simulator.simulateFaulty(
                circuit,
                inputs,
                new Fault("G1", FaultType.STUCK_AT_0)
            );

        assertTrue(normal.get("Y"));
        assertFalse(faulty.get("Y"));
        assertNotEquals(normal, faulty);
    }

    @Test
    void testCircuitIntegrity() {

        Circuit circuit = createNandCircuit();

        Map<String, Boolean> inputs =
            Map.of("A", true, "B", true);

        Map<String, Boolean> before =
            simulator.simulateNormal(circuit, inputs);

        simulator.simulateFaulty(
            circuit,
            inputs,
            new Fault("G1", FaultType.BIT_FLIP)
        );

        Map<String, Boolean> after =
            simulator.simulateNormal(circuit, inputs);

        assertEquals(before, after);
        assertEquals(5, circuit.getNodeCount());
        assertEquals(4, circuit.getConnectionCount());
    }

    @Test
    void testInvalidFaultLocation() {

        assertThrows(
            IllegalArgumentException.class,
            () -> simulator.simulateFaulty(
                createNandCircuit(),
                Map.of("A", true, "B", true),
                new Fault("INVALID", FaultType.BIT_FLIP)
            )
        );
    }

    @Test
    void testNullFault() {

        assertThrows(
            IllegalArgumentException.class,
            () -> simulator.simulateFaulty(
                createNandCircuit(),
                Map.of("A", true, "B", true),
                null
            )
        );
    }
}
