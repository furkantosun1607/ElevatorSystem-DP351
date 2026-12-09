package com.elevatorsim.observer;

import com.elevatorsim.elevator.DoorsOpenState;
import com.elevatorsim.elevator.Elevator;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * ConcreteObserver: the indicator panel above the elevator doors on one floor.
 * It keeps the position of every car (pushed to it by the elevators) and shows
 * the cars with doors open on this floor, or the closest car in service.
 */
public class FloorDisplay implements ElevatorObserver {
    private final int floor;
    private final Map<Integer, Integer> carFloors = new TreeMap<>();
    private final Map<Integer, String> carDirections = new TreeMap<>();
    private final Set<String> openCars = new TreeSet<>();

    public FloorDisplay(int floor) {
        this.floor = floor;
    }

    @Override
    public void onFloorChanged(Elevator e, int newFloor) {
        update(e);
    }

    @Override
    public void onStateChanged(Elevator e, String oldState, String newState) {
        update(e);
    }

    /** Registers the car's initial position before any event arrives. */
    public void track(Elevator e) {
        update(e);
    }

    private void update(Elevator e) {
        if (e.getCurrentFloor() == floor && e.getState() instanceof DoorsOpenState) {
            openCars.add(e.label());
        } else {
            openCars.remove(e.label());
        }
        if (e.isInService()) {
            carFloors.put(e.getId(), e.getCurrentFloor());
            carDirections.put(e.getId(), e.getDirection().symbol());
        } else {
            carFloors.remove(e.getId());
            carDirections.remove(e.getId());
        }
    }

    public String render() {
        if (!openCars.isEmpty()) {
            return String.join(", ", openCars) + " doors open";
        }
        return carFloors.entrySet().stream()
                .min(Map.Entry.<Integer, Integer>comparingByValue(
                        (a, b) -> Integer.compare(Math.abs(a - floor), Math.abs(b - floor))))
                .map(en -> "nearest E" + en.getKey() + " at " + en.getValue() + carDirections.get(en.getKey()))
                .orElse("no car in service");
    }

    public int getFloor() {
        return floor;
    }
}
