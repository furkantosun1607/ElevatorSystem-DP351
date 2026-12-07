package com.elevatorsim.strategy;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.HallCall;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * ConcreteStrategy: avoids waking parked cars.
 * 1) a car already passing the floor in the right direction,
 * 2) otherwise a car that is already busy (its trip is extended),
 * 3) only then the nearest idle car.
 * Passengers may wait longer, but fewer cars run, so fewer floors are travelled.
 */
public class EnergySavingStrategy implements DispatchStrategy {

    @Override
    public Optional<Elevator> selectElevator(HallCall call, List<Elevator> candidates) {
        Comparator<Elevator> byDistance = Comparator.comparingInt(e -> Routes.distance(e, call.floor()));

        Optional<Elevator> onTheWay = candidates.stream()
                .filter(e -> Routes.isOnTheWay(e, call))
                .min(byDistance);
        if (onTheWay.isPresent()) {
            return onTheWay;
        }
        Optional<Elevator> busy = candidates.stream()
                .filter(e -> !e.isIdle())
                .min(byDistance);
        if (busy.isPresent()) {
            return busy;
        }
        return candidates.stream().min(byDistance);
    }

    @Override
    public String name() {
        return "energy";
    }
}
