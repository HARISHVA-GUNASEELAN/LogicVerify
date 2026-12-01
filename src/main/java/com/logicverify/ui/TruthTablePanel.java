
package com.logicverify.ui;

import com.logicverify.simulation.TruthTableRow;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TruthTablePanel extends JPanel {

    private final DefaultTableModel tableModel;

    private final JTable truthTable;

    private final JLabel summaryLabel;

    public TruthTablePanel() {

        setLayout(new BorderLayout(5, 5));

        setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        tableModel = new DefaultTableModel() {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        truthTable = new JTable(tableModel);

        truthTable.setRowHeight(25);

        truthTable.setFillsViewportHeight(true);

        truthTable.getTableHeader()
            .setReorderingAllowed(false);

        truthTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        summaryLabel = new JLabel(
            "No truth table generated"
        );

        add(summaryLabel, BorderLayout.NORTH);

        add(
            new JScrollPane(truthTable),
            BorderLayout.CENTER
        );
    }

    // Display generated truth table
    public void displayTruthTable(
            List<TruthTableRow> rows) {

        clearResults();

        if (rows == null || rows.isEmpty()) {

            return;
        }

        TruthTableRow firstRow = rows.get(0);

        List<String> inputIds = new ArrayList<>(
            firstRow.getInputs().keySet()
        );

        List<String> outputIds = new ArrayList<>(
            firstRow.getOutputs().keySet()
        );

        // Create column names
        List<String> columns = new ArrayList<>();

        columns.add("S.No");

        for (String id : inputIds) {

            columns.add(id + " (IN)");
        }

        for (String id : outputIds) {

            columns.add(id + " (OUT)");
        }

        // Create table data
        Object[][] data =
            new Object[rows.size()][columns.size()];

        for (int i = 0; i < rows.size(); i++) {

            TruthTableRow row = rows.get(i);

            int columnIndex = 0;

            data[i][columnIndex++] = i + 1;

            for (String id : inputIds) {

                data[i][columnIndex++] =
                    row.getInputs().get(id) ? 1 : 0;
            }

            for (String id : outputIds) {

                data[i][columnIndex++] =
                    row.getOutputs().get(id) ? 1 : 0;
            }
        }

        tableModel.setDataVector(
            data,
            columns.toArray()
        );

        configureColumns(inputIds.size());

        summaryLabel.setText(
            "Truth table generated successfully"
            + " | Inputs: " + inputIds.size()
            + " | Outputs: " + outputIds.size()
            + " | Combinations: " + rows.size()
        );

        summaryLabel.setForeground(
            new Color(22, 101, 52)
        );
    }

    // Configure table column appearance
    private void configureColumns(int inputCount) {

        DefaultTableCellRenderer centerRenderer =
            new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        DefaultTableCellRenderer outputRenderer =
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

                        if (Integer.valueOf(1).equals(value)) {

                            component.setBackground(
                                new Color(220, 252, 231)
                            );

                            component.setForeground(
                                new Color(22, 101, 52)
                            );

                        } else {

                            component.setBackground(
                                new Color(241, 245, 249)
                            );

                            component.setForeground(
                                Color.DARK_GRAY
                            );
                        }
                    }

                    return component;
                }
            };

        for (int i = 0;
                i < truthTable.getColumnCount();
                i++) {

            truthTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(i == 0 ? 60 : 100);

            if (i > inputCount) {

                truthTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(outputRenderer);

            } else {

                truthTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
            }
        }
    }

    // Clear previous results
    public void clearResults() {

        tableModel.setRowCount(0);

        tableModel.setColumnCount(0);

        summaryLabel.setText(
            "No truth table generated"
        );

        summaryLabel.setForeground(
            Color.DARK_GRAY
        );
    }
}
