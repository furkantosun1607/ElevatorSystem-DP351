package com.elevatorsim.elevator;

import com.elevatorsim.controller.ElevatorMediator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.observer.ElevatorObserver;

import java.util.Collections;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.TreeSet;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A single elevator car.
 * <ul>
 *   <li>STATE pattern: Context – delegates behaviour to {@link ElevatorState}.</li>
 *   <li>MEDIATOR pattern: Colleague – talks to other parts only through {@link ElevatorMediator}.</li>
 *   <li>OBSERVER pattern: Subject – notifies {@link ElevatorObserver}s of floor and state changes.</li>
 * </ul>
 */
public class Elevator {
    private final int id;
    private final int minFloor;
    private final int maxFloor;
    private final TreeSet<Integer> stops = new TreeSet<>();
    private final CopyOnWriteArrayList<ElevatorObserver> observers = new CopyOnWriteArrayList<>();

    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private ElevatorState state = new IdleState();
    private ElevatorMediator mediator;

    public Elevator(int id, int minFloor, int maxFloor, int startFloor) {
        if (minFloor >= maxFloor) {
            throw new IllegalArgumentException("minFloor must be below maxFloor");
        }
        this.id = id;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.currentFloor = requireValidFloor(startFloor);
    }

    // ----- public operations (delegated to the current state) -----

    public void tick() {
        state.onTick(this);
    }

    /** Adds a target floor. Returns false if the current state refuses it (e.g. maintenance). */
    public boolean addStop(int floor) {
        return state.addStop(this, requireValidFloor(floor));
    }

    public void enterMaintenance() {
        state.enterMaintenance(this);
    }

    public void exitMaintenance() {
        state.exitMaintenance(this);
    }

    /** A passenger inside the cabin presses a floor button; the request goes through the mediator. */
    public boolean pressCabinButton(int floor) {
        return mediator.carCall(id, floor);
    }

    // ----- Observer subject -----

    public void addObserver(ElevatorObserver observer) {
        observers.addIfAbsent(Objects.requireNonNull(observer));
    }

    public void removeObserver(ElevatorObserver observer) {
        observers.remove(observer);
    }

    // ----- used by the states -----

    void changeState(ElevatorState newState) {
        ElevatorState old = state;
        state = newState;
        for (ElevatorObserver o : observers) {
            o.onStateChanged(this, old.name(), newState.name());
        }
    }

    void moveOneFloor(Direction dir) {
        int next = currentFloor + (dir == Direction.UP ? 1 : -1);
        currentFloor = Math.max(minFloor, Math.min(maxFloor, next));
        for (ElevatorObserver o : observers) {
            o.onFloorChanged(this, currentFloor);
        }
    }

    void arriveAtCurrentFloor() {
        stops.remove(currentFloor);
        mediator.elevatorArrived(this, currentFloor);
    }

    void setDirection(Direction direction) {
        this.direction = direction;
    }

    NavigableSet<Integer> stops() {
        return stops;
    }

    ElevatorMediator mediator() {
        return mediator;
    }

    /** LOOK scheduling: keep the direction while there are stops ahead, otherwise turn around. */
    Direction nextDirection() {
        if (stops.isEmpty()) {
            return Direction.IDLE;
        }
        Integer above = stops.higher(currentFloor);
        Integer below = stops.lower(currentFloor);
        if (direction == Direction.UP && above != null) return Direction.UP;
        if (direction == Direction.DOWN && below != null) return Direction.DOWN;
        if (above == null) return Direction.DOWN;
        if (below == null) return Direction.UP;
        // Idle with stops on both sides: go towards the closer one.
        return (above - currentFloor) <= (currentFloor - below) ? Direction.UP : Direction.DOWN;
    }

    private int requireValidFloor(int floor) {
        if (!servesFloor(floor)) {
            throw new IllegalArgumentException(
                    "Floor " + floor + " is outside " + minFloor + ".." + maxFloor);
        }
        return floor;
    }

    // ----- getters -----

    public void setMediator(ElevatorMediator mediator) {
        this.mediator = mediator;
    }

    public int getId() {
        return id;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public boolean servesFloor(int floor) {
        return floor >= minFloor && floor <= maxFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public ElevatorState getState() {
        return state;
    }

    public boolean isInService() {
        return state.isInService();
    }

    public boolean isIdle() {
        return state instanceof IdleState && stops.isEmpty();
    }

    /** Read-only view of the target floors. */
    public NavigableSet<Integer> getStops() {
        return Collections.unmodifiableNavigableSet(stops);
    }

    public String label() {
        return "E" + id;
    }

    @Override
    public String toString() {
        return label() + " @" + currentFloor + " " + direction.symbol() + " " + state.name() + " stops=" + stops;
    }
}
