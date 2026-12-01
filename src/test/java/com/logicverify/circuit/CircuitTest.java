
package com.logicverify.circuit;

import com.logicverify.gates.AndGate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CircuitTest {

    private Circuit circuit;

    @BeforeEach
    void setUp() {

        circuit = new Circuit();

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
    }

    @Test
    void testNodeCreation() {
        assertEquals(4, circuit.getNodeCount());
        assertNotNull(circuit.getNode("G1"));
    }

    @Test
    void testValidConnections() {

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G1", 1));
        circuit.addConnection(new Connection("G1", "Y", 0));

        assertEquals(3, circuit.getConnectionCount());
        assertEquals(2,
            circuit.getIncomingConnections("G1").size());
        assertEquals(1,
            circuit.getOutgoingConnections("G1").size());
    }

    @Test
    void testDuplicateNode() {

        assertThrows(
            IllegalArgumentException.class,
            () -> circuit.addNode(
                new CircuitNode("A", NodeType.INPUT, null)
            )
        );
    }

    @Test
    void testNonexistentNode() {

        assertThrows(
            IllegalArgumentException.class,
            () -> circuit.addConnection(
                new Connection("X", "G1", 0)
            )
        );
    }

    @Test
    void testInvalidInputPin() {

        assertThrows(
            IllegalArgumentException.class,
            () -> circuit.addConnection(
                new Connection("A", "G1", 2)
            )
        );
    }

    @Test
    void testDuplicateInputPin() {

        circuit.addConnection(
            new Connection("A", "G1", 0)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> circuit.addConnection(
                new Connection("B", "G1", 0)
            )
        );
    }

    @Test
    void testConnectionToInputNode() {

        assertThrows(
            IllegalArgumentException.class,
            () -> circuit.addConnection(
                new Connection("B", "A", 0)
            )
        );
    }

    @Test
    void testConnectionFromOutputNode() {

        assertThrows(
            IllegalArgumentException.class,
            () -> circuit.addConnection(
                new Connection("Y", "G1", 0)
            )
        );
    }

    @Test
    void testFanOut() {

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("A", "G1", 1));

        assertEquals(2,
            circuit.getOutgoingConnections("A").size());
    }
}
