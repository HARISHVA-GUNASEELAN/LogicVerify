
package com.logicverify.ui;

import com.logicverify.circuit.*;
import com.logicverify.gates.*;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class CircuitCanvas extends JPanel {

    private Circuit circuit;

    private final Map<String, VisualNode> visualNodes =
        new LinkedHashMap<>();

    private final Consumer<String> statusUpdater;

    private String selectedComponent;

    private VisualNode draggingNode;

    private VisualNode connectionSource;

    private Point mousePosition;

    private static final int PIN_HIT_RADIUS = 9;

    private int dragOffsetX;
    private int dragOffsetY;

    private int inputCounter = 1;
    private int outputCounter = 1;
    private int gateCounter = 1;

    // Constructor
    public CircuitCanvas(
            Circuit circuit,
            Consumer<String> statusUpdater) {

        this.circuit = circuit;
        this.statusUpdater = statusUpdater;

        setBackground(Color.WHITE);

        initializeMouseEvents();
    }

    // Select component from palette
    public void setSelectedComponent(String component) {

        connectionSource = null;
        mousePosition = null;

        selectedComponent = component;

        setCursor(
            Cursor.getPredefinedCursor(
                Cursor.CROSSHAIR_CURSOR
            )
        );

        statusUpdater.accept(
            "Click on workspace to place " + component
        );

        repaint();
    }

    // Mouse event handling
    private void initializeMouseEvents() {

        MouseAdapter mouseHandler = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                // Cancel current action
                if (SwingUtilities.isRightMouseButton(e)) {

                    selectedComponent = null;
                    draggingNode = null;

                    cancelConnection();

                    return;
                }

                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                int x = e.getX();
                int y = e.getY();

                // Complete an existing connection
                if (connectionSource != null) {

                    for (VisualNode node :
                            visualNodes.values()) {

                        int pin = findInputPin(node, x, y);

                        if (pin != -1) {

                            completeConnection(node, pin);

                            return;
                        }
                    }

                    statusUpdater.accept(
                        "Select an input pin or right-click to cancel"
                    );

                    return;
                }

                // Start a new connection
                VisualNode source = findOutputPin(x, y);

                if (source != null) {

                    startConnection(source);

                    return;
                }

                // Select existing component for dragging
                VisualNode existingNode = findNode(x, y);

                if (existingNode != null) {

                    draggingNode = existingNode;

                    dragOffsetX =
                        x - existingNode.getX();

                    dragOffsetY =
                        y - existingNode.getY();

                    return;
                }

                // Place a new component
                if (selectedComponent != null) {

                    addComponent(x, y);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {

                if (connectionSource != null) {

                    mousePosition = e.getPoint();

                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {

                // Update wire preview
                if (connectionSource != null) {

                    mousePosition = e.getPoint();

                    repaint();

                    return;
                }

                // Move selected component
                if (draggingNode != null) {

                    int x = Math.max(
                        0,
                        Math.min(
                            e.getX() - dragOffsetX,
                            getWidth() - VisualNode.WIDTH
                        )
                    );

                    int y = Math.max(
                        0,
                        Math.min(
                            e.getY() - dragOffsetY,
                            getHeight() - VisualNode.HEIGHT
                        )
                    );

                    draggingNode.setPosition(x, y);

                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {

                draggingNode = null;
            }
        };

        addMouseListener(mouseHandler);

        addMouseMotionListener(mouseHandler);
    }

    // Find component under mouse
    private VisualNode findNode(int x, int y) {

        VisualNode found = null;

        for (VisualNode node : visualNodes.values()) {

            if (node.contains(x, y)) {

                found = node;
            }
        }

        return found;
    }

    // Find output pin under mouse
    private VisualNode findOutputPin(int x, int y) {

        Point mouse = new Point(x, y);

        for (VisualNode node : visualNodes.values()) {

            if (!node.hasOutputPin()) {
                continue;
            }

            Point pin = node.getOutputPin();

            if (pin.distance(mouse) <= PIN_HIT_RADIUS) {

                return node;
            }
        }

        return null;
    }

    // Find input pin under mouse
    private int findInputPin(
            VisualNode node,
            int x,
            int y) {

        Point mouse = new Point(x, y);

        for (int i = 0;
                i < node.getInputPinCount();
                i++) {

            Point pin = node.getInputPin(i);

            if (pin.distance(mouse) <= PIN_HIT_RADIUS) {

                return i;
            }
        }

        return -1;
    }

    // Create and place component
    private void addComponent(int mouseX, int mouseY) {

        CircuitNode node;

        switch (selectedComponent) {

            case "INPUT" -> {

                node = new CircuitNode(
                    "I" + inputCounter++,
                    NodeType.INPUT,
                    null
                );
            }

            case "OUTPUT" -> {

                node = new CircuitNode(
                    "O" + outputCounter++,
                    NodeType.OUTPUT,
                    null
                );
            }

            default -> {

                LogicGate gate =
                    GateFactory.createGate(selectedComponent);

                node = new CircuitNode(
                    "G" + gateCounter++,
                    NodeType.GATE,
                    gate
                );
            }
        }

        int x = Math.max(
            0,
            Math.min(
                mouseX - VisualNode.WIDTH / 2,
                getWidth() - VisualNode.WIDTH
            )
        );

        int y = Math.max(
            0,
            Math.min(
                mouseY - VisualNode.HEIGHT / 2,
                getHeight() - VisualNode.HEIGHT
            )
        );

        circuit.addNode(node);

        VisualNode visualNode =
            new VisualNode(node, x, y);

        visualNodes.put(node.getId(), visualNode);

        statusUpdater.accept(
            "Added " + node.getId()
            + " | Total nodes: "
            + circuit.getNodeCount()
        );

        selectedComponent = null;

        setCursor(Cursor.getDefaultCursor());

        repaint();
    }

    // Initiate wire connection
    private void startConnection(VisualNode source) {

        connectionSource = source;

        selectedComponent = null;

        mousePosition = source.getOutputPin();

        setCursor(
            Cursor.getPredefinedCursor(
                Cursor.CROSSHAIR_CURSOR
            )
        );

        statusUpdater.accept(
            "Connecting from " + source.getId()
            + " - Select destination input pin"
        );

        repaint();
    }

    // Complete wire connection
    private void completeConnection(
            VisualNode destination,
            int inputPin) {

        try {

            Connection connection = new Connection(
                connectionSource.getId(),
                destination.getId(),
                inputPin
            );

            circuit.addConnection(connection);

            statusUpdater.accept(
                "Connected "
                + connectionSource.getId()
                + " -> "
                + destination.getId()
                + " | Pin: " + inputPin
                + " | Total wires: "
                + circuit.getConnectionCount()
            );

        } catch (IllegalArgumentException e) {

            statusUpdater.accept(
                "Connection failed: " + e.getMessage()
            );

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Connection",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {

            connectionSource = null;

            mousePosition = null;

            setCursor(Cursor.getDefaultCursor());

            repaint();
        }
    }

    // Cancel pending connection
    private void cancelConnection() {

        connectionSource = null;

        mousePosition = null;

        setCursor(Cursor.getDefaultCursor());

        statusUpdater.accept("Connection cancelled");

        repaint();
    }

    // Main rendering method
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Layer 1: Background grid
        drawGrid(g2);

        // Layer 2: Completed wires
        drawConnections(g2);

        // Layer 3: Components and pins
        for (VisualNode node : visualNodes.values()) {

            drawNode(g2, node);
        }

        // Layer 4: Pending wire preview
        drawConnectionPreview(g2);

        g2.dispose();
    }

    // Draw background grid
    private void drawGrid(Graphics2D g2) {

        g2.setColor(new Color(235, 238, 242));

        int gridSize = 20;

        for (int x = 0; x < getWidth(); x += gridSize) {

            g2.drawLine(x, 0, x, getHeight());
        }

        for (int y = 0; y < getHeight(); y += gridSize) {

            g2.drawLine(0, y, getWidth(), y);
        }
    }

    // Draw completed connections
    private void drawConnections(Graphics2D g2) {

        g2.setColor(new Color(51, 65, 85));

        g2.setStroke(new BasicStroke(2.0f));

        for (Connection connection :
                circuit.getConnections()) {

            VisualNode source = visualNodes.get(
                connection.getSourceId()
            );

            VisualNode destination = visualNodes.get(
                connection.getDestinationId()
            );

            if (source == null || destination == null) {
                continue;
            }

            Point start = source.getOutputPin();

            Point end = destination.getInputPin(
                connection.getInputPin()
            );

            drawWire(g2, start, end);
        }
    }

    // Draw orthogonal wire
    private void drawWire(
            Graphics2D g2,
            Point start,
            Point end) {

        int midX = (start.x + end.x) / 2;

        // First horizontal segment
        g2.drawLine(
            start.x, start.y,
            midX, start.y
        );

        // Vertical segment
        g2.drawLine(
            midX, start.y,
            midX, end.y
        );

        // Final horizontal segment
        g2.drawLine(
            midX, end.y,
            end.x, end.y
        );
    }

    // Draw temporary wire preview
    private void drawConnectionPreview(Graphics2D g2) {

        if (connectionSource == null ||
                mousePosition == null) {

            return;
        }

        g2.setColor(new Color(37, 99, 235));

        g2.setStroke(
            new BasicStroke(
                2.0f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                1.0f,
                new float[]{6.0f, 4.0f},
                0.0f
            )
        );

        drawWire(
            g2,
            connectionSource.getOutputPin(),
            mousePosition
        );
    }

    // Draw circuit component
    private void drawNode(
            Graphics2D g2,
            VisualNode visualNode) {

        CircuitNode node = visualNode.getNode();

        int x = visualNode.getX();
        int y = visualNode.getY();

        int width = VisualNode.WIDTH;
        int height = VisualNode.HEIGHT;

        Color fillColor = switch (node.getType()) {

            case INPUT -> new Color(220, 252, 231);

            case OUTPUT -> new Color(254, 243, 199);

            case GATE -> new Color(219, 234, 254);
        };

        // Component background
        g2.setColor(fillColor);

        g2.fillRoundRect(
            x, y, width, height, 12, 12
        );

        // Component border
        g2.setColor(new Color(51, 65, 85));

        g2.setStroke(new BasicStroke(1.5f));

        g2.drawRoundRect(
            x, y, width, height, 12, 12
        );

        // Component type label
        String label = switch (node.getType()) {

            case INPUT -> "INPUT";

            case OUTPUT -> "OUTPUT";

            case GATE -> node.getGate().getName();
        };

        g2.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        drawCenteredText(
            g2, label, x, y + 25, width
        );

        // Component ID label
        g2.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        drawCenteredText(
            g2, node.getId(), x, y + 43, width
        );

        drawPins(g2, visualNode);
    }

    // Draw centered text
    private void drawCenteredText(
            Graphics2D g2,
            String text,
            int x,
            int y,
            int width) {

        FontMetrics metrics = g2.getFontMetrics();

        int textX =
            x + (width - metrics.stringWidth(text)) / 2;

        g2.drawString(text, textX, y);
    }

    // Draw input and output pins
    private void drawPins(
            Graphics2D g2,
            VisualNode visualNode) {

        // Input pins
        for (int i = 0;
                i < visualNode.getInputPinCount();
                i++) {

            Point pin = visualNode.getInputPin(i);

            g2.setColor(new Color(51, 65, 85));

            g2.fillOval(
                pin.x - 4,
                pin.y - 4,
                8, 8
            );
        }

        // Output pin
        if (visualNode.hasOutputPin()) {

            Point pin = visualNode.getOutputPin();

            if (visualNode == connectionSource) {

                g2.setColor(new Color(37, 99, 235));

                g2.drawOval(
                    pin.x - 8,
                    pin.y - 8,
                    16, 16
                );

            } else {

                g2.setColor(new Color(51, 65, 85));
            }

            g2.fillOval(
                pin.x - 4,
                pin.y - 4,
                8, 8
            );
        }
    }

    // Reset circuit and workspace
    public void resetCircuit(Circuit newCircuit) {

        circuit = newCircuit;

        visualNodes.clear();

        selectedComponent = null;
        draggingNode = null;

        connectionSource = null;
        mousePosition = null;

        inputCounter = 1;
        outputCounter = 1;
        gateCounter = 1;

        setCursor(Cursor.getDefaultCursor());

        repaint();
    }
}
