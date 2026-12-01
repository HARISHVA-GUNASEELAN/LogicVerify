
package com.logicverify.ui;

import com.logicverify.circuit.*;
import com.logicverify.verification.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VerificationPanel extends JPanel {

    private final DefaultTableModel expectedModel;

    private final DefaultTableModel resultModel;

    private final JTable expectedTable;

    private final JTable resultTable;

    private final JLabel summaryLabel;

    private final JButton runButton;

    private final List<String> inputIds =
        new ArrayList<>();

    private final List<String> outputIds =
        new ArrayList<>();

    private static final int MAX_INPUTS = 10;

    public VerificationPanel(Runnable verificationAction) {

        setLayout(new BorderLayout(5, 5));

        setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        // Editable expected output table
        expectedModel = new DefaultTableModel() {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return column > inputIds.size();
            }
        };

        expectedTable = new JTable(expectedModel);

        expectedTable.setRowHeight(25);

        expectedTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        expectedTable.getTableHeader()
            .setReorderingAllowed(false);

        expectedTable.putClientProperty(
            "terminateEditOnFocusLost", true
        );

        // Non-editable verification results
        resultModel = new DefaultTableModel(
            new String[]{
                "Test ID",
                "Inputs",
                "Expected",
                "Actual",
                "Status",
                "Mismatches"
            },
            0
        ) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        resultTable = new JTable(resultModel);

        resultTable.setRowHeight(25);

        resultTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        configureResultTable();

        // Expected values section
        JPanel expectedPanel = new JPanel(
            new BorderLayout(5, 5)
        );

        expectedPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Expected Output Values"
            )
        );

        expectedPanel.add(
            new JScrollPane(expectedTable),
            BorderLayout.CENTER
        );

        runButton = new JButton(
            "Run Verification"
        );

        runButton.setEnabled(false);

        runButton.addActionListener(
            e -> verificationAction.run()
        );

        expectedPanel.add(
            runButton,
            BorderLayout.SOUTH
        );

        // Verification results section
        JPanel outputPanel = new JPanel(
            new BorderLayout(5, 5)
        );

        outputPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Verification Results"
            )
        );

        outputPanel.add(
            new JScrollPane(resultTable),
            BorderLayout.CENTER
        );

        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            expectedPanel,
            outputPanel
        );

        splitPane.setResizeWeight(0.40);

        summaryLabel = new JLabel(
            "Click Verify to prepare test vectors"
        );

        add(summaryLabel, BorderLayout.NORTH);

        add(splitPane, BorderLayout.CENTER);
    }

    // Generate all input combinations
    public void prepareTestVectors(Circuit circuit) {

        clearResults();

        for (CircuitNode node : circuit.getNodes()) {

            if (node.getType() == NodeType.INPUT) {

                inputIds.add(node.getId());

            } else if (
                node.getType() == NodeType.OUTPUT
            ) {

                outputIds.add(node.getId());
            }
        }

        int inputCount = inputIds.size();

        if (inputCount > MAX_INPUTS) {

            clearResults();

            throw new IllegalArgumentException(
                "GUI verification supports a maximum of "
                + MAX_INPUTS + " inputs"
            );
        }

        // Dynamic column names
        List<String> columns = new ArrayList<>();

        columns.add("Test ID");

        for (String id : inputIds) {

            columns.add(id + " (IN)");
        }

        for (String id : outputIds) {

            columns.add(id + " (EXP)");
        }

        int combinations = 1 << inputCount;

        Object[][] data =
            new Object[combinations][columns.size()];

        for (int i = 0; i < combinations; i++) {

            data[i][0] = String.format(
                "TV%03d", i + 1
            );

            // Generate binary input values
            for (int j = 0; j < inputCount; j++) {

                int value =
                    (i >> (inputCount - j - 1)) & 1;

                data[i][j + 1] = value;
            }

            // Expected values must be entered manually
            for (int j = 0;
                    j < outputIds.size();
                    j++) {

                data[i][inputCount + j + 1] = "";
            }
        }

        expectedModel.setDataVector(
            data,
            columns.toArray()
        );

        configureExpectedTable();

        runButton.setEnabled(true);

        summaryLabel.setForeground(
            Color.DARK_GRAY
        );

        summaryLabel.setText(
            "Prepared " + combinations
            + " test vectors. Enter expected outputs."
        );
    }

    // Configure expected output columns
    private void configureExpectedTable() {

        DefaultTableCellRenderer centerRenderer =
            new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        for (int i = 0;
                i < expectedTable.getColumnCount();
                i++) {

            expectedTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(90);

            expectedTable.getColumnModel()
                .getColumn(i)
                .setCellRenderer(centerRenderer);

            // Only expected output columns are editable
            if (i > inputIds.size()) {

                JComboBox<String> comboBox =
                    new JComboBox<>(
                        new String[]{"", "0", "1"}
                    );

                expectedTable.getColumnModel()
                    .getColumn(i)
                    .setCellEditor(
                        new DefaultCellEditor(comboBox)
                    );
            }
        }
    }

    // Convert table rows into backend TestVector objects
    public List<TestVector> getTestVectors() {

        if (expectedTable.isEditing()) {

            if (!expectedTable.getCellEditor()
                    .stopCellEditing()) {

                throw new IllegalArgumentException(
                    "Complete the current cell edit"
                );
            }
        }

        if (expectedModel.getRowCount() == 0) {

            throw new IllegalArgumentException(
                "No test vectors prepared"
            );
        }

        List<TestVector> vectors =
            new ArrayList<>();

        for (int row = 0;
                row < expectedModel.getRowCount();
                row++) {

            String testId =
                expectedModel.getValueAt(row, 0)
                    .toString();

            Map<String, Boolean> inputs =
                new LinkedHashMap<>();

            Map<String, Boolean> expectedOutputs =
                new LinkedHashMap<>();

            // Read input values
            for (int i = 0;
                    i < inputIds.size();
                    i++) {

                Object value =
                    expectedModel.getValueAt(
                        row, i + 1
                    );

                inputs.put(
                    inputIds.get(i),
                    "1".equals(value.toString())
                );
            }

            // Read expected output values
            for (int i = 0;
                    i < outputIds.size();
                    i++) {

                int column =
                    inputIds.size() + i + 1;

                Object value =
                    expectedModel.getValueAt(
                        row, column
                    );

                String text = value == null
                    ? ""
                    : value.toString();

                if (!text.equals("0") &&
                    !text.equals("1")) {

                    throw new IllegalArgumentException(
                        "Enter expected output for "
                        + testId + " - "
                        + outputIds.get(i)
                    );
                }

                expectedOutputs.put(
                    outputIds.get(i),
                    text.equals("1")
                );
            }

            vectors.add(
                new TestVector(
                    testId,
                    inputs,
                    expectedOutputs
                )
            );
        }

        return List.copyOf(vectors);
    }

    // Display verification results
    public void displayResults(
            List<VerificationResult> results) {

        resultModel.setRowCount(0);

        int passed = 0;

        int failed = 0;

        for (VerificationResult result : results) {

            if (result.isPassed()) {

                passed++;

            } else {

                failed++;
            }

            StringBuilder mismatches =
                new StringBuilder();

            for (OutputMismatch mismatch :
                    result.getMismatches()) {

                if (mismatches.length() > 0) {

                    mismatches.append("; ");
                }

                mismatches.append(
                    mismatch.toString()
                );
            }

            resultModel.addRow(
                new Object[]{
                    result.getTestVector().getId(),

                    formatSignals(
                        result.getTestVector()
                            .getInputs()
                    ),

                    formatSignals(
                        result.getExpectedOutputs()
                    ),

                    formatSignals(
                        result.getActualOutputs()
                    ),

                    result.getStatus(),

                    mismatches.length() == 0
                        ? "-"
                        : mismatches.toString()
                }
            );
        }

        double passRate = results.isEmpty()
            ? 0.0
            : passed * 100.0 / results.size();

        summaryLabel.setText(
            String.format(
                "Total: %d | Passed: %d | Failed: %d"
                + " | Pass Rate: %.2f%% | Overall: %s",
                results.size(),
                passed,
                failed,
                passRate,
                failed == 0 && !results.isEmpty()
                    ? "PASS"
                    : "FAIL"
            )
        );

        summaryLabel.setForeground(
            failed == 0 && !results.isEmpty()
                ? new Color(22, 101, 52)
                : new Color(185, 28, 28)
        );
    }

    // Convert Boolean signals into readable binary values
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

    // Configure result table appearance
    private void configureResultTable() {

        int[] widths = {
            80, 150, 150, 150, 80, 300
        };

        for (int i = 0; i < widths.length; i++) {

            resultTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        resultTable.getTableHeader()
            .setReorderingAllowed(false);

        DefaultTableCellRenderer statusRenderer =
            new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                        JTable table,
                        Object value,
                        boolean isSelected,
                        boolean hasFocus,
                        int row,
                        int column) {

                    Component component =
                        super.getTableCellRendererComponent(
                            table,
                            value,
                            isSelected,
                            hasFocus,
                            row,
                            column
                        );

                    setHorizontalAlignment(
                        SwingConstants.CENTER
                    );

                    setFont(
                        table.getFont().deriveFont(
                            Font.BOLD
                        )
                    );

                    if (!isSelected) {

                        if ("PASS".equals(value)) {

                            component.setBackground(
                                new Color(220, 252, 231)
                            );

                            component.setForeground(
                                new Color(22, 101, 52)
                            );

                        } else {

                            component.setBackground(
                                new Color(254, 226, 226)
                            );

                            component.setForeground(
                                new Color(185, 28, 28)
                            );
                        }
                    }

                    return component;
                }
            };

        resultTable.getColumnModel()
            .getColumn(4)
            .setCellRenderer(statusRenderer);
    }

    // Clear all verification data
    public void clearResults() {

        if (expectedTable.isEditing()) {

            expectedTable.getCellEditor()
                .cancelCellEditing();
        }

        inputIds.clear();

        outputIds.clear();

        expectedModel.setRowCount(0);

        expectedModel.setColumnCount(0);

        resultModel.setRowCount(0);

        runButton.setEnabled(false);

        summaryLabel.setForeground(
            Color.DARK_GRAY
        );

        summaryLabel.setText(
            "Click Verify to prepare test vectors"
        );
    }

    public void setVerificationRunning(boolean running) {

        runButton.setEnabled(
            !running && expectedModel.getRowCount() > 0
        );

        expectedTable.setEnabled(!running);
    }
}
