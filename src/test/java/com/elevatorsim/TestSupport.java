package com.elevatorsim;

import com.elevatorsim.controller.ElevatorController;
import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.SimulationClock;
import com.elevatorsim.strategy.DispatchStrategy;

/** Builds small controller + elevator setups for tests. */
public final class TestSupport {
    private TestSupport() { }

    public static ElevatorController controller(DispatchStrategy strategy, Elevator... elevators) {
        ElevatorController c = new ElevatorController(strategy, new SimulationClock());
        for (Elevator e : elevators) {
            c.register(e);
        }
        return c;
    }

    public static void ticks(Elevator e, int n) {
        for (int i = 0; i < n; i++) {
            e.tick();
        }
    }
}
