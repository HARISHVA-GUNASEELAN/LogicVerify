
package com.logicverify.simulation;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CircuitValidatorTest {

    private final CircuitValidator validator =
        new CircuitValidator();

    private Circuit createValidCircuit() {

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

    @Test
    void testValidCircuit() {

        Circuit circuit = createValidCircuit();

        List<String> order = validator.validate(circuit);

        assertEquals(4, order.size());

        assertTrue(order.indexOf("A") < order.indexOf("G1"));
        assertTrue(order.indexOf("B") < order.indexOf("G1"));
        assertTrue(order.indexOf("G1") < order.indexOf("Y"));
    }

    @Test
    void testNullCircuit() {

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(null)
        );
    }

    @Test
    void testEmptyCircuit() {

        Circuit circuit = new Circuit();

        assertThrows(
            IllegalStateException.class,
            () -> validator.validate(circuit)
        );
    }

    @Test
    void testMissingPrimaryInput() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new NotGate())
        );

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addConnection(new Connection("G1", "G1", 0));
        circuit.addConnection(new Connection("G1", "Y", 0));

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> validator.validate(circuit)
        );

        assertEquals(
            "Circuit must contain at least one input",
            exception.getMessage()
        );
    }

    @Test
    void testMissingPrimaryOutput() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> validator.validate(circuit)
        );

        assertEquals(
            "Circuit must contain at least one output",
            exception.getMessage()
        );
    }

    @Test
    void testIncompleteGateConnections() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new AndGate())
        );

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("G1", "Y", 0));

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> validator.validate(circuit)
        );

        assertTrue(
            exception.getMessage().contains(
                "Incomplete connections for node: G1"
            )
        );
    }

    @Test
    void testDisconnectedOutput() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> validator.validate(circuit)
        );

        assertTrue(
            exception.getMessage().contains(
                "Incomplete connections for node: Y"
            )
        );
    }

    @Test
    void testCircularDependency() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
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
        circuit.addConnection(new Connection("G2", "G1", 1));
        circuit.addConnection(new Connection("G1", "G2", 0));
        circuit.addConnection(new Connection("G2", "Y", 0));

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> validator.validate(circuit)
        );

        assertEquals(
            "Cycle detected in the circuit",
            exception.getMessage()
        );
    }
}
