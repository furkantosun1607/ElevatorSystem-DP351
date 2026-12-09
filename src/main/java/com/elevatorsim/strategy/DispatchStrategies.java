package com.elevatorsim.strategy;

import java.util.List;
import java.util.Locale;

/** Creates strategies by name for the command line. */
public final class DispatchStrategies {
    public static final List<String> NAMES = List.of("nearest", "leastbusy", "energy");

    private DispatchStrategies() { }

    public static DispatchStrategy byName(String name, int floorCount) {
        switch (name.trim().toLowerCase(Locale.ROOT)) {
            case "nearest": return new NearestCarStrategy(floorCount);
            case "leastbusy": return new LeastBusyStrategy();
            case "energy": return new EnergySavingStrategy();
            default: throw new IllegalArgumentException(
                    "Unknown strategy '" + name + "'. Choose one of " + NAMES);
        }
    }
}
