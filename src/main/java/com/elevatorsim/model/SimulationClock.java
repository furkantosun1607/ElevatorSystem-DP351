package com.elevatorsim.model;

/** Discrete simulation time. One tick = an elevator moves one floor. */
public class SimulationClock {
    private long now;

    public long now() {
        return now;
    }

    public void advance() {
        now++;
    }
}
