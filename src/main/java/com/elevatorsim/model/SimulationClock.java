package com.elevatorsim.model;

/** Discrete simulation time. An elevator can move at most one floor per tick. */
public class SimulationClock {
    private long now;

    public long now() {
        return now;
    }

    public void advance() {
        now++;
    }
}
