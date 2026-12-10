package com.elevatorsim.sim;

import com.elevatorsim.building.Building;
import com.elevatorsim.model.Direction;
import com.elevatorsim.observer.StatsCollector;
import com.elevatorsim.strategy.DispatchStrategies;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Random;

/**
 * Runs the same random traffic with every dispatching strategy and compares the results.
 * This shows the benefit of the Strategy pattern: only the strategy object changes.
 */
public final class Benchmark {
    private static final int DRAIN_TICK_LIMIT = 10_000;

    private record Result(StatsCollector stats, int merged, int pending, boolean complete) { }

    private Benchmark() { }

    public static String run(int floors, int elevators, int presses, long seed) {
        return run(floors, elevators, presses, seed, DRAIN_TICK_LIMIT);
    }

    static String run(int floors, int elevators, int presses, long seed, int drainTickLimit) {
        if (presses < 1) {
            throw new IllegalArgumentException("Benchmark press count must be positive");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT,
                "Benchmark: %d floors, %d elevators, %d button presses, seed %d (drain limit %d ticks)%n",
                floors, elevators, presses, seed, drainTickLimit));
        sb.append(String.format(Locale.ROOT, "%-10s %7s %7s %7s %10s %10s %8s %s%n",
                "strategy", "merged", "served", "pending", "avg wait", "max wait", "floors", "status"));
        for (String name : DispatchStrategies.NAMES) {
            Result result = simulate(name, floors, elevators, presses, seed, drainTickLimit);
            StatsCollector stats = result.stats();
            sb.append(String.format(Locale.ROOT, "%-10s %7d %7d %7d %10.2f %10d %8d %s%n",
                    name, result.merged(), stats.getServedCalls(), result.pending(),
                    stats.getAverageWait(), stats.getMaxWait(), stats.getTotalFloorsTravelled(),
                    result.complete() ? "complete" : "partial"));
        }
        return sb.toString();
    }

    private static Result simulate(String strategy, int floors, int elevators, int presses,
                                   long seed, int drainTickLimit) {
        try (PrintStream silent = new PrintStream(OutputStream.nullOutputStream())) {
            Building b = new Building(floors, elevators, DispatchStrategies.byName(strategy, floors), silent);
            b.getLogger().setEnabled(false);
            Random rnd = new Random(seed);
            int merged = 0;
            for (int i = 0; i < presses; i++) {
                int from = rnd.nextInt(floors);
                Direction dir = from == 0 ? Direction.UP
                        : from == floors - 1 ? Direction.DOWN
                        : rnd.nextBoolean() ? Direction.UP : Direction.DOWN;
                if (!b.call(from, dir)) {
                    merged++;
                }
                int gap = rnd.nextInt(3); // 0-2 ticks between presses
                for (int t = 0; t < gap; t++) {
                    b.tick();
                }
            }
            b.runUntilQuiet(drainTickLimit);
            return new Result(b.getStats(), merged, b.getController().pendingHallCalls(),
                    b.getController().isQuiet());
        }
    }
}
