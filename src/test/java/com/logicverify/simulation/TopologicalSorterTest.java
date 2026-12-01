
package com.logicverify.simulation;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TopologicalSorterTest {

    private final TopologicalSorter sorter =
        new TopologicalSorter();

    @Test
    void testValidCircuit() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("Y", NodeType.OUTPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G2", NodeType.GATE, new NotGate())
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new AndGate())
        );

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("B", NodeType.INPUT, null)
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G1", 1));
        circuit.addConnection(new Connection("G1", "G2", 0));
        circuit.addConnection(new Connection("G2", "Y", 0));

        List<String> order = sorter.sort(circuit);

        assertEquals(5, order.size());

        assertTrue(order.indexOf("A") < order.indexOf("G1"));
        assertTrue(order.indexOf("B") < order.indexOf("G1"));
        assertTrue(order.indexOf("G1") < order.indexOf("G2"));
        assertTrue(order.indexOf("G2") < order.indexOf("Y"));
    }

    @Test
    void testCircularDependency() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new NotGate())
        );

        circuit.addNode(
            new CircuitNode("G2", NodeType.GATE, new NotGate())
        );

        circuit.addConnection(new Connection("G1", "G2", 0));
        circuit.addConnection(new Connection("G2", "G1", 0));

        assertThrows(
            IllegalStateException.class,
            () -> sorter.sort(circuit)
        );
    }

    @Test
    void testSelfLoop() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new NotGate())
        );

        circuit.addConnection(
            new Connection("G1", "G1", 0)
        );

        assertThrows(
            IllegalStateException.class,
            () -> sorter.sort(circuit)
        );
    }

    @Test
    void testDisconnectedGraph() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("B", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new NotGate())
        );

        circuit.addNode(
            new CircuitNode("G2", NodeType.GATE, new NotGate())
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("B", "G2", 0));

        List<String> order = sorter.sort(circuit);

        assertEquals(4, order.size());

        assertTrue(order.indexOf("A") < order.indexOf("G1"));
        assertTrue(order.indexOf("B") < order.indexOf("G2"));
    }

    @Test
    void testEmptyCircuit() {

        Circuit circuit = new Circuit();

        assertTrue(sorter.sort(circuit).isEmpty());
    }

    @Test
    void testSingleNode() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        assertEquals(
            List.of("A"),
            sorter.sort(circuit)
        );
    }

    @Test
    void testMultipleConnectionsBetweenNodes() {

        Circuit circuit = new Circuit();

        circuit.addNode(
            new CircuitNode("A", NodeType.INPUT, null)
        );

        circuit.addNode(
            new CircuitNode("G1", NodeType.GATE, new AndGate())
        );

        circuit.addConnection(new Connection("A", "G1", 0));
        circuit.addConnection(new Connection("A", "G1", 1));

        assertEquals(
            List.of("A", "G1"),
            sorter.sort(circuit)
        );
    }
}
