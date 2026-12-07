package com.elevatorsim.observer;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.HallCall;
import com.elevatorsim.model.SimulationClock;

import java.io.PrintStream;

/** ConcreteObserver: prints every event as a log line (can be switched off). */
public class ConsoleLogger implements ElevatorObserver, DispatchListener {
    private final PrintStream out;
    private final SimulationClock clock;
    private boolean enabled = true;

    public ConsoleLogger(PrintStream out, SimulationClock clock) {
        this.out = out;
        this.clock = clock;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    private void log(String message) {
        if (enabled) {
            out.printf("  [t=%3d] %s%n", clock.now(), message);
        }
    }

    @Override
    public void onFloorChanged(Elevator e, int floor) {
        log(e.label() + " passes floor " + floor + " " + e.getDirection().symbol());
    }

    @Override
    public void onStateChanged(Elevator e, String oldState, String newState) {
        log(e.label() + " " + oldState + " -> " + newState + " at floor " + e.getCurrentFloor());
    }

    @Override
    public void onHallCallAssigned(HallCall call, Elevator e) {
        log("Hall call " + call + " assigned to " + e.label());
    }

    @Override
    public void onHallCallQueued(HallCall call) {
        log("Hall call " + call + " queued (no elevator in service)");
    }

    @Override
    public void onHallCallServed(HallCall call, Elevator e, long waitTicks) {
        log("Hall call " + call + " served by " + e.label() + " after " + waitTicks + " ticks");
    }
}
