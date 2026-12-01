
package com.logicverify.fault;

import java.util.*;

public class FaultCoverageReport {

    private final List<FaultDetectionResult> results;

    public FaultCoverageReport(
            List<FaultDetectionResult> results) {

        if (results == null || results.isEmpty()) {

            throw new IllegalArgumentException(
                "Fault results cannot be empty"
            );
        }

        this.results = List.copyOf(results);
    }

    public List<FaultDetectionResult> getResults() {
        return results;
    }

    public int getTotalFaults() {
        return results.size();
    }

    public int getDetectedFaults() {

        return (int) results.stream()
            .filter(FaultDetectionResult::isDetected)
            .count();
    }

    public int getUndetectedFaults() {

        return getTotalFaults() - getDetectedFaults();
    }

    public double getFaultCoverage() {

        return getDetectedFaults() * 100.0
            / getTotalFaults();
    }

    public List<FaultDetectionResult> getUndetectedResults() {

        return results.stream()
            .filter(result -> !result.isDetected())
            .toList();
    }

    @Override
    public String toString() {

        return String.format(
            "Total Faults: %d%n" +
            "Detected Faults: %d%n" +
            "Undetected Faults: %d%n" +
            "Fault Coverage: %.2f%%",

            getTotalFaults(),
            getDetectedFaults(),
            getUndetectedFaults(),
            getFaultCoverage()
        );
    }
}
