package com.elevatorsim.sim;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkTest {
    @Test
    void seededRunsReconcileAllPressesAcrossStrategies() {
        String report = Benchmark.run(10, 3, 60, 42);
        assertEquals(report, Benchmark.run(10, 3, 60, 42));
        assertTrue(report.contains("60 button presses"));
        assertTrue(report.contains("merged"));
        assertTrue(report.contains("pending"));
        assertTrue(report.contains("served"));
        int strategies = 0;
        for (String row : report.lines().skip(2).toList()) {
            String[] cells = row.trim().split("\\s+");
            int merged = Integer.parseInt(cells[1]);
            int served = Integer.parseInt(cells[2]);
            int pending = Integer.parseInt(cells[3]);
            assertEquals(60, merged + served + pending, row);
            assertEquals(0, pending);
            assertEquals("complete", cells[7]);
            strategies++;
        }
        assertEquals(3, strategies);
    }

    @Test
    void benchmarkRejectsNonpositivePressCounts() {
        assertThrows(IllegalArgumentException.class, () -> Benchmark.run(2, 1, 0, 42));
        assertThrows(IllegalArgumentException.class, () -> Benchmark.run(2, 1, -1, 42));
    }

    @Test
    void reportsPendingAndAlsoMarksUnfinishedDoorDwellAsPartial() {
        String pending = Benchmark.run(10, 3, 1, 1, 0);
        String dwelling = Benchmark.run(10, 3, 1, 0, 0);
        for (String row : pending.lines().skip(2).toList()) {
            String[] cells = row.trim().split("\\s+");
            assertEquals("0", cells[2], row);
            assertEquals("1", cells[3], row);
            assertEquals("partial", cells[7], row);
        }
        for (String row : dwelling.lines().skip(2).toList()) {
            String[] cells = row.trim().split("\\s+");
            assertEquals("1", cells[2], row);
            assertEquals("0", cells[3], row);
            assertEquals("partial", cells[7], row);
        }
    }
}
