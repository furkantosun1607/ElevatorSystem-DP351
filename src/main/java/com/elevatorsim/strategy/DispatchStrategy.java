package com.elevatorsim.strategy;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.HallCall;

import java.util.List;
import java.util.Optional;

/**
 * STRATEGY pattern – the Strategy interface.
 * A dispatching algorithm chooses which in-service elevator answers a hall call.
 */
public interface DispatchStrategy {

    /** @param candidates in-service elevators, never empty */
    Optional<Elevator> selectElevator(HallCall call, List<Elevator> candidates);

    String name();
}
