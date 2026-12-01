
package com.logicverify.circuit;

public class Connection {

    private final String sourceId;
    private final String destinationId;
    private final int inputPin;

    public Connection(String sourceId,
                      String destinationId,
                      int inputPin) {

        if (sourceId == null || sourceId.isBlank()) {
            throw new IllegalArgumentException(
                "Source ID cannot be empty"
            );
        }

        if (destinationId == null || destinationId.isBlank()) {
            throw new IllegalArgumentException(
                "Destination ID cannot be empty"
            );
        }

        if (inputPin < 0) {
            throw new IllegalArgumentException(
                "Input pin cannot be negative"
            );
        }

        this.sourceId = sourceId;
        this.destinationId = destinationId;
        this.inputPin = inputPin;
    }

    public String getSourceId() {
        return sourceId;
    }

    public String getDestinationId() {
        return destinationId;
    }

    public int getInputPin() {
        return inputPin;
    }

    @Override
    public String toString() {
        return sourceId + " -> " + destinationId
            + " [Pin " + inputPin + "]";
    }
}
