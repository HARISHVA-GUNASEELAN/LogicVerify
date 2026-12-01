
package com.logicverify.ui;

import com.logicverify.circuit.*;
import com.logicverify.simulation.*;

import javax.swing.*;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ExecutionException;
import com.logicverify.verification.*;
import com.logicverify.fault.*;
import com.logicverify.report.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.filechooser.FileNameExtensionFilter;

public class MainFrame extends JFrame {

    private Circuit circuit = new Circuit();

    private final CircuitValidator validator =
        new CircuitValidator();

    private final CircuitSimulator simulator =
        new CircuitSimulator();

    private JLabel statusLabel;

    private CircuitCanvas circuitCanvas;

    private JTabbedPane resultsPanel;

    private SimulationPanel simulationPanel;

    private final TruthTableGenerator truthTableGenerator =
    new TruthTableGenerator();

    private TruthTablePanel truthTablePanel;

    private boolean generatingTruthTable = false;

    private final CircuitVerifier verifier =
    new CircuitVerifier();

    private VerificationPanel verificationPanel;

    private Circuit verificationCircuit;

    private int verificationNodeCount;

    private int verificationConnectionCount;

    private boolean verificationRunning = false;

    private final FaultAnalyzer faultAnalyzer =
    new FaultAnalyzer();

    private FaultAnalysisPanel faultAnalysisPanel;

    private boolean faultAnalysisRunning = false;

    private static final int MAX_FAULT_ANALYSIS_INPUTS = 10;

    private final ReportGenerator reportGenerator =
    new ReportGenerator();

    private final ReportExporter reportExporter =
        new ReportExporter();

    private List<VerificationResult> latestVerificationResults =
        List.of();

    private FaultCoverageReport latestFaultReport;

    private Circuit latestVerificationCircuit;

    private Circuit latestFaultCircuit;

    private int latestVerificationNodeCount;
    private int latestVerificationConnectionCount;

    private int latestFaultNodeCount;
    private int latestFaultConnectionCount;

    public MainFrame() {

        initializeFrame();

        initializeComponents();
    }

    // Initialize application window
    private void initializeFrame() {

        setTitle(
            "LogicVerify - Digital Circuit Verification"
        );

        setSize(1200, 800);

        setMinimumSize(new Dimension(900, 600));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
    }

    // Initialize GUI components
    private void initializeComponents() {

        setJMenuBar(createMenuBar());

        add(createToolBar(), BorderLayout.NORTH);

        add(createComponentPalette(), BorderLayout.WEST);

        circuitCanvas = new CircuitCanvas(
            circuit,
            this::setStatus
        );

        resultsPanel = createResultsPanel();

        JSplitPane splitPane = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            circuitCanvas,
            resultsPanel
        );

        splitPane.setResizeWeight(0.70);

        splitPane.setDividerLocation(450);

        add(splitPane, BorderLayout.CENTER);

