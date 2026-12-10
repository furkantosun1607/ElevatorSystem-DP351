package com.elevatorsim.strategy;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.HallCall;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * ConcreteStrategy: spreads the load. Picks the car with the fewest pending stops,
 * breaking ties by distance.
 */
public class LeastBusyStrategy implements DispatchStrategy {

    @Override
    public Optional<Elevator> selectElevator(HallCall call, List<Elevator> candidates) {
        return candidates.stream().min(
                Comparator.comparingInt((Elevator e) -> e.getStops().size())
                        .thenComparingInt(e -> Routes.distance(e, call.floor())));
    }

    @Override
    public String name() {
        return "leastbusy";
    }
}
