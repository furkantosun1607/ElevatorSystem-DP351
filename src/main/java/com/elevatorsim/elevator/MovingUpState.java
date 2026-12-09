package com.elevatorsim.elevator;

import com.elevatorsim.model.Direction;

/** ConcreteState: travelling upwards one floor per tick. */
public class MovingUpState extends AbstractElevatorState {

    @Override
    public void onTick(Elevator elevator) {
        if (openDoorsAtStop(elevator)) {
            return;
        }
        elevator.moveOneFloor(Direction.UP);
        if (elevator.getState() != this) {
            return; // A floor observer may have taken the car out of service.
        }
        if (!openDoorsAtStop(elevator) && elevator.stops().higher(elevator.getCurrentFloor()) == null) {
            continueOrIdle(elevator);
        }
    }

    @Override
    public String name() {
        return "MOVING_UP";
    }
}
