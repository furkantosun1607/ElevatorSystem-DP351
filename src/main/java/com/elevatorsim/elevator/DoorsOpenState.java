package com.elevatorsim.elevator;

/** ConcreteState: stopped at a floor with the doors open for a few ticks. */
public class DoorsOpenState extends AbstractElevatorState {
    public static final int DOOR_OPEN_TICKS = 2;

    private int ticksRemaining = DOOR_OPEN_TICKS;

    @Override
    public void onTick(Elevator elevator) {
        ticksRemaining--;
        if (ticksRemaining <= 0) {
            continueOrIdle(elevator);
        }
    }

    @Override
    public boolean addStop(Elevator elevator, int floor) {
        if (floor == elevator.getCurrentFloor()) {
            // Someone pressed the button of the floor we are already on: keep the doors open.
            ticksRemaining = DOOR_OPEN_TICKS;
            elevator.stops().add(floor);
            elevator.arriveAtCurrentFloor();
            return true;
        }
        return super.addStop(elevator, floor);
    }

    @Override
    public String name() {
        return "DOORS_OPEN";
    }
}
