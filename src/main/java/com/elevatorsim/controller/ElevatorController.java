package com.elevatorsim.controller;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.model.HallCall;
import com.elevatorsim.model.SimulationClock;
import com.elevatorsim.observer.DispatchListener;
import com.elevatorsim.strategy.DispatchStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * MEDIATOR pattern – ConcreteMediator.
 * STRATEGY pattern – Context: delegates "which elevator?" to a {@link DispatchStrategy}.
 * OBSERVER pattern – Subject for {@link DispatchListener}s (hall call assigned / served).
 */
public class ElevatorController implements ElevatorMediator {

    /** A hall call that has been given to an elevator, with the tick it was made. */
    private record Assignment(Elevator elevator, long createdAt) { }

    private final SimulationClock clock;
    private final List<Elevator> elevators = new ArrayList<>();
    private final Map<HallCall, Assignment> assigned = new LinkedHashMap<>();
    private final Map<HallCall, Long> waiting = new LinkedHashMap<>();
    private final CopyOnWriteArrayList<DispatchListener> listeners = new CopyOnWriteArrayList<>();
    private DispatchStrategy strategy;

    public ElevatorController(DispatchStrategy strategy, SimulationClock clock) {
        this.strategy = Objects.requireNonNull(strategy);
        this.clock = Objects.requireNonNull(clock);
    }

    public void register(Elevator elevator) {
        elevators.add(elevator);
        elevator.setMediator(this);
    }

    public void addListener(DispatchListener listener) {
        listeners.addIfAbsent(Objects.requireNonNull(listener));
    }

    /** Swaps the dispatching algorithm at run time. */
    public void setStrategy(DispatchStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }

    public DispatchStrategy getStrategy() {
        return strategy;
    }

    // ----- Mediator messages -----

    @Override
    public boolean hallCall(int floor, Direction direction) {
        HallCall call = new HallCall(floor, direction);
        if (!elevators.isEmpty() && elevators.stream().noneMatch(e -> e.servesFloor(floor))) {
            throw new IllegalArgumentException("No elevator serves floor " + floor);
        }
        if (assigned.containsKey(call) || waiting.containsKey(call)) {
            return false; // button already lit
        }
        dispatch(call, clock.now());
        return true;
    }

    @Override
    public boolean carCall(int elevatorId, int floor) {
        return findElevator(elevatorId).addStop(floor);
    }

    @Override
    public void elevatorArrived(Elevator elevator, int floor) {
        Map<HallCall, Long> served = new LinkedHashMap<>();
        Iterator<Map.Entry<HallCall, Assignment>> it = assigned.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<HallCall, Assignment> entry = it.next();
            if (entry.getKey().floor() == floor && entry.getValue().elevator() == elevator) {
                it.remove();
                served.put(entry.getKey(), clock.now() - entry.getValue().createdAt());
            }
        }
        // Every call fulfilled by this door opening is removed before listeners can react.
        served.forEach((call, wait) -> listeners.forEach(l -> l.onHallCallServed(call, elevator, wait)));
    }

    @Override
    public void elevatorOutOfService(Elevator elevator) {
        // Move this elevator's hall calls back to the waiting queue and redistribute them.
        List<HallCall> displaced = new ArrayList<>();
        Iterator<Map.Entry<HallCall, Assignment>> it = assigned.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<HallCall, Assignment> entry = it.next();
            if (entry.getValue().elevator() == elevator) {
                it.remove();
                waiting.put(entry.getKey(), entry.getValue().createdAt());
                displaced.add(entry.getKey());
            }
        }
        dispatchWaiting();
        for (HallCall call : displaced) {
            if (waiting.containsKey(call)) {
                notifyQueued(call);
            }
        }
    }

    // ----- simulation -----

    /** One simulation tick: retry waiting calls, then move every elevator. */
    public void tick() {
        dispatchWaiting();
        for (Elevator e : elevators) {
            e.tick();
        }
    }

    private void dispatch(HallCall call, long createdAt) {
        List<Elevator> candidates = elevators.stream()
                .filter(e -> e.isInService() && e.servesFloor(call.floor())).toList();
        Optional<Elevator> chosen = candidates.isEmpty()
                ? Optional.empty()
                : strategy.selectElevator(call, candidates);
        if (chosen.isPresent()) {
            Elevator e = chosen.get();
            waiting.remove(call);
            Assignment assignment = new Assignment(e, createdAt);
            assigned.put(call, assignment);
            listeners.forEach(l -> l.onHallCallAssigned(call, e));
            if (assigned.get(call) == assignment) {
                e.addStop(call.floor());
            }
        } else if (waiting.putIfAbsent(call, createdAt) == null) {
            notifyQueued(call);
        }
    }

    private void notifyQueued(HallCall call) {
        listeners.forEach(l -> l.onHallCallQueued(call));
    }

    private void dispatchWaiting() {
        for (HallCall call : List.copyOf(waiting.keySet())) {
            Long createdAt = waiting.get(call);
            if (createdAt != null) {
                dispatch(call, createdAt);
            }
        }
    }

    public Elevator findElevator(int id) {
        return elevators.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No elevator E" + id));
    }

    public List<Elevator> getElevators() {
        return Collections.unmodifiableList(elevators);
    }

    public int pendingHallCalls() {
        return assigned.size() + waiting.size();
    }

    /** True when no elevator has work and no hall call is open. */
    public boolean isQuiet() {
        return pendingHallCalls() == 0
                && elevators.stream().allMatch(e -> e.isIdle() || !e.isInService());
    }
}