        add(createStatusBar(), BorderLayout.SOUTH);
    }

    // Application menu
    private JMenuBar createMenuBar() {

        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem newCircuit =
            new JMenuItem("New Circuit");

        JMenuItem exit =
            new JMenuItem("Exit");

        newCircuit.addActionListener(
            e -> resetCircuit()
        );

        exit.addActionListener(
            e -> dispose()
        );

        fileMenu.add(newCircuit);

        JMenuItem exportReportItem =
            new JMenuItem("Export Report");

        exportReportItem.addActionListener(
            e -> exportReport()
        );

        fileMenu.add(exportReportItem);

        fileMenu.addSeparator();

        fileMenu.add(exit);

        JMenu circuitMenu = new JMenu("Circuit");

        JMenuItem validate =
            new JMenuItem("Validate Circuit");

        validate.addActionListener(
            e -> validateCircuit()
        );

        circuitMenu.add(validate);

        JMenu simulationMenu =
            new JMenu("Simulation");

        JMenuItem runSimulation =
            new JMenuItem("Run Simulation");

        runSimulation.addActionListener(
            e -> simulateCircuit()
        );

        simulationMenu.add(runSimulation);

        JMenuItem generateTable =
            new JMenuItem("Generate Truth Table");

        generateTable.addActionListener(
            e -> generateTruthTable()
        );

        simulationMenu.add(generateTable);

        JMenu helpMenu = new JMenu("Help");

        JMenuItem about = new JMenuItem("About");

        about.addActionListener(e ->
            JOptionPane.showMessageDialog(
                this,
                "LogicVerify v1.0\n" +
                "Digital Logic Circuit Simulation\n" +
                "and Automated Verification Framework",
                "About LogicVerify",
                JOptionPane.INFORMATION_MESSAGE
            )
        );

        helpMenu.add(about);

        menuBar.add(fileMenu);

        menuBar.add(circuitMenu);

        menuBar.add(simulationMenu);

        menuBar.add(helpMenu);

        return menuBar;
    }

    // Application toolbar
    
    
    private JToolBar createToolBar() {

        JToolBar toolBar = new JToolBar();

        toolBar.setFloatable(false);

        JButton newButton =
            new JButton("New Circuit");

        newButton.addActionListener(
            e -> resetCircuit()
        );

        JButton validateButton =
            new JButton("Validate");

        validateButton.addActionListener(
            e -> validateCircuit()
        );

        JButton simulateButton =
            new JButton("Simulate");

        simulateButton.addActionListener(
            e -> simulateCircuit()
        );

        JButton truthTableButton =
            new JButton("Truth Table");

        truthTableButton.addActionListener(
            e -> generateTruthTable()
        );

        JButton verifyButton =
            new JButton("Verify");

        verifyButton.addActionListener(
            e -> prepareVerification()
        );

        JButton faultButton =
            new JButton("Fault Analysis");

        faultButton.addActionListener(
            e -> runFaultAnalysis()
        );

        JButton exportButton =
            new JButton("Export Report");

        exportButton.addActionListener(
            e -> exportReport()
        );

        toolBar.add(newButton);

        toolBar.addSeparator();

        toolBar.add(validateButton);

        toolBar.add(simulateButton);

        toolBar.add(truthTableButton);

        toolBar.add(verifyButton);

        toolBar.add(faultButton);

        toolBar.add(exportButton);

        return toolBar;
    }




    // Component palette
    private JPanel createComponentPalette() {

        JPanel palette = new JPanel();

        palette.setLayout(
            new BoxLayout(palette, BoxLayout.Y_AXIS)
        );

        palette.setPreferredSize(
            new Dimension(160, 0)
        );

        palette.setBorder(
            BorderFactory.createTitledBorder("Components")
        );

        String[] components = {
            "INPUT",
            "OUTPUT",
            "AND",
            "OR",
            "NOT",
            "NAND",
            "NOR",
            "XOR",
            "XNOR"
        };

        for (String component : components) {

            JButton button = new JButton(component);

            button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
            );

            button.setAlignmentX(
                Component.CENTER_ALIGNMENT
            );

            button.addActionListener(
                e -> circuitCanvas
                    .setSelectedComponent(component)
            );

            palette.add(button);

            palette.add(
                Box.createVerticalStrut(6)
            );
        }

        palette.add(Box.createVerticalGlue());

        return palette;
    }

    // Results panel
    
        
    
    private JTabbedPane createResultsPanel() {

        JTabbedPane tabs = new JTabbedPane();

        simulationPanel = new SimulationPanel();

        truthTablePanel = new TruthTablePanel();

        verificationPanel = new VerificationPanel(
            this::runVerification
        );

        faultAnalysisPanel =
            new FaultAnalysisPanel();

        tabs.addTab(
            "Simulation",
            simulationPanel
        );

        tabs.addTab(
            "Truth Table",
            truthTablePanel
        );

        tabs.addTab(
            "Verification",
            verificationPanel
        );

        tabs.addTab(
            "Fault Analysis",
            faultAnalysisPanel
        );

        return tabs;
    }


    // Status bar
    private JPanel createStatusBar() {

        JPanel statusBar = new JPanel(
            new BorderLayout()
        );

        statusBar.setBorder(
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        statusLabel = new JLabel("Ready");

        statusBar.add(
            statusLabel,
            BorderLayout.WEST
        );

        JLabel version =
            new JLabel("LogicVerify v1.0");

        statusBar.add(
            version,
            BorderLayout.EAST
        );

        return statusBar;
    }

    // Validate circuit
    private void validateCircuit() {

        try {

            java.util.List<String> order =
                validator.validate(circuit);

            setStatus("Circuit validation successful");

            JOptionPane.showMessageDialog(
                this,
                "Circuit is valid.\n\n"
                + "Total nodes: "
                + circuit.getNodeCount()
                + "\nTotal connections: "
                + circuit.getConnectionCount()
                + "\n\nEvaluation order:\n"
                + String.join(" -> ", order),
                "Validation Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            showError(
                "Circuit Validation Failed",
                e.getMessage()
            );
        }
    }

    // Collect input values from user
    private Map<String, Boolean> collectInputValues() {

        JPanel inputPanel = new JPanel(
            new GridLayout(0, 2, 10, 10)
        );

        Map<String, JComboBox<String>> inputFields =
            new LinkedHashMap<>();

        for (CircuitNode node : circuit.getNodes()) {

            if (node.getType() != NodeType.INPUT) {

                continue;
            }

            JLabel label = new JLabel(
                node.getId() + ":"
            );

            JComboBox<String> comboBox =
                new JComboBox<>(
                    new String[]{"0", "1"}
                );

            inputFields.put(
                node.getId(),
                comboBox
            );

            inputPanel.add(label);

            inputPanel.add(comboBox);
        }

        JScrollPane scrollPane =
            new JScrollPane(inputPanel);

        scrollPane.setPreferredSize(
            new Dimension(
                300,
                Math.min(
                    300,
                    inputFields.size() * 40 + 15
                )
            )
        );

        int choice = JOptionPane.showConfirmDialog(
            this,
            scrollPane,
            "Assign Circuit Inputs",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {

            return null;
        }

        Map<String, Boolean> inputs =
            new LinkedHashMap<>();

        for (Map.Entry<String, JComboBox<String>> entry :
                inputFields.entrySet()) {

            boolean value =
                entry.getValue().getSelectedIndex() == 1;

            inputs.put(entry.getKey(), value);
        }

        return inputs;
    }

    // Run circuit simulation
    private void simulateCircuit() {

        simulationPanel.clearResults();

        try {

            // Validate circuit before collecting inputs
            validator.validate(circuit);

            Map<String, Boolean> inputs =
                collectInputValues();

            if (inputs == null) {

                setStatus("Simulation cancelled");

                return;
            }

            // Execute backend simulation
            Map<String, Boolean> outputs =
                simulator.simulate(circuit, inputs);

            // Display calculated results
            simulationPanel.displayResults(
                inputs,
                outputs
            );

            resultsPanel.setSelectedComponent(
                simulationPanel
            );

            setStatus(
                "Simulation completed successfully"
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            showError(
                "Simulation Failed",
                e.getMessage()
            );
        }
    }

    // Display error message
    private void showError(
            String title,
            String message) {

        setStatus(title + ": " + message);

        JOptionPane.showMessageDialog(
            this,
            message,
            title,
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Update application status
    private void setStatus(String message) {

        statusLabel.setText(message);
    }

    // Reset entire circuit
    private void resetCircuit() {

        circuit = new Circuit();

        circuitCanvas.resetCircuit(circuit);

        simulationPanel.clearResults();

        truthTablePanel.clearResults();

        verificationPanel.clearResults();

        faultAnalysisPanel.clearResults();

        verificationCircuit = null;

        latestVerificationResults = List.of();

        latestFaultReport = null;

        latestVerificationCircuit = null;

        latestFaultCircuit = null;

        setStatus("New circuit created");
    }


    private void generateTruthTable() {

        if (generatingTruthTable) {

            setStatus(
                "Truth table generation is already running"
            );

            return;
        }

        try {

            validator.validate(circuit);

        } catch (IllegalArgumentException |
                IllegalStateException e) {

            showError(
                "Truth Table Generation Failed",
                e.getMessage()
            );

            return;
        }

        // Create an independent circuit snapshot
        Circuit snapshot = new Circuit();

        for (CircuitNode node : circuit.getNodes()) {

            snapshot.addNode(node);
        }

        for (Connection connection :
                circuit.getConnections()) {

            snapshot.addConnection(connection);
        }

        Circuit originalCircuit = circuit;

        truthTablePanel.clearResults();

        generatingTruthTable = true;

        setStatus("Generating truth table...");

        setCursor(
            Cursor.getPredefinedCursor(
                Cursor.WAIT_CURSOR
            )
        );

        SwingWorker<List<TruthTableRow>, Void> worker =
            new SwingWorker<>() {

                @Override
                protected List<TruthTableRow> doInBackground() {

                    return truthTableGenerator.generate(
                        snapshot
                    );
                }

                @Override
                protected void done() {

                    try {

                        List<TruthTableRow> rows = get();

                        // Discard results if circuit was modified
                        if (circuit != originalCircuit ||
                            circuit.getNodeCount() !=
                                snapshot.getNodeCount() ||
                            circuit.getConnectionCount() !=
                                snapshot.getConnectionCount()) {

                            setStatus(
                                "Circuit changed. Generate the truth table again."
                            );

                            return;
                        }

                        truthTablePanel.displayTruthTable(rows);

                        resultsPanel.setSelectedComponent(
                            truthTablePanel
                        );

                        setStatus(
                            "Truth table generated | "
                            + rows.size()
                            + " combinations"
                        );

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        showError(
                            "Truth Table Generation Failed",
                            "Generation interrupted"
                        );

                    } catch (ExecutionException e) {

                        Throwable cause = e.getCause();

                        showError(
                            "Truth Table Generation Failed",
                            cause == null
                                ? e.getMessage()
                                : cause.getMessage()
                        );

                    } finally {

                        generatingTruthTable = false;

                        setCursor(
                            Cursor.getDefaultCursor()
                        );
                    }
                }
            };

        worker.execute();
    }

    private void prepareVerification() {

        if (verificationRunning) {

            setStatus("Verification is already running");

            return;
        }

        try {

            validator.validate(circuit);

            verificationPanel.prepareTestVectors(
                circuit
            );

            verificationCircuit = circuit;

            verificationNodeCount =
                circuit.getNodeCount();

            verificationConnectionCount =
                circuit.getConnectionCount();

            resultsPanel.setSelectedComponent(
                verificationPanel
            );

            setStatus(
                "Enter expected output values "
                + "and click Run Verification"
            );

        } catch (IllegalArgumentException |
                IllegalStateException e) {

            verificationCircuit = null;

            verificationPanel.clearResults();

            showError(
                "Verification Preparation Failed",
                e.getMessage()
            );
        }
    }



    private void runVerification() {

        if (verificationRunning) {

            return;
        }

        // Ensure the circuit has not changed
        if (circuit != verificationCircuit ||
            circuit.getNodeCount() !=
                verificationNodeCount ||
            circuit.getConnectionCount() !=
                verificationConnectionCount) {

            verificationPanel.clearResults();

            showError(
                "Circuit Changed",
                "Prepare the test vectors again"
            );

            return;
        }

        List<TestVector> vectors;

        try {

            validator.validate(circuit);

            vectors =
                verificationPanel.getTestVectors();

        } catch (IllegalArgumentException |
                IllegalStateException e) {

            showError(
                "Verification Failed",
                e.getMessage()
            );

            return;
        }

        // Create independent circuit snapshot
        Circuit snapshot = new Circuit();

        for (CircuitNode node : circuit.getNodes()) {

            snapshot.addNode(node);
        }

        for (Connection connection :
                circuit.getConnections()) {

            snapshot.addConnection(connection);
        }

        Circuit originalCircuit = circuit;

        latestVerificationResults = List.of();

        latestVerificationCircuit = null;

        verificationRunning = true;

        verificationPanel.setVerificationRunning(true);

        setStatus("Running functional verification...");

        SwingWorker<List<VerificationResult>, Void> worker =
            new SwingWorker<>() {

                @Override
                protected List<VerificationResult>
                        doInBackground() {

                    return verifier.verifyAll(
                        snapshot,
                        vectors
                    );
                }

                @Override
                protected void done() {

                    try {

                        List<VerificationResult> results =
                            get();

                        // Discard outdated results
                        if (circuit != originalCircuit ||
                            circuit.getNodeCount() !=
                                snapshot.getNodeCount() ||
                            circuit.getConnectionCount() !=
                                snapshot.getConnectionCount()) {

                            verificationPanel.clearResults();

                            setStatus(
                                "Circuit changed. "
                                + "Prepare verification again."
                            );

                            return;
                        }

                        verificationPanel.displayResults(
                            results
                        );

                        latestVerificationResults = List.copyOf(results);

                        latestVerificationCircuit = circuit;

                        latestVerificationNodeCount =
                            circuit.getNodeCount();

                        latestVerificationConnectionCount =
                            circuit.getConnectionCount();

                        long passed = results.stream()
                            .filter(
                                VerificationResult::isPassed
                            )
                            .count();

                        long failed =
                            results.size() - passed;

                        resultsPanel.setSelectedComponent(
                            verificationPanel
                        );

                        setStatus(
                            "Verification completed"
                            + " | Passed: " + passed
                            + " | Failed: " + failed
                        );

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        showError(
                            "Verification Failed",
                            "Verification interrupted"
                        );

                    } catch (ExecutionException e) {

                        Throwable cause = e.getCause();

                        showError(
                            "Verification Failed",
                            cause == null
                                ? e.getMessage()
                                : cause.getMessage()
                        );

                    } finally {

                        verificationRunning = false;

                        verificationPanel
                            .setVerificationRunning(false);
                    }
                }
            };

        worker.execute();
    }


    private void runFaultAnalysis() {

        if (faultAnalysisRunning) {

            setStatus(
                "Fault analysis is already running"
            );

            return;
        }

        try {

            validator.validate(circuit);

        } catch (IllegalArgumentException |
                IllegalStateException e) {

            showError(
                "Fault Analysis Failed",
                e.getMessage()
            );

            return;
        }

        // Select analysis mode
        String[] options = {
            "Exhaustive Analysis",
            "Single Test Vector",
            "Cancel"
        };

        int choice = JOptionPane.showOptionDialog(
            this,
            "Select the fault analysis mode.\n\n"
            + "Exhaustive: Test all input combinations.\n"
            + "Single Vector: Test selected input values.",
            "Fault Analysis Mode",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == -1 || choice == 2) {

            setStatus("Fault analysis cancelled");

            return;
        }

        boolean exhaustive = choice == 0;

        long inputCount = circuit.getNodes()
            .stream()
            .filter(
                node -> node.getType() == NodeType.INPUT
            )
            .count();

        if (exhaustive &&
            inputCount > MAX_FAULT_ANALYSIS_INPUTS) {

            showError(
                "Input Limit Exceeded",
                "Exhaustive fault analysis supports "
                + "a maximum of "
                + MAX_FAULT_ANALYSIS_INPUTS
                + " inputs."
            );

            return;
        }

        // Collect inputs for single-vector analysis
        Map<String, Boolean> selectedInputs =
            exhaustive ? null : collectInputValues();

        if (!exhaustive && selectedInputs == null) {

            setStatus("Fault analysis cancelled");

            return;
        }

        // Create independent circuit snapshot
        Circuit snapshot = new Circuit();

        for (CircuitNode node : circuit.getNodes()) {

            snapshot.addNode(node);
        }

        for (Connection connection :
                circuit.getConnections()) {

            snapshot.addConnection(connection);
        }

        Circuit originalCircuit = circuit;

        faultAnalysisPanel.clearResults();

        latestFaultReport = null;

        latestFaultCircuit = null;

        faultAnalysisRunning = true;

        resultsPanel.setSelectedComponent(
            faultAnalysisPanel
        );

        setStatus("Running fault analysis...");

        SwingWorker<FaultCoverageReport, Void> worker =
            new SwingWorker<>() {

                @Override
                protected FaultCoverageReport
                        doInBackground() {

                    if (exhaustive) {

                        return faultAnalyzer.analyzeAll(
                            snapshot
                        );
                    }

                    return faultAnalyzer.analyze(
                        snapshot,
                        List.of(selectedInputs)
                    );
                }

                @Override
                protected void done() {

                    try {

                        FaultCoverageReport report =
                            get();

                        // Reject outdated results
                        if (circuit != originalCircuit ||
                            circuit.getNodeCount() !=
                                snapshot.getNodeCount() ||
                            circuit.getConnectionCount() !=
                                snapshot.getConnectionCount()) {

                            setStatus(
                                "Circuit changed. "
                                + "Run fault analysis again."
                            );

                            return;
                        }

                        faultAnalysisPanel.displayReport(
                            report
                        );

                        latestFaultReport = report;

                        latestFaultCircuit = circuit;

                        latestFaultNodeCount =
                            circuit.getNodeCount();

                        latestFaultConnectionCount =
                            circuit.getConnectionCount();

                        resultsPanel.setSelectedComponent(
                            faultAnalysisPanel
                        );

                        setStatus(
                            String.format(
                                "Fault analysis completed"
                                + " | Detected: %d/%d"
                                + " | Coverage: %.2f%%",
                                report.getDetectedFaults(),
                                report.getTotalFaults(),
                                report.getFaultCoverage()
                            )
                        );

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        showError(
                            "Fault Analysis Failed",
                            "Analysis interrupted"
                        );

                    } catch (ExecutionException e) {

                        Throwable cause = e.getCause();

                        showError(
                            "Fault Analysis Failed",
                            cause == null
                                ? e.getMessage()
                                : cause.getMessage()
                        );

                    } finally {

                        faultAnalysisRunning = false;
                    }
                }
            };

        worker.execute();
    }

    
    private boolean hasValidVerificationResults() {

        return !latestVerificationResults.isEmpty()

            && circuit == latestVerificationCircuit

            && circuit.getNodeCount()
                == latestVerificationNodeCount

            && circuit.getConnectionCount()
                == latestVerificationConnectionCount;
    }

    private boolean hasValidFaultReport() {

        return latestFaultReport != null

            && circuit == latestFaultCircuit

            && circuit.getNodeCount()
                == latestFaultNodeCount

            && circuit.getConnectionCount()
                == latestFaultConnectionCount;
    }


    private void exportReport() {

        if (verificationRunning || faultAnalysisRunning) {

            setStatus(
                "Wait for the current analysis to complete"
            );

            return;
        }

        try {

            validator.validate(circuit);

            boolean validVerification =
                hasValidVerificationResults();

            boolean validFaultReport =
                hasValidFaultReport();

            String[] options = {
                "Complete TXT Report",
                "Verification CSV",
                "Fault Analysis CSV",
                "Cancel"
            };

            int choice = JOptionPane.showOptionDialog(
                this,
                "Select the report format.",
                "Export Report",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == -1 || choice == 3) {

                setStatus("Report export cancelled");

                return;
            }

            String content;
            String extension;
            String defaultFileName;

            switch (choice) {

                case 0 -> {

                    content =
                        reportGenerator.generateTextReport(
                            circuit,

                            validVerification
                                ? latestVerificationResults
                                : List.of(),

                            validFaultReport
                                ? latestFaultReport
                                : null
                        );

                    extension = "txt";

                    defaultFileName =
                        "LogicVerify_Report.txt";
                }

                case 1 -> {

                    if (!validVerification) {

                        showError(
                            "Export Failed",
                            "Run functional verification "
                            + "for the current circuit first."
                        );

                        return;
                    }

                    content =
                        reportGenerator
                            .generateVerificationCsv(
                                latestVerificationResults
                            );

                    extension = "csv";

                    defaultFileName =
                        "LogicVerify_Verification.csv";
                }

                case 2 -> {

                    if (!validFaultReport) {

                        showError(
                            "Export Failed",
                            "Run fault analysis "
                            + "for the current circuit first."
                        );

                        return;
                    }

                    content =
                        reportGenerator.generateFaultCsv(
                            latestFaultReport
                        );

                    extension = "csv";

                    defaultFileName =
                        "LogicVerify_FaultAnalysis.csv";
                }

                default -> {

                    return;
                }
            }

            JFileChooser fileChooser =
                new JFileChooser();

            fileChooser.setDialogTitle(
                "Save LogicVerify Report"
            );

            fileChooser.setAcceptAllFileFilterUsed(
                false
            );

            fileChooser.setFileFilter(
                new FileNameExtensionFilter(
                    extension.toUpperCase()
                        + " Files",
                    extension
                )
            );

            fileChooser.setSelectedFile(
                new java.io.File(defaultFileName)
            );

            int result = fileChooser.showSaveDialog(this);

            if (result != JFileChooser.APPROVE_OPTION) {

                setStatus("Report export cancelled");

                return;
            }

            Path path = fileChooser
                .getSelectedFile()
                .toPath();

            if (!path.toString()
                    .toLowerCase(java.util.Locale.ROOT)
                    .endsWith("." + extension)) {

                path = Path.of(
                    path.toString() + "." + extension
                );
            }

            // Confirm before overwriting
            if (Files.exists(path)) {

                int overwrite =
                    JOptionPane.showConfirmDialog(
                        this,
                        "The selected file already exists.\n"
                        + "Do you want to overwrite it?",
                        "Confirm Overwrite",
                        JOptionPane.YES_NO_OPTION
                    );

                if (overwrite != JOptionPane.YES_OPTION) {

                    setStatus("Report export cancelled");

                    return;
                }
            }

            reportExporter.export(path, content);

            setStatus(
                "Report exported successfully: "
                + path.getFileName()
            );

            JOptionPane.showMessageDialog(
                this,
                "Report exported successfully.\n\n"
                + path.toAbsolutePath(),
                "Export Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException |
                IllegalArgumentException |
                IllegalStateException e) {

            showError(
                "Report Export Failed",
                e.getMessage()
            );
        }
    }


}
