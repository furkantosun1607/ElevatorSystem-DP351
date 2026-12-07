package com.elevatorsim.strategy;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;
import com.elevatorsim.model.HallCall;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * ConcreteStrategy: picks the car that can reach the floor soonest.
 * Idle cars and cars already heading that way cost their distance; cars moving
 * away pay a penalty because they must finish their trip and turn around.
 */
public class NearestCarStrategy implements DispatchStrategy {
    private final int wrongWayPenalty;

    public NearestCarStrategy(int floorCount) {
        this.wrongWayPenalty = floorCount;
    }

    @Override
    public Optional<Elevator> selectElevator(HallCall call, List<Elevator> candidates) {
        // Ties (e.g. several cars parked on the same floor) go to the car with less work.
        return candidates.stream().min(
                Comparator.comparingInt((Elevator e) -> cost(e, call))
                        .thenComparingInt(e -> e.getStops().size()));
    }

    int cost(Elevator e, HallCall call) {
        int d = Routes.distance(e, call.floor());
        if (e.getDirection() == Direction.IDLE || Routes.isOnTheWay(e, call)) {
            return d;
        }
        return d + wrongWayPenalty;
    }

    @Override
    public String name() {
        return "nearest";
    }
}
