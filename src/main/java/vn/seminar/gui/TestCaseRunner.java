
package vn.seminar.gui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestCaseRunner {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(
            String testId,
            String description,
            boolean result) {

        if (result) {

            passed++;

            System.out.println(
                    "[PASS] " + testId + " - " + description
            );

        } else {

            failed++;

            System.out.println(
                    "[FAIL] " + testId + " - " + description
            );
        }
    }

    public static void main(String[] args) {

        passed = 0;
        failed = 0;

        System.out.println();
        System.out.println("==========================================");
        System.out.println(" SEMINAR 15 - AUTOMATED TEST CASES");
        System.out.println("==========================================");

        // TC01: Valid input
        check(
                "TC01",
                "Valid input",
                PerformanceDemo.isValidInput("Hello")
        );

        // TC02: Null input
        check(
                "TC02",
                "Null input",
                !PerformanceDemo.isValidInput(null)
        );

        // TC03: Empty input
        check(
                "TC03",
                "Empty input",
                !PerformanceDemo.isValidInput("")
        );

        // TC04: Blank input
        check(
                "TC04",
                "Blank input",
                !PerformanceDemo.isValidInput("   ")
        );

        // TC05: Long input
        StringBuilder longText = new StringBuilder();

        for (int i = 0; i < 10000; i++) {
            longText.append("A");
        }

        check(
                "TC05",
                "Long input",
                PerformanceDemo.isValidInput(
                        longText.toString()
                )
        );

        // TC06: P50 with one sample
        List<Long> oneSample =
                Arrays.asList(100L);

        check(
                "TC06",
                "P50 with one sample",
                PerformanceDemo.percentileNearestRank(
                        oneSample, 0.50
                ) == 100L
        );

        // TC07: P50 with multiple samples
        List<Long> multipleSamples =
                Arrays.asList(10L, 20L, 30L, 40L);

        check(
                "TC07",
                "P50 with multiple samples",
                PerformanceDemo.percentileNearestRank(
                        multipleSamples, 0.50
                ) == 20L
        );

        // TC08: P95 calculation
        List<Long> p95Samples =
                new ArrayList<Long>();

        for (long i = 1; i <= 20; i++) {
            p95Samples.add(i);
        }

        check(
                "TC08",
                "P95 calculation",
                PerformanceDemo.percentileNearestRank(
                        p95Samples, 0.95
                ) == 19L
        );

        // TC09: Empty list
        check(
                "TC09",
                "Empty percentile list",
                PerformanceDemo.percentileNearestRank(
                        new ArrayList<Long>(), 0.50
                ) == 0L
        );

        // Read CSV file
        Path csv = Paths.get("performance-results.csv");

        List<String> lines =
                new ArrayList<String>();

        boolean csvReadable = false;

        try {

            if (Files.exists(csv)) {
                lines = Files.readAllLines(csv);
                csvReadable = true;
            }

        } catch (Exception ex) {

            System.out.println(
                    "Cannot read CSV: " + ex.getMessage()
            );
        }

        // TC10: CSV structure
        boolean validHeader = false;
        boolean validRecords = false;

        if (csvReadable && lines.size() == 31) {

            validHeader = lines.get(0).equals(
                    "sequence,event_type,duration_ns,duration_ms"
            );

            validRecords = true;

            for (int i = 1; i < lines.size(); i++) {

                String[] columns = lines.get(i).split(",");

                if (columns.length != 4) {
                    validRecords = false;
                    break;
                }
            }
        }

        check(
                "TC10",
                "CSV header and 30 valid records",
                validHeader && validRecords
        );

        // Count SUBMIT and CLEAR
        int submitCount = 0;
        int clearCount = 0;

        if (csvReadable) {

            for (int i = 1; i < lines.size(); i++) {

                String[] columns = lines.get(i).split(",");

                if (columns.length >= 4) {

                    if (columns[1].equals("SUBMIT")) {
                        submitCount++;
                    }

                    if (columns[1].equals("CLEAR")) {
                        clearCount++;
                    }
                }
            }
        }

        // TC11: SUBMIT count
        check(
                "TC11",
                "15 SUBMIT records",
                submitCount == 15
        );

        // TC12: CLEAR count
        check(
                "TC12",
                "15 CLEAR records",
                clearCount == 15
        );

        // Final report
        int total = passed + failed;

        double passRate = total == 0
                ? 0
                : passed * 100.0 / total;

        System.out.println();
        System.out.println("==========================================");
        System.out.println("          AUTOMATED TEST SUMMARY");
        System.out.println("==========================================");

        System.out.println("Total test cases : " + total);
        System.out.println("Passed           : " + passed);
        System.out.println("Failed           : " + failed);

        System.out.printf(
                java.util.Locale.US,
                "Pass rate        : %.2f%%%n",
                passRate
        );

        System.out.println("------------------------------------------");

        if (failed == 0) {

            System.out.println("RESULT: ALL TESTS PASSED");

        } else {

            System.out.println("RESULT: SOME TESTS FAILED");
        }

        System.out.println("==========================================");

        System.out.println(
                "CSV location: " + csv.toAbsolutePath()
        );
    }
}
