package com.elevatorsim.elevator;

import com.elevatorsim.model.Direction;

/** ConcreteState: travelling downwards one floor per tick. */
public class MovingDownState extends AbstractElevatorState {

    @Override
    public void onTick(Elevator elevator) {
        elevator.moveOneFloor(Direction.DOWN);
        if (elevator.stops().contains(elevator.getCurrentFloor())) {
            elevator.changeState(new DoorsOpenState());
            elevator.arriveAtCurrentFloor();
        } else if (elevator.stops().lower(elevator.getCurrentFloor()) == null) {
            continueOrIdle(elevator);
        }
    }

    @Override
    public String name() {
        return "MOVING_DOWN";
    }
}
