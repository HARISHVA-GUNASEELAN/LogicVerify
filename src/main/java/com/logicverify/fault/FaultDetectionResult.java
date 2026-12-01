
package com.logicverify.fault;

import java.util.*;

public class FaultDetectionResult {

    private final Fault fault;

    private final int totalTestVectors;

    private final List<Map<String, Boolean>> detectingInputs;

    public FaultDetectionResult(
            Fault fault,
            int totalTestVectors,
            List<Map<String, Boolean>> detectingInputs) {

        if (fault == null || detectingInputs == null) {
            throw new IllegalArgumentException(
                "Fault and detecting inputs cannot be null"
            );
        }

        if (totalTestVectors <= 0 ||
                detectingInputs.size() > totalTestVectors) {

            throw new IllegalArgumentException(
                "Invalid test vector count"
            );
        }

        this.fault = fault;

        this.totalTestVectors = totalTestVectors;

        List<Map<String, Boolean>> copy =
            new ArrayList<>();

        for (Map<String, Boolean> inputs : detectingInputs) {

            copy.add(
                Collections.unmodifiableMap(
                    new LinkedHashMap<>(inputs)
                )
            );
        }

        this.detectingInputs = List.copyOf(copy);
    }

    public Fault getFault() {
        return fault;
    }

    public int getTotalTestVectors() {
        return totalTestVectors;
    }

    public List<Map<String, Boolean>> getDetectingInputs() {
        return detectingInputs;
    }

    public int getDetectionCount() {
        return detectingInputs.size();
    }

    public boolean isDetected() {
        return !detectingInputs.isEmpty();
    }

    public double getDetectionRate() {

        return getDetectionCount() * 100.0
            / totalTestVectors;
    }

    public String getStatus() {

        return isDetected()
            ? "DETECTED"
            : "NOT DETECTED";
    }

    @Override
    public String toString() {

        return fault
            + " | " + getStatus()
            + " | Detected by "
            + getDetectionCount()
            + "/" + totalTestVectors
            + " test vectors";
    }
}
