
package com.logicverify.ui;

import com.logicverify.circuit.CircuitNode;

import java.awt.Rectangle;

import java.awt.Point;

public class VisualNode {

    public static final int WIDTH = 90;

    public static final int HEIGHT = 60;

    private final CircuitNode node;

    private int x;

    private int y;

    public VisualNode(CircuitNode node, int x, int y) {

        this.node = node;
        this.x = x;
        this.y = y;
    }

    public CircuitNode getNode() {
        return node;
    }

    public String getId() {
        return node.getId();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int x, int y) {

        this.x = x;
        this.y = y;
    }

    public Rectangle getBounds() {

        return new Rectangle(
            x, y, WIDTH, HEIGHT
        );
    }

    public boolean contains(int mouseX, int mouseY) {

        return getBounds().contains(mouseX, mouseY);
    }


public Point getOutputPin() {

    return new Point(
        x + WIDTH,
        y + HEIGHT / 2
    );
}

public Point getInputPin(int pinIndex) {

    int inputCount = node.getInputCount();

    if (pinIndex < 0 || pinIndex >= inputCount) {

        throw new IllegalArgumentException(
            "Invalid input pin: " + pinIndex
        );
    }

    return new Point(
        x,
        y + HEIGHT * (pinIndex + 1)
            / (inputCount + 1)
    );
}

public boolean hasOutputPin() {

    return node.getType() !=
        com.logicverify.circuit.NodeType.OUTPUT;
}

public int getInputPinCount() {

    return node.getInputCount();
}

}
