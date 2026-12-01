
package com.logicverify.ui;

import com.logicverify.fault.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FaultAnalysisPanel extends JPanel {

    private final DefaultTableModel tableModel;

    private final JTable faultTable;

    private final JLabel totalLabel;
    private final JLabel detectedLabel;
    private final JLabel undetectedLabel;
    private final JLabel coverageLabel;

    private final JProgressBar coverageBar;

    private final JTextArea detailsArea;

    private List<FaultDetectionResult> currentResults =
        List.of();

    public FaultAnalysisPanel() {

        setLayout(new BorderLayout(5, 5));

        setBorder(
            BorderFactory.createEmptyBorder(
                10, 10, 10, 10
            )
        );

        // Summary labels
        totalLabel = new JLabel("Total Faults: 0");

        detectedLabel = new JLabel("Detected: 0");

        undetectedLabel = new JLabel("Undetected: 0");

        coverageLabel = new JLabel("Coverage: 0.00%");

        detectedLabel.setForeground(
            new Color(22, 101, 52)
        );

        undetectedLabel.setForeground(
            new Color(185, 28, 28)
        );

        JPanel summaryPanel = new JPanel(
            new GridLayout(1, 4, 10, 5)
        );

        summaryPanel.add(totalLabel);
        summaryPanel.add(detectedLabel);
        summaryPanel.add(undetectedLabel);
        summaryPanel.add(coverageLabel);

        // Fault coverage progress bar
        coverageBar = new JProgressBar(0, 100);

        coverageBar.setStringPainted(true);

        coverageBar.setString("0.00%");

        coverageBar.setForeground(
            new Color(22, 163, 74)
        );

        JPanel headerPanel = new JPanel(
            new BorderLayout(5, 5)
        );

        headerPanel.add(
            summaryPanel,
            BorderLayout.NORTH
        );

        headerPanel.add(
            coverageBar,
            BorderLayout.SOUTH
        );

        // Fault results table
        String[] columns = {
            "Node ID",
            "Fault Type",
            "Status",
            "Detecting Vectors",
            "Total Vectors",
            "Detection Rate"
        };

        tableModel = new DefaultTableModel(
            columns, 0
        ) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        faultTable = new JTable(tableModel);

        faultTable.setRowHeight(25);

        faultTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        faultTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        faultTable.getTableHeader()
            .setReorderingAllowed(false);

        configureTable();

        // Detailed detecting input vectors
        detailsArea = new JTextArea();

        detailsArea.setEditable(false);

        detailsArea.setFont(
            new Font(
                Font.MONOSPACED,
                Font.PLAIN,
                12
            )
        );

        detailsArea.setText(
            "Select a fault to view detecting test vectors."
        );

        detailsArea.setLineWrap(true);

        detailsArea.setWrapStyleWord(true);

        JScrollPane detailsScroll =
            new JScrollPane(detailsArea);

        detailsScroll.setBorder(
            BorderFactory.createTitledBorder(
                "Fault Detection Details"
            )
        );

        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            new JScrollPane(faultTable),
            detailsScroll
        );

        splitPane.setResizeWeight(0.70);

        // Display details when a fault is selected
        faultTable.getSelectionModel()
            .addListSelectionListener(e -> {

                if (!e.getValueIsAdjusting()) {

                    displaySelectedFault();
                }
            });

        add(headerPanel, BorderLayout.NORTH);

        add(splitPane, BorderLayout.CENTER);
    }

    // Display complete fault coverage report
    public void displayReport(
            FaultCoverageReport report) {

        clearResults();

        currentResults = report.getResults();

        for (FaultDetectionResult result :
                currentResults) {

            Fault fault = result.getFault();

            tableModel.addRow(
                new Object[]{
                    fault.getNodeId(),

                    fault.getType().name(),

                    result.getStatus(),

                    result.getDetectionCount(),

                    result.getTotalTestVectors(),

                    String.format(
                        "%.2f%%",
                        result.getDetectionRate()
                    )
                }
            );
        }

        totalLabel.setText(
            "Total Faults: "
            + report.getTotalFaults()
        );

        detectedLabel.setText(
            "Detected: "
            + report.getDetectedFaults()
        );

        undetectedLabel.setText(
            "Undetected: "
            + report.getUndetectedFaults()
        );

        double coverage =
            report.getFaultCoverage();

        coverageLabel.setText(
            String.format(
                "Coverage: %.2f%%",
                coverage
            )
        );

        coverageBar.setValue(
            (int) Math.round(coverage)
        );

        coverageBar.setString(
            String.format("%.2f%%", coverage)
        );

        detailsArea.setText(
            "Fault analysis completed.\n\n"
            + "Select a fault from the table "
            + "to view its detecting test vectors."
        );
    }

    // Display information about selected fault
    private void displaySelectedFault() {

        int selectedRow =
            faultTable.getSelectedRow();

        if (selectedRow == -1) {

            return;
        }

        int modelRow =
            faultTable.convertRowIndexToModel(
                selectedRow
            );

        if (modelRow >= currentResults.size()) {

            return;
        }

        FaultDetectionResult result =
            currentResults.get(modelRow);

        StringBuilder details =
            new StringBuilder();

        details.append("FAULT DETAILS\n");
        details.append("====================\n\n");

        details.append("Node: ")
            .append(result.getFault().getNodeId())
            .append("\n");

        details.append("Type: ")
            .append(result.getFault().getType())
            .append("\n");

        details.append("Status: ")
            .append(result.getStatus())
            .append("\n");

        details.append("Detected by: ")
            .append(result.getDetectionCount())
            .append("/")
            .append(result.getTotalTestVectors())
            .append(" vectors\n");

        details.append(
            String.format(
                "Detection rate: %.2f%%\n\n",
                result.getDetectionRate()
            )
        );

        if (!result.isDetected()) {

            details.append(
                "No applied test vector detected "
                + "this fault.\n"
            );

            details.append(
                "The fault may be masked or "
                + "unobservable at the circuit outputs."
            );

        } else {

            details.append(
                "DETECTING INPUT VECTORS\n"
            );

            details.append(
                "--------------------\n"
            );

            int index = 1;

            for (Map<String, Boolean> inputs :
                    result.getDetectingInputs()) {

                details.append(index++)
                    .append(". ")
                    .append(formatInputs(inputs))
                    .append("\n");
            }
        }

        detailsArea.setText(
            details.toString()
        );

        detailsArea.setCaretPosition(0);
    }

    // Convert Boolean values to binary representation
    private String formatInputs(
            Map<String, Boolean> inputs) {

        List<String> values =
            new ArrayList<>();

        for (Map.Entry<String, Boolean> entry :
                inputs.entrySet()) {

            values.add(
                entry.getKey()
                + "="
                + (entry.getValue() ? "1" : "0")
            );
        }

        return String.join(", ", values);
    }

    // Configure table columns and status colours
    private void configureTable() {

        int[] widths = {
            80, 130, 130, 120, 110, 120
        };

        for (int i = 0; i < widths.length; i++) {

            faultTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer centerRenderer =
            new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        for (int i = 0;
                i < faultTable.getColumnCount();
                i++) {

            faultTable.getColumnModel()
                .getColumn(i)
                .setCellRenderer(centerRenderer);
        }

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

                    if (!isSelected) {

                        if ("DETECTED".equals(value)) {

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

        faultTable.getColumnModel()
            .getColumn(2)
            .setCellRenderer(statusRenderer);
    }

    // Clear previous analysis
    public void clearResults() {

        currentResults = List.of();

        faultTable.clearSelection();

        tableModel.setRowCount(0);

        totalLabel.setText("Total Faults: 0");

        detectedLabel.setText("Detected: 0");

        undetectedLabel.setText("Undetected: 0");

        coverageLabel.setText("Coverage: 0.00%");

        coverageBar.setValue(0);

        coverageBar.setString("0.00%");

        detailsArea.setText(
            "No fault analysis performed."
        );
    }
}
