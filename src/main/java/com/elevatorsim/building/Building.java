package com.elevatorsim.building;

import com.elevatorsim.controller.ElevatorController;
import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.model.SimulationClock;
import com.elevatorsim.observer.ConsoleLogger;
import com.elevatorsim.observer.FloorDisplay;
import com.elevatorsim.observer.StatsCollector;
import com.elevatorsim.strategy.DispatchStrategy;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Wires the whole system together: floors 0..floorCount-1, the elevators,
 * the controller (mediator), the floor panels and the observers.
 */
public class Building {
    private final int floorCount;
    private final SimulationClock clock = new SimulationClock();
    private final ElevatorController controller;
    private final List<FloorPanel> panels = new ArrayList<>();
    private final List<FloorDisplay> displays = new ArrayList<>();
    private final StatsCollector stats = new StatsCollector();
    private final ConsoleLogger logger;

    public Building(int floorCount, int elevatorCount, DispatchStrategy strategy, PrintStream out) {
        if (floorCount < 2 || elevatorCount < 1) {
            throw new IllegalArgumentException("Need at least 2 floors and 1 elevator");
        }
        this.floorCount = floorCount;
        this.controller = new ElevatorController(strategy, clock);
        this.logger = new ConsoleLogger(out, clock);

        int top = floorCount - 1;
        for (int f = 0; f <= top; f++) {
            panels.add(new FloorPanel(f, top, controller));
            displays.add(new FloorDisplay(f));
        }
        for (int id = 1; id <= elevatorCount; id++) {
            Elevator e = new Elevator(id, 0, top, 0);
            controller.register(e);
            e.addObserver(logger);
            e.addObserver(stats);
            for (FloorDisplay d : displays) {
                e.addObserver(d);
                d.track(e);
            }
        }
        controller.addListener(logger);
        controller.addListener(stats);
    }

    /** Presses a hall button. Returns false when the press merges with a pending call. */
    public boolean call(int floor, Direction direction) {
        return panel(floor).press(direction);
    }

    /** Presses a cabin button inside an elevator. */
    public boolean selectFloor(int elevatorId, int floor) {
        return controller.findElevator(elevatorId).pressCabinButton(floor);
    }

    public void tick() {
        clock.advance();
        controller.tick();
    }

    /** Runs until everything is idle or maxTicks pass. Returns the ticks run. */
    public int runUntilQuiet(int maxTicks) {
        if (maxTicks < 0) {
            throw new IllegalArgumentException("Tick limit must be nonnegative");
        }
        int ticks = 0;
        while (!controller.isQuiet() && ticks < maxTicks) {
            tick();
            ticks++;
        }
        return ticks;
    }

    public FloorPanel panel(int floor) {
        if (floor < 0 || floor >= floorCount) {
            throw new IllegalArgumentException("Floor must be 0.." + (floorCount - 1));
        }
        return panels.get(floor);
    }

    /** ASCII picture of the shafts, top floor first, with each floor display on the right. */
    public String render() {
        List<Elevator> cars = controller.getElevators();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("t=%d  strategy=%s%n", clock.now(), controller.getStrategy().name()));
        sb.append("Floor ");
        cars.forEach(e -> sb.append(String.format("| %-3s", e.label())));
        sb.append("|  Floor display\n");
        for (int f = floorCount - 1; f >= 0; f--) {
            sb.append(String.format("%5d ", f));
            for (Elevator e : cars) {
                String cell = " ";
                if (e.getCurrentFloor() == f) {
                    cell = !e.isInService() ? "X"
                            : "DOORS_OPEN".equals(e.getState().name()) ? "O"
                            : e.getDirection().symbol();
                } else if (e.getStops().contains(f)) {
                    cell = "·";
                }
                sb.append(String.format("| %-3s", cell));
            }
            sb.append("|  ").append(displays.get(f).render()).append('\n');
        }
        cars.forEach(e -> sb.append("  ").append(e).append('\n'));
        return sb.toString();
    }

    public int getFloorCount() { return floorCount; }
    public ElevatorController getController() { return controller; }
    public StatsCollector getStats() { return stats; }
    public ConsoleLogger getLogger() { return logger; }
    public SimulationClock getClock() { return clock; }
}
