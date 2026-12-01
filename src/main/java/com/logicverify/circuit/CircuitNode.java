package com.logicverify.circuit;

import com.logicverify.gates.LogicGate;

public class CircuitNode {

    private final String id;
    private final NodeType type;
    private final LogicGate gate;

    public CircuitNode(String id, NodeType type, LogicGate gate) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                "Node ID cannot be empty"
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                "Node type cannot be null"
            );
        }

        if (type == NodeType.GATE && gate == null) {
            throw new IllegalArgumentException(
                "Gate node must contain a logic gate"
            );
        }

        if (type != NodeType.GATE && gate != null) {
            throw new IllegalArgumentException(
                "Only gate nodes can contain logic gates"
            );
        }

        this.id = id;
        this.type = type;
        this.gate = gate;
    }

    public String getId() {
        return id;
    }

    public NodeType getType() {
        return type;
    }

    public LogicGate getGate() {
        return gate;
    }

    public int getInputCount() {
        return switch (type) {
            case INPUT -> 0;
            case GATE -> gate.getInputCount();
            case OUTPUT -> 1;
        };
    }

    @Override
    public String toString() {
        return id + " (" + type + ")";
    }
}
