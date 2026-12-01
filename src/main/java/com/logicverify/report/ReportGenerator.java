
package com.logicverify.report;

import com.logicverify.circuit.*;
import com.logicverify.verification.*;
import com.logicverify.fault.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportGenerator {

    private static final String SEPARATOR =
        "==================================================";

    // Generate complete human-readable report
    public String generateTextReport(
            Circuit circuit,
            List<VerificationResult> verificationResults,
            FaultCoverageReport faultReport) {

        if (circuit == null) {

            throw new IllegalArgumentException(
                "Circuit cannot be null"
            );
        }

        StringBuilder report = new StringBuilder();

        report.append(SEPARATOR).append("\n");

        report.append("LOGICVERIFY - ENGINEERING REPORT\n");

        report.append(SEPARATOR).append("\n\n");

        String timestamp = LocalDateTime.now()
            .format(
                DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss"
                )
            );

        report.append("Generated: ")
            .append(timestamp)
            .append("\n");

        report.append("Application: LogicVerify v1.0\n\n");

        appendCircuitSummary(report, circuit);

        appendVerificationResults(
            report,
            verificationResults
        );

        appendFaultResults(report, faultReport);

        report.append(SEPARATOR).append("\n");

        report.append("END OF REPORT\n");

        report.append(SEPARATOR).append("\n");

        return report.toString();
    }

    // Circuit configuration summary
    private void appendCircuitSummary(
            StringBuilder report,
            Circuit circuit) {

        long inputs = circuit.getNodes()
            .stream()
            .filter(
                node -> node.getType() == NodeType.INPUT
            )
            .count();

        long outputs = circuit.getNodes()
            .stream()
            .filter(
                node -> node.getType() == NodeType.OUTPUT
            )
            .count();

        long gates = circuit.getNodes()
            .stream()
            .filter(
                node -> node.getType() == NodeType.GATE
            )
            .count();

        report.append("1. CIRCUIT CONFIGURATION\n");

        report.append(SEPARATOR).append("\n");

        report.append("Total Nodes: ")
            .append(circuit.getNodeCount())
            .append("\n");

        report.append("Input Nodes: ")
            .append(inputs)
            .append("\n");

        report.append("Output Nodes: ")
            .append(outputs)
            .append("\n");

        report.append("Logic Gates: ")
            .append(gates)
            .append("\n");

        report.append("Connections: ")
            .append(circuit.getConnectionCount())
            .append("\n\n");

        report.append("NODE DETAILS\n");

        for (CircuitNode node : circuit.getNodes()) {

            report.append(node.getId())
                .append(" | ")
                .append(node.getType());

            if (node.getType() == NodeType.GATE) {

                report.append(" | ")
                    .append(node.getGate().getName());
            }

            report.append("\n");
        }

        report.append("\nCONNECTION DETAILS\n");

        for (Connection connection :
                circuit.getConnections()) {

            report.append(connection)
                .append("\n");
        }

        report.append("\n");
    }

    // Functional verification section
    private void appendVerificationResults(
            StringBuilder report,
            List<VerificationResult> results) {

        report.append("2. FUNCTIONAL VERIFICATION\n");

        report.append(SEPARATOR).append("\n");

        if (results == null || results.isEmpty()) {

            report.append(
                "Verification not performed.\n\n"
            );

            return;
        }

        long passed = results.stream()
            .filter(VerificationResult::isPassed)
            .count();

        long failed = results.size() - passed;

        double passRate =
            passed * 100.0 / results.size();

        report.append("Total Test Vectors: ")
            .append(results.size())
            .append("\n");

        report.append("Passed: ")
            .append(passed)
            .append("\n");

        report.append("Failed: ")
            .append(failed)
            .append("\n");

        report.append(
            String.format(
                Locale.ROOT,
                "Pass Rate: %.2f%%\n",
                passRate
            )
        );

        report.append("Overall Status: ")
            .append(failed == 0 ? "PASS" : "FAIL")
            .append("\n\n");

        for (VerificationResult result : results) {

            report.append("Test ID: ")
                .append(result.getTestVector().getId())
                .append("\n");

            report.append("Inputs: ")
                .append(
                    formatSignals(
                        result.getTestVector().getInputs()
                    )
                )
                .append("\n");

            report.append("Expected: ")
                .append(
                    formatSignals(
                        result.getExpectedOutputs()
                    )
                )
                .append("\n");

            report.append("Actual: ")
                .append(
                    formatSignals(
                        result.getActualOutputs()
                    )
                )
                .append("\n");

            report.append("Status: ")
                .append(result.getStatus())
                .append("\n");

            for (OutputMismatch mismatch :
                    result.getMismatches()) {

                report.append("Mismatch: ")
                    .append(mismatch)
                    .append("\n");
            }

            report.append("\n");
        }
    }

    // Fault coverage section
    private void appendFaultResults(
            StringBuilder report,
            FaultCoverageReport faultReport) {

        report.append("3. FAULT COVERAGE ANALYSIS\n");

        report.append(SEPARATOR).append("\n");

        if (faultReport == null) {

            report.append(
                "Fault analysis not performed.\n\n"
            );

            return;
        }

        report.append("Total Faults: ")
            .append(faultReport.getTotalFaults())
            .append("\n");

        report.append("Detected Faults: ")
            .append(faultReport.getDetectedFaults())
            .append("\n");

        report.append("Undetected Faults: ")
            .append(faultReport.getUndetectedFaults())
            .append("\n");

        report.append(
            String.format(
                Locale.ROOT,
                "Fault Coverage: %.2f%%\n\n",
                faultReport.getFaultCoverage()
            )
        );

        for (FaultDetectionResult result :
                faultReport.getResults()) {

            report.append("Node: ")
                .append(result.getFault().getNodeId())
                .append("\n");

            report.append("Fault Type: ")
                .append(result.getFault().getType())
                .append("\n");

            report.append("Status: ")
                .append(result.getStatus())
                .append("\n");

            report.append("Detecting Vectors: ")
                .append(result.getDetectionCount())
                .append("/")
                .append(result.getTotalTestVectors())
                .append("\n");

            report.append(
                String.format(
                    Locale.ROOT,
                    "Detection Rate: %.2f%%\n",
                    result.getDetectionRate()
                )
            );

            for (Map<String, Boolean> inputs :
                    result.getDetectingInputs()) {

                report.append("  ")
                    .append(formatSignals(inputs))
                    .append("\n");
            }

            report.append("\n");
        }
    }

    // Generate functional verification CSV
    public String generateVerificationCsv(
            List<VerificationResult> results) {

        if (results == null || results.isEmpty()) {

            throw new IllegalArgumentException(
                "No verification results available"
            );
        }

        StringBuilder csv = new StringBuilder();

        appendCsvRow(
            csv,
            "Test ID",
            "Inputs",
            "Expected Outputs",
            "Actual Outputs",
            "Status",
            "Mismatch Count",
            "Mismatch Details"
        );

        for (VerificationResult result : results) {

            List<String> mismatches = new ArrayList<>();

            for (OutputMismatch mismatch :
                    result.getMismatches()) {

                mismatches.add(mismatch.toString());
            }

            appendCsvRow(
                csv,
                result.getTestVector().getId(),

                formatSignals(
                    result.getTestVector().getInputs()
                ),

                formatSignals(
                    result.getExpectedOutputs()
                ),

                formatSignals(
                    result.getActualOutputs()
                ),

                result.getStatus(),

                String.valueOf(
                    result.getMismatchCount()
                ),

                String.join("; ", mismatches)
            );
        }

        return csv.toString();
    }

    // Generate fault analysis CSV
    public String generateFaultCsv(
            FaultCoverageReport report) {

        if (report == null) {

            throw new IllegalArgumentException(
                "No fault analysis results available"
            );
        }

        StringBuilder csv = new StringBuilder();

        appendCsvRow(
            csv,
            "Node ID",
            "Fault Type",
            "Status",
            "Detecting Vectors",
            "Total Vectors",
            "Detection Rate (%)",
            "Detecting Inputs"
        );

        for (FaultDetectionResult result :
                report.getResults()) {

            List<String> detectingInputs =
                new ArrayList<>();

            for (Map<String, Boolean> inputs :
                    result.getDetectingInputs()) {

                detectingInputs.add(
                    formatSignals(inputs)
                );
            }

            appendCsvRow(
                csv,
                result.getFault().getNodeId(),

                result.getFault().getType().name(),

                result.getStatus(),

                String.valueOf(
                    result.getDetectionCount()
                ),

                String.valueOf(
                    result.getTotalTestVectors()
                ),

                String.format(
                    Locale.ROOT,
                    "%.2f",
                    result.getDetectionRate()
                ),

                String.join("; ", detectingInputs)
            );
        }

        return csv.toString();
    }

    // Convert Boolean signals into binary text
    private String formatSignals(
            Map<String, Boolean> signals) {

        List<String> values = new ArrayList<>();

        for (Map.Entry<String, Boolean> entry :
                signals.entrySet()) {

            values.add(
                entry.getKey()
                + "="
                + (entry.getValue() ? "1" : "0")
            );
        }

        return String.join(", ", values);
    }

    // Append properly escaped CSV row
    private void appendCsvRow(
            StringBuilder csv,
            String... values) {

        for (int i = 0; i < values.length; i++) {

            if (i > 0) {

                csv.append(",");
            }

            csv.append(escapeCsv(values[i]));
        }

        csv.append("\r\n");
    }

    // Escape commas, quotes and multiline values
    private String escapeCsv(String value) {

        if (value == null) {

            return "\"\"";
        }

        return "\""
            + value.replace("\"", "\"\"")
            + "\"";
    }
}
