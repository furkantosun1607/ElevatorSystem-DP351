package com.elevatorsim.elevator;

/** ConcreteState: parked with doors closed, waiting for work. */
public class IdleState extends AbstractElevatorState {

    @Override
    public void onTick(Elevator elevator) {
        if (!elevator.stops().isEmpty()) {
            continueOrIdle(elevator);
        }
    }

    @Override
    public String name() {
        return "IDLE";
    }
}
