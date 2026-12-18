
package vn.seminar.gui;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class LoadTestRunner {

    public static class LoadResult {

        public int totalRequests;
        public int successfulRequests;
        public int failedRequests;

        public double averageMs;
        public double minMs;
        public double maxMs;

        public double p50Ms;
        public double p95Ms;
        public double p99Ms;

        public double throughput;

        public List<Double> responseTimes =
                new ArrayList<Double>();
    }

    public static LoadResult runTest(
            final int requestCount,
            int producerCount)
            throws InterruptedException {

        if (requestCount <= 0 || producerCount <= 0) {
            throw new IllegalArgumentException(
                    "Request count and producer count must be positive."
            );
        }

        final LoadResult result = new LoadResult();

        final List<Double> times =
                Collections.synchronizedList(
                        new ArrayList<Double>()
                );

        final AtomicInteger success =
                new AtomicInteger(0);

        final AtomicInteger failed =
                new AtomicInteger(0);

        final CountDownLatch ready =
                new CountDownLatch(producerCount);

        final CountDownLatch start =
                new CountDownLatch(1);

        final CountDownLatch completed =
                new CountDownLatch(requestCount);

        final int base = requestCount / producerCount;
        final int remainder = requestCount % producerCount;

        List<Thread> producers =
                new ArrayList<Thread>();

        for (int p = 0; p < producerCount; p++) {

            final int count =
                    base + (p < remainder ? 1 : 0);

            Thread producer = new Thread(() -> {

                ready.countDown();

                try {
                    start.await();

                    for (int i = 0; i < count; i++) {

                        final long submittedAt =
                                System.nanoTime();

                        SwingUtilities.invokeLater(() -> {

                            long startedAt =
                                    System.nanoTime();

                            try {

                                // Simulated GUI workload
                                double value = 0;

                                for (int j = 0; j < 10000; j++) {
                                    value += Math.sqrt(j);
                                }

                                long finishedAt =
                                        System.nanoTime();

                                double elapsedMs =
                                        (finishedAt - submittedAt)
                                        / 1000000.0;

                                times.add(elapsedMs);

                                success.incrementAndGet();

                            } catch (Exception ex) {

                                failed.incrementAndGet();

                            } finally {

                                completed.countDown();
                            }
                        });
                    }

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();
                }

            }, "LoadProducer-" + p);

            producers.add(producer);
            producer.start();
        }

        ready.await();

        long testStart = System.nanoTime();

        start.countDown();

        boolean finished =
                completed.await(120, TimeUnit.SECONDS);

        long testEnd = System.nanoTime();

        if (!finished) {

            throw new IllegalStateException(
                    "Load test timed out. Not all requests completed."
            );
        }

        result.totalRequests = requestCount;
        result.successfulRequests = success.get();
        result.failedRequests = failed.get();

        result.responseTimes.addAll(times);

        if (times.isEmpty()) {
            return result;
        }

        List<Double> sorted =
                new ArrayList<Double>(times);

        Collections.sort(sorted);

        double total = 0;

        for (Double value : sorted) {
            total += value;
        }

        result.averageMs = total / sorted.size();
        result.minMs = sorted.get(0);
        result.maxMs = sorted.get(sorted.size() - 1);

        result.p50Ms = percentile(sorted, 0.50);
        result.p95Ms = percentile(sorted, 0.95);
        result.p99Ms = percentile(sorted, 0.99);

        double elapsedSeconds =
                (testEnd - testStart) / 1000000000.0;

        result.throughput =
                elapsedSeconds > 0
                ? success.get() / elapsedSeconds
                : 0;

        return result;
    }

    private static double percentile(
            List<Double> sorted,
            double p) {

        int index =
                (int) Math.ceil(p * sorted.size()) - 1;

        index = Math.max(
                0,
                Math.min(index, sorted.size() - 1)
        );

        return sorted.get(index);
    }

    public static void printResult(
            int load,
            LoadResult result) {

        System.out.println();
        System.out.println(
                "========== LOAD TEST: " + load + " =========="
        );

        System.out.println(
                "Total requests: " + result.totalRequests
        );

        System.out.println(
                "Successful: " + result.successfulRequests
        );

        System.out.println(
                "Failed: " + result.failedRequests
        );

        System.out.printf(
                "Average: %.4f ms%n",
                result.averageMs
        );

        System.out.printf(
                "P50: %.4f ms%n",
                result.p50Ms
        );

        System.out.printf(
                "P95: %.4f ms%n",
                result.p95Ms
        );

        System.out.printf(
                "P99: %.4f ms%n",
                result.p99Ms
        );

        System.out.printf(
                "Min: %.4f ms%n",
                result.minMs
        );

        System.out.printf(
                "Max: %.4f ms%n",
                result.maxMs
        );

        System.out.printf(
                "Throughput: %.2f ops/sec%n",
                result.throughput
        );

        System.out.println(
                "========================================"
        );
    }
}
