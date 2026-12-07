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
import java.util.Set;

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
    private final List<DispatchListener> listeners = new ArrayList<>();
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
        listeners.add(listener);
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
    public void hallCall(int floor, Direction direction) {
        HallCall call = new HallCall(floor, direction);
        if (assigned.containsKey(call) || waiting.containsKey(call)) {
            return; // button already lit
        }
        dispatch(call, clock.now());
    }

    @Override
    public boolean carCall(int elevatorId, int floor) {
        return findElevator(elevatorId).addStop(floor);
    }

    @Override
    public void elevatorArrived(Elevator elevator, int floor) {
        Iterator<Map.Entry<HallCall, Assignment>> it = assigned.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<HallCall, Assignment> entry = it.next();
            if (entry.getKey().floor() == floor && entry.getValue().elevator() == elevator) {
                it.remove();
                long wait = clock.now() - entry.getValue().createdAt();
                listeners.forEach(l -> l.onHallCallServed(entry.getKey(), elevator, wait));
            }
        }
    }

    @Override
    public void elevatorOutOfService(Elevator elevator, Set<Integer> droppedStops) {
        // Move this elevator's hall calls back to the waiting queue and redistribute them.
        Iterator<Map.Entry<HallCall, Assignment>> it = assigned.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<HallCall, Assignment> entry = it.next();
            if (entry.getValue().elevator() == elevator) {
                it.remove();
                waiting.put(entry.getKey(), entry.getValue().createdAt());
            }
        }
        dispatchWaiting();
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
        List<Elevator> candidates = elevators.stream().filter(Elevator::isInService).toList();
        Optional<Elevator> chosen = candidates.isEmpty()
                ? Optional.empty()
                : strategy.selectElevator(call, candidates);
        if (chosen.isPresent()) {
            Elevator e = chosen.get();
            assigned.put(call, new Assignment(e, createdAt));
            listeners.forEach(l -> l.onHallCallAssigned(call, e));
            e.addStop(call.floor());
        } else {
            boolean isNew = !waiting.containsKey(call);
            waiting.put(call, createdAt);
            if (isNew) {
                listeners.forEach(l -> l.onHallCallQueued(call));
            }
        }
    }

    private void dispatchWaiting() {
        if (waiting.isEmpty()) {
            return;
        }
        Map<HallCall, Long> retry = new LinkedHashMap<>(waiting);
        waiting.clear();
        retry.forEach(this::dispatch);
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
