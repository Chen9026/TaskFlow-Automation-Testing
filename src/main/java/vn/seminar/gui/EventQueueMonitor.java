
package vn.seminar.gui;

import java.awt.AWTEvent;
import java.awt.EventQueue;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class EventQueueMonitor extends EventQueue {

    private static EventQueueMonitor instance;

    private final List<EventSample> samples =
            Collections.synchronizedList(
                    new ArrayList<EventSample>()
            );

    private volatile boolean monitoring = true;

    private int sequence = 0;

    private static final int MAX_SAMPLES = 10000;

    private EventQueueMonitor() {
    }

    // Install monitor only once
    public static synchronized EventQueueMonitor install() {

        if (instance == null) {

            instance = new EventQueueMonitor();

            ToolkitInstaller.install(instance);
        }

        return instance;
    }

    // Enable monitoring
    public void startMonitoring() {
        monitoring = true;
    }

    // Disable monitoring
    public void stopMonitoring() {
        monitoring = false;
    }

    public boolean isMonitoring() {
        return monitoring;
    }

    // Intercept AWT event dispatch
    @Override
    protected void dispatchEvent(AWTEvent event) {

        if (!monitoring) {

            super.dispatchEvent(event);
            return;
        }

        long start = System.nanoTime();

        try {

            super.dispatchEvent(event);

        } finally {

            long end = System.nanoTime();

            long duration = end - start;

            recordEvent(
                    event,
                    duration
            );
        }
    }

    // Save event information
    private void recordEvent(
            AWTEvent event,
            long durationNs) {

        synchronized (samples) {

            if (samples.size() >= MAX_SAMPLES) {
                return;
            }

            sequence++;

            String eventType =
                    event.getClass().getSimpleName();

            samples.add(
                    new EventSample(
                            sequence,
                            eventType,
                            durationNs
                    )
            );
        }
    }

    // Get number of recorded events
    public int getSampleCount() {

        synchronized (samples) {
            return samples.size();
        }
    }

    // Export event data to CSV
    public void exportCSV(Path path)
            throws IOException {

        Path parent = path.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        synchronized (samples) {

            try (BufferedWriter writer =
                    Files.newBufferedWriter(
                            path,
                            StandardCharsets.UTF_8)) {

                writer.write(
                        "sequence,event_type,duration_ns,duration_ms"
                );

                writer.newLine();

                for (EventSample sample : samples) {

                    writer.write(
                            sample.sequence + "," +
                            sample.eventType + "," +
                            sample.durationNs + "," +
                            String.format(
                                    Locale.US,
                                    "%.6f",
                                    sample.durationNs / 1000000.0
                            )
                    );

                    writer.newLine();
                }
            }
        }
    }

    // Return a copy of recorded samples
    public List<EventSample> getSamples() {

        synchronized (samples) {

            return new ArrayList<EventSample>(samples);
        }
    }

    // Calculate percentile using Nearest Rank
    public static long percentileNearestRank(
            List<Long> values,
            double p) {

        if (values == null || values.isEmpty()) {
            return 0;
        }

        if (p < 0 || p > 1) {
            throw new IllegalArgumentException(
                    "Percentile must be between 0 and 1"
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

    // Print event performance report
    public void printReport() {

        List<Long> values = new ArrayList<Long>();

        long total = 0;

        List<EventSample> snapshot = getSamples();

        for (EventSample sample : snapshot) {

            values.add(sample.durationNs);
            total += sample.durationNs;
        }

        if (values.isEmpty()) {

            System.out.println(
                    "No EventQueue samples recorded."
            );

            return;
        }

        double average =
                total / (double) values.size();

        long min = Collections.min(values);
        long max = Collections.max(values);

        long p50 =
                percentileNearestRank(values, 0.50);

        long p95 =
                percentileNearestRank(values, 0.95);

        System.out.println();
        System.out.println("======================================");
        System.out.println("       EVENTQUEUE PERFORMANCE REPORT");
        System.out.println("======================================");

        System.out.println(
                "Total events: " + values.size()
        );

        System.out.printf(
                Locale.US,
                "Average: %.6f ms%n",
                average / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "P50: %.6f ms%n",
                p50 / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "P95: %.6f ms%n",
                p95 / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "Min: %.6f ms%n",
                min / 1000000.0
        );

        System.out.printf(
                Locale.US,
                "Max: %.6f ms%n",
                max / 1000000.0
        );

        System.out.println("======================================");
    }

    // Event sample model
    public static class EventSample {

        public final int sequence;
        public final String eventType;
        public final long durationNs;

        public EventSample(
                int sequence,
                String eventType,
                long durationNs) {

            this.sequence = sequence;
            this.eventType = eventType;
            this.durationNs = durationNs;
        }
    }

    // Install into AWT system event queue
    private static class ToolkitInstaller {

        private static void install(
                EventQueueMonitor monitor) {

            java.awt.Toolkit.getDefaultToolkit()
                    .getSystemEventQueue()
                    .push(monitor);
        }
    }
}
