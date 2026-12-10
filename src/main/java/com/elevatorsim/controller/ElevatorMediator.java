package com.elevatorsim.controller;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.Direction;

/**
 * MEDIATOR pattern – the Mediator interface.
 * Floor panels and elevators (the Colleagues) never reference each other;
 * they only send messages to the mediator, which coordinates them.
 */
public interface ElevatorMediator {

    /** A floor button was pressed. Returns false if that button already has a pending call. */
    boolean hallCall(int floor, Direction direction);

    /** A cabin button was pressed inside an elevator. Returns false if refused. */
    boolean carCall(int elevatorId, int floor);

    /** An elevator opened its doors at a floor. */
    void elevatorArrived(Elevator elevator, int floor);

    /** Redistributes unfinished hall calls for an elevator that went out of service. */
    void elevatorOutOfService(Elevator elevator);
}
