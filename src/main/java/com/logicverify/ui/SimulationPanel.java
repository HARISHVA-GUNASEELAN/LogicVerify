
package com.logicverify.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.Map;

public class SimulationPanel extends JPanel {

    private final DefaultTableModel tableModel;

    private final JTable resultTable;

    private final JLabel summaryLabel;

    public SimulationPanel() {

        setLayout(new BorderLayout(5, 5));

        setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        String[] columns = {
            "Node ID",
            "Node Type",
            "Logic Value"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };

        resultTable = new JTable(tableModel);

        resultTable.setRowHeight(25);

        resultTable.getTableHeader()
            .setReorderingAllowed(false);

        resultTable.setFillsViewportHeight(true);

        summaryLabel = new JLabel(
            "No simulation performed"
        );

        add(summaryLabel, BorderLayout.NORTH);

        add(
            new JScrollPane(resultTable),
            BorderLayout.CENTER
        );
    }

    public void displayResults(
            Map<String, Boolean> inputs,
            Map<String, Boolean> outputs) {

        tableModel.setRowCount(0);

        for (Map.Entry<String, Boolean> entry :
                inputs.entrySet()) {

            tableModel.addRow(new Object[] {
                entry.getKey(),
                "INPUT",
                entry.getValue() ? 1 : 0
            });
        }

        for (Map.Entry<String, Boolean> entry :
                outputs.entrySet()) {

            tableModel.addRow(new Object[] {
                entry.getKey(),
                "OUTPUT",
                entry.getValue() ? 1 : 0
            });
        }

        summaryLabel.setText(
            "Simulation completed successfully"
            + " | Inputs: " + inputs.size()
            + " | Outputs: " + outputs.size()
        );

        summaryLabel.setForeground(
            new Color(22, 101, 52)
        );
    }

    public void clearResults() {

        tableModel.setRowCount(0);

        summaryLabel.setText(
            "No simulation performed"
        );

        summaryLabel.setForeground(
            Color.DARK_GRAY
        );
    }
}
