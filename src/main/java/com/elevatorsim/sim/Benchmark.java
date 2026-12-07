package com.elevatorsim.sim;

import com.elevatorsim.building.Building;
import com.elevatorsim.model.Direction;
import com.elevatorsim.observer.StatsCollector;
import com.elevatorsim.strategy.DispatchStrategies;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Random;

/**
 * Runs the same random traffic with every dispatching strategy and compares the results.
 * This shows the benefit of the Strategy pattern: only the strategy object changes.
 */
public final class Benchmark {
    private Benchmark() { }

    public static String run(int floors, int elevators, int calls, long seed) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Benchmark: %d floors, %d elevators, %d hall calls, seed %d%n",
                floors, elevators, calls, seed));
        sb.append(String.format("%-10s %10s %10s %10s%n", "strategy", "avg wait", "max wait", "floors"));
        for (String name : DispatchStrategies.NAMES) {
            StatsCollector s = simulate(name, floors, elevators, calls, seed);
            sb.append(String.format("%-10s %10.2f %10d %10d%n",
                    name, s.getAverageWait(), s.getMaxWait(), s.getTotalFloorsTravelled()));
        }
        return sb.toString();
    }

    static StatsCollector simulate(String strategy, int floors, int elevators, int calls, long seed) {
        PrintStream silent = new PrintStream(OutputStream.nullOutputStream());
        Building b = new Building(floors, elevators, DispatchStrategies.byName(strategy, floors), silent);
        b.getLogger().setEnabled(false);
        Random rnd = new Random(seed);
        for (int i = 0; i < calls; i++) {
            int from = rnd.nextInt(floors);
            Direction dir = from == 0 ? Direction.UP
                    : from == floors - 1 ? Direction.DOWN
                    : rnd.nextBoolean() ? Direction.UP : Direction.DOWN;
            b.call(from, dir);
            int gap = rnd.nextInt(3); // 0-2 ticks between calls
            for (int t = 0; t < gap; t++) {
                b.tick();
            }
        }
        b.runUntilQuiet(10_000);
        return b.getStats();
    }
}
