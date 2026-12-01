package com.logicverify.circuit;

import java.util.*;

public class Circuit {

    private final Map<String, CircuitNode> nodes;
    private final List<Connection> connections;

    private final Map<String, List<Connection>> outgoing;
    private final Map<String, List<Connection>> incoming;

    public Circuit() {
        nodes = new LinkedHashMap<>();
        connections = new ArrayList<>();
        outgoing = new LinkedHashMap<>();
        incoming = new LinkedHashMap<>();
    }

    public void addNode(CircuitNode node) {

        if (node == null) {
            throw new IllegalArgumentException(
                "Node cannot be null"
            );
        }

        String id = node.getId();

        if (nodes.containsKey(id)) {
            throw new IllegalArgumentException(
                "Duplicate node ID: " + id
            );
        }

        nodes.put(id, node);
        outgoing.put(id, new ArrayList<>());
        incoming.put(id, new ArrayList<>());
    }

    public void addConnection(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                "Connection cannot be null"
            );
        }

        String sourceId = connection.getSourceId();
        String destinationId = connection.getDestinationId();

        CircuitNode source = nodes.get(sourceId);
        CircuitNode destination = nodes.get(destinationId);

        if (source == null || destination == null) {
            throw new IllegalArgumentException(
                "Source or destination node does not exist"
            );
        }

        if (source.getType() == NodeType.OUTPUT) {
            throw new IllegalArgumentException(
                "Output nodes cannot send signals"
            );
        }

        if (destination.getType() == NodeType.INPUT) {
            throw new IllegalArgumentException(
                "Input nodes cannot receive signals"
            );
        }

        int pin = connection.getInputPin();

        if (pin >= destination.getInputCount()) {
            throw new IllegalArgumentException(
                "Invalid destination input pin: " + pin
            );
        }

        for (Connection existing : incoming.get(destinationId)) {

            if (existing.getInputPin() == pin) {
                throw new IllegalArgumentException(
                    "Input pin is already connected"
                );
            }
        }

        connections.add(connection);
        outgoing.get(sourceId).add(connection);
        incoming.get(destinationId).add(connection);
    }

    public CircuitNode getNode(String id) {
        return nodes.get(id);
    }

    public Collection<CircuitNode> getNodes() {
        return Collections.unmodifiableCollection(
            nodes.values()
        );
    }

    public List<Connection> getConnections() {
        return Collections.unmodifiableList(connections);
    }

    public List<Connection> getOutgoingConnections(String id) {
        return Collections.unmodifiableList(
            outgoing.getOrDefault(id, Collections.emptyList())
        );
    }

    public List<Connection> getIncomingConnections(String id) {
        return Collections.unmodifiableList(
            incoming.getOrDefault(id, Collections.emptyList())
        );
    }

    public int getNodeCount() {
        return nodes.size();
    }

    public int getConnectionCount() {
        return connections.size();
    }
}
