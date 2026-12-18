
package vn.seminar.gui;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PerformanceDemo extends JFrame {

    // GUI components
    private JTextField inputField;

    private JButton submitButton;
    private JButton clearButton;
    private JButton testButton;
    private JButton loadTestButton;
    private JButton startMonitorButton;
    private JButton stopMonitorButton;
    private JButton exportButton;

    private JLabel statusLabel;
    private JLabel monitorLabel;

    // EventQueue monitor
    private final EventQueueMonitor eventMonitor;

    // Operation performance samples
    private final List<Sample> samples =
            new ArrayList<Sample>();

    private int sequence = 0;
    private int testCount = 0;

    private Timer replayTimer;
    private boolean loadTestRunning = false;

    // Constructor
    public PerformanceDemo(EventQueueMonitor monitor) {

        this.eventMonitor = monitor;

        setTitle("SEMINAR 15 - JAVA PERFORMANCE TEST V4");
        setSize(850, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();
    }

    // ==========================================
    // 1. CREATE INTERFACE
    // ==========================================

    private void createInterface() {

        JPanel mainPanel = new JPanel(
                new GridLayout(9, 1, 10, 10)
        );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 35, 25, 35
                )
        );

        JLabel title = new JLabel(
                "JAVA INTERACTIVE APPLICATION",
                SwingConstants.CENTER
        );

        title.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        JLabel subtitle = new JLabel(
                "AUTOMATED PERFORMANCE TESTING - V4",
                SwingConstants.CENTER
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        inputField = new JTextField();
        inputField.setFont(
                new Font("Arial", Font.PLAIN, 16)
        );

        submitButton = new JButton("SUBMIT");
        clearButton = new JButton("CLEAR");

        testButton = new JButton(
                "RUN AUTOMATED TEST - 30 EVENTS"
        );

        loadTestButton = new JButton(
                "RUN LOAD TEST - 10 / 30 / 50 / 100"
        );

        startMonitorButton = new JButton(
                "START EVENTQUEUE MONITORING"
        );

        stopMonitorButton = new JButton(
                "STOP EVENTQUEUE MONITORING"
        );

        exportButton = new JButton(
                "EXPORT EVENTQUEUE CSV"
        );

        statusLabel = new JLabel(
                "Ready - Enter data to start",
                SwingConstants.CENTER
        );

        monitorLabel = new JLabel(
                "EventQueue Monitor: ACTIVE",
                SwingConstants.CENTER
        );

        monitorLabel.setForeground(
                new Color(20, 130, 70)
        );

        JPanel operationPanel = new JPanel();
        operationPanel.add(submitButton);
        operationPanel.add(clearButton);

        JPanel monitorPanel = new JPanel();
        monitorPanel.add(startMonitorButton);
        monitorPanel.add(stopMonitorButton);

        JPanel titlePanel = new JPanel(
                new GridLayout(2, 1)
        );

        titlePanel.add(title);
        titlePanel.add(subtitle);

        mainPanel.add(titlePanel);
        mainPanel.add(inputField);
        mainPanel.add(operationPanel);
        mainPanel.add(testButton);
        mainPanel.add(loadTestButton);
        mainPanel.add(monitorPanel);
        mainPanel.add(exportButton);
        mainPanel.add(monitorLabel);
        mainPanel.add(statusLabel);

        add(mainPanel);

        // Button events
        submitButton.addActionListener(
                e -> submitData()
        );

        clearButton.addActionListener(
                e -> clearData()
        );

        testButton.addActionListener(
                e -> startAutomatedTest()
        );

        loadTestButton.addActionListener(
                e -> runLoadTests()
        );

        startMonitorButton.addActionListener(
                e -> startMonitoring()
        );

        stopMonitorButton.addActionListener(
                e -> stopMonitoring()
        );

        exportButton.addActionListener(
                e -> exportEventQueueData()
        );
    }

    // ==========================================
    // 2. INPUT VALIDATION
    // ==========================================

    public static boolean isValidInput(String input) {

        return input != null
                && !input.trim().isEmpty();
    }

    // ==========================================
    // 3. SUBMIT OPERATION
    // ==========================================

    private void submitData() {

        long start = System.nanoTime();

        String data = inputField.getText();

        String resultStatus;

        if (!isValidInput(data)) {

            statusLabel.setText("Input is required");
            resultStatus = "FAILED";

        } else {

            statusLabel.setText("Submitted: " + data);
            resultStatus = "SUCCESS";
        }

        long duration = System.nanoTime() - start;

        recordSample(
                "SUBMIT",
                duration,
                resultStatus
        );
    }

    // ==========================================
    // 4. CLEAR OPERATION
    // ==========================================

    private void clearData() {

        long start = System.nanoTime();

        inputField.setText("");
        statusLabel.setText("Data cleared");

        long duration = System.nanoTime() - start;

        recordSample(
                "CLEAR",
                duration,
                "SUCCESS"
        );
    }

    // ==========================================
    // 5. RECORD OPERATION PERFORMANCE
    // ==========================================

    private void recordSample(
            String operation,
            long durationNs,
            String status) {

        sequence++;

        samples.add(
                new Sample(
                        sequence,
                        operation,
                        durationNs,
                        status
                )
        );

        System.out.printf(
                Locale.US,
                "%s : %.6f ms - %s%n",
                operation,
                durationNs / 1000000.0,
                status
        );
    }

    // ==========================================
    // 6. EVENTQUEUE MONITORING
    // ==========================================

    private void startMonitoring() {

        eventMonitor.startMonitoring();

        monitorLabel.setText(
                "EventQueue Monitor: ACTIVE"
        );

        monitorLabel.setForeground(
                new Color(20, 130, 70)
        );

        statusLabel.setText(
                "EventQueue monitoring started."
        );
    }

    private void stopMonitoring() {

        eventMonitor.stopMonitoring();

        monitorLabel.setText(
                "EventQueue Monitor: STOPPED"
        );

        monitorLabel.setForeground(Color.RED);

        statusLabel.setText(
                "EventQueue monitoring stopped."
        );
    }

    // ==========================================
    // 7. AUTOMATED TEST - 30 INTERACTIONS
    // ==========================================

    private void startAutomatedTest() {

        if (replayTimer != null
                && replayTimer.isRunning()) {
            return;
        }

        if (loadTestRunning) {
            return;
        }

        // Reset previous test data
        samples.clear();
        sequence = 0;
        testCount = 0;

        testButton.setEnabled(false);
        loadTestButton.setEnabled(false);
        submitButton.setEnabled(false);
        clearButton.setEnabled(false);

        statusLabel.setText(
                "Automated testing in progress..."
        );

        replayTimer = new Timer(100, e -> {

            if (testCount >= 30) {

                replayTimer.stop();
                finishAutomatedTest();
                return;
            }

            // Alternate between SUBMIT and CLEAR.
            // Call methods directly because buttons are disabled.
            if (testCount % 2 == 0) {

                inputField.setText(
                        "Test data " + (testCount + 1)
                );

                submitData();

            } else {

                clearData();
            }

            testCount++;
        });

        replayTimer.start();
    }

    // ==========================================
    // 8. FINISH AUTOMATED TEST
    // ==========================================

    private void finishAutomatedTest() {

        // Re-enable controls
        testButton.setEnabled(true);
        loadTestButton.setEnabled(true);
        submitButton.setEnabled(true);
        clearButton.setEnabled(true);

        // Verify actual recorded samples
        if (samples.size() != 30) {

            statusLabel.setText(
                    "Automated test failed: incorrect sample count."
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Expected 30 samples, but recorded "
                    + samples.size() + ".",
                    "Automated Test Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        String runId = createRunId();

        Path csv = Paths.get(
                "performance-results-" + runId + ".csv"
        );

        try {

            exportOperationCSV(csv);

            printOperationStatistics();

            eventMonitor.printReport();

            statusLabel.setText(
                    "Automated test completed successfully."
            );

            JOptionPane.showMessageDialog(
                    this,
                    "30 automated interactions completed.\n\n"
                    + "Recorded samples: " + samples.size()
                    + "\n\nReport:\n"
                    + csv.toAbsolutePath(),
                    "Automated Test Completed",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            showError(ex);
        }
    }

    // ==========================================
    // 9. LOAD TEST V4
    // ==========================================

    private void runLoadTests() {

        if (loadTestRunning) {
            return;
        }

        if (replayTimer != null
                && replayTimer.isRunning()) {
            return;
        }

        loadTestRunning = true;

        loadTestButton.setEnabled(false);
        testButton.setEnabled(false);

        submitButton.setEnabled(false);
        clearButton.setEnabled(false);

        startMonitorButton.setEnabled(false);
        stopMonitorButton.setEnabled(false);
        exportButton.setEnabled(false);

        statusLabel.setText(
                "V4 Load Testing in progress..."
        );

        Thread worker = new Thread(() -> {

            int[] loads = {10, 30, 50, 100};

            List<LoadTestRunner.LoadResult> results =
                    new ArrayList<LoadTestRunner.LoadResult>();

            String errorMessage = null;
            Path report = null;

            try {

                for (int load : loads) {

                    LoadTestRunner.LoadResult result =
                            LoadTestRunner.runTest(load, 5);

                    results.add(result);

                    LoadTestRunner.printResult(
                            load,
                            result
                    );
                }

                String runId = createRunId();

                report = Paths.get(
                        "load-test-results-" + runId + ".csv"
                );

                exportLoadTestCSV(
                        report,
                        loads,
                        results
                );

                System.out.println();
                System.out.println(
                        "LOAD TEST REPORT: "
                        + report.toAbsolutePath()
                );

            } catch (Exception ex) {

                errorMessage = ex.getMessage();
                ex.printStackTrace();
            }

            final String finalError = errorMessage;
            final Path finalReport = report;

            SwingUtilities.invokeLater(() -> {

                loadTestRunning = false;

                loadTestButton.setEnabled(true);
                testButton.setEnabled(true);

                submitButton.setEnabled(true);
                clearButton.setEnabled(true);

                startMonitorButton.setEnabled(true);
                stopMonitorButton.setEnabled(true);
                exportButton.setEnabled(true);

                if (finalError == null) {

                    statusLabel.setText(
                            "V4 Load Testing completed."
                    );

                    JOptionPane.showMessageDialog(
                            this,
                            "All four load scenarios completed.\n\n"
                            + "10 / 30 / 50 / 100 requests\n\n"
                            + "Report:\n"
                            + finalReport.toAbsolutePath(),
                            "V4 Load Test Completed",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {

                    statusLabel.setText(
                            "Load testing failed."
                    );

                    JOptionPane.showMessageDialog(
                            this,
                            "Load test error:\n" + finalError,
                            "Load Test Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            });

        }, "PerformanceLoadTestWorker");

        worker.start();
    }

    // ==========================================
    // 10. EXPORT LOAD TEST CSV
    // ==========================================

    private void exportLoadTestCSV(
            Path path,
            int[] loads,
            List<LoadTestRunner.LoadResult> results)
            throws IOException {

        try (BufferedWriter writer =
                Files.newBufferedWriter(
                        path,
                        StandardCharsets.UTF_8)) {

            writer.write(
                    "load_level,total_requests,successful,"
                    + "failed,average_ms,min_ms,max_ms,"
                    + "p50_ms,p95_ms,p99_ms,throughput_ops_sec"
            );

            writer.newLine();

            for (int i = 0; i < results.size(); i++) {

                LoadTestRunner.LoadResult r = results.get(i);

                writer.write(
                        loads[i] + ","
                        + r.totalRequests + ","
                        + r.successfulRequests + ","
                        + r.failedRequests + ","
                        + String.format(Locale.US, "%.6f", r.averageMs) + ","
                        + String.format(Locale.US, "%.6f", r.minMs) + ","
                        + String.format(Locale.US, "%.6f", r.maxMs) + ","
                        + String.format(Locale.US, "%.6f", r.p50Ms) + ","
                        + String.format(Locale.US, "%.6f", r.p95Ms) + ","
                        + String.format(Locale.US, "%.6f", r.p99Ms) + ","
                        + String.format(Locale.US, "%.6f", r.throughput)
                );

                writer.newLine();
            }
        }
    }

    // ==========================================
    // 11. EXPORT EVENTQUEUE CSV
    // ==========================================

    private void exportEventQueueData() {

        String runId = createRunId();

        Path path = Paths.get(
                "eventqueue-results-" + runId + ".csv"
        );

        try {

            eventMonitor.exportCSV(path);

            statusLabel.setText(
                    "EventQueue CSV exported successfully."
            );

            JOptionPane.showMessageDialog(
                    this,
                    "EventQueue report saved:\n"
                    + path.toAbsolutePath()
                    + "\n\nTotal events: "
                    + eventMonitor.getSampleCount(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            showError(ex);
        }
    }

    // ==========================================
    // 12. EXPORT AUTOMATED TEST CSV
    // ==========================================

    private void exportOperationCSV(Path path)
            throws IOException {

        try (BufferedWriter writer =
                Files.newBufferedWriter(
                        path,
                        StandardCharsets.UTF_8)) {

            // Separate header from EventQueue CSV
            writer.write(
                    "sequence,operation,duration_ns,duration_ms,status"
            );

            writer.newLine();

            for (Sample sample : samples) {

                writer.write(
                        sample.sequence + ","
                        + sample.operation + ","
                        + sample.durationNs + ","
                        + String.format(
                                Locale.US,
                                "%.6f",
                                sample.durationNs / 1000000.0
                        ) + ","
                        + sample.status
                );

                writer.newLine();
            }
        }

        // Verify that the exported file is not empty
        if (samples.size() != 30) {

            throw new IOException(
                    "CSV export verification failed. "
                    + "Expected 30 records."
            );
        }
    }

    // ==========================================
    // 13. PERCENTILE CALCULATION
    // ==========================================

    public static long percentileNearestRank(
            List<Long> values,
            double p) {

        if (values == null || values.isEmpty()) {
            return 0;
        }

        if (p < 0 || p > 1) {
            throw new IllegalArgumentException(
                    "Invalid percentile"
            );
        }

        List<Long> sorted =
                new ArrayList<Long>(values);

        Collections.sort(sorted);

        int index =
                (int) Math.ceil(p * sorted.size()) - 1;

        index = Math.max(
                0,
                Math.min(index, sorted.size() - 1)
        );

        return sorted.get(index);
    }

    // ==========================================
    // 14. OPERATION STATISTICS
    // ==========================================

    private void printOperationStatistics() {

        List<Long> values = new ArrayList<Long>();

        long total = 0;

        for (Sample sample : samples) {

            values.add(sample.durationNs);
            total += sample.durationNs;
        }

        if (values.isEmpty()) {
            return;
        }

        double average =
                total / (double) values.size();

        System.out.println();

        System.out.println(
                "========== OPERATION PERFORMANCE REPORT =========="
        );

        System.out.println(
                "Total samples: " + values.size()
        );

        System.out.printf(
                Locale.US,
                "Average: %.6f ms%n",
                average / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "P50: %.6f ms%n",
                percentileNearestRank(values, 0.50) / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "P95: %.6f ms%n",
                percentileNearestRank(values, 0.95) / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "P99: %.6f ms%n",
                percentileNearestRank(values, 0.99) / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "Min: %.6f ms%n",
                Collections.min(values) / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "Max: %.6f ms%n",
                Collections.max(values) / 1000000.0
        );

        System.out.println(
                "==================================================="
        );
    }

    // ==========================================
    // 15. UNIQUE RUN ID
    // ==========================================

    private String createRunId() {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "yyyyMMdd-HHmmss-SSS"
                );

        return format.format(new Date());
    }

    // ==========================================
    // 16. ERROR HANDLING
    // ==========================================

    private void showError(Exception ex) {

        statusLabel.setText(
                "Operation failed."
        );

        JOptionPane.showMessageDialog(
                this,
                "Error:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // 17. DATA MODEL
    // ==========================================

    private static class Sample {

        int sequence;
        String operation;
        long durationNs;
        String status;

        Sample(
                int sequence,
                String operation,
                long durationNs,
                String status) {

            this.sequence = sequence;
            this.operation = operation;
            this.durationNs = durationNs;
            this.status = status;
        }
    }

    // ==========================================
    // 18. MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        final EventQueueMonitor monitor =
                EventQueueMonitor.install();

        SwingUtilities.invokeLater(() -> {

            PerformanceDemo app =
                    new PerformanceDemo(monitor);

            app.setVisible(true);
        });
    }
}
