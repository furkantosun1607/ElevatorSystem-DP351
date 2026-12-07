package com.elevatorsim.elevator;

import com.elevatorsim.model.Direction;

/** ConcreteState: travelling upwards one floor per tick. */
public class MovingUpState extends AbstractElevatorState {

    @Override
    public void onTick(Elevator elevator) {
        elevator.moveOneFloor(Direction.UP);
        if (elevator.stops().contains(elevator.getCurrentFloor())) {
            elevator.changeState(new DoorsOpenState());
            elevator.arriveAtCurrentFloor();
        } else if (elevator.stops().higher(elevator.getCurrentFloor()) == null) {
            continueOrIdle(elevator); // nothing left above (e.g. a stop was removed)
        }
    }

    @Override
    public String name() {
        return "MOVING_UP";
    }
}
