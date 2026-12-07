package com.elevatorsim.controller;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;

import java.util.Set;

/**
 * MEDIATOR pattern – the Mediator interface.
 * Floor panels and elevators (the Colleagues) never reference each other;
 * they only send messages to the mediator, which coordinates them.
 */
public interface ElevatorMediator {

    /** A floor panel button was pressed. */
    void hallCall(int floor, Direction direction);

    /** A cabin button was pressed inside an elevator. Returns false if refused. */
    boolean carCall(int elevatorId, int floor);

    /** An elevator opened its doors at a floor. */
    void elevatorArrived(Elevator elevator, int floor);

    /** An elevator went out of service; its unfinished stops must be handed to others. */
    void elevatorOutOfService(Elevator elevator, Set<Integer> droppedStops);
}
