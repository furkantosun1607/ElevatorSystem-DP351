package com.elevatorsim.elevator;

import com.elevatorsim.model.Direction;

/** Shared default behaviour for the concrete states. */
abstract class AbstractElevatorState implements ElevatorState {

    @Override
    public boolean addStop(Elevator elevator, int floor) {
        elevator.stops().add(floor);
        return true;
    }

    @Override
    public void enterMaintenance(Elevator elevator) {
        elevator.stops().clear();
        elevator.setDirection(Direction.IDLE);
        elevator.changeState(new MaintenanceState());
        elevator.mediator().elevatorOutOfService(elevator);
    }

    @Override
    public void exitMaintenance(Elevator elevator) {
        // Only meaningful in MaintenanceState.
    }

    /**
     * Decides what to do next once the elevator is free to move (LOOK algorithm):
     * open the doors if there is a stop here, keep going in the current direction
     * while there are stops ahead, otherwise reverse, otherwise become idle.
     */
    protected static void continueOrIdle(Elevator elevator) {
        if (openDoorsAtStop(elevator)) {
            return;
        }
        Direction next = elevator.nextDirection();
        elevator.setDirection(next);
        switch (next) {
            case UP -> elevator.changeState(new MovingUpState());
            case DOWN -> elevator.changeState(new MovingDownState());
            default -> {
                if (!(elevator.getState() instanceof IdleState)) {
                    elevator.changeState(new IdleState());
                }
            }
        }
    }

    protected static boolean openDoorsAtStop(Elevator elevator) {
        if (!elevator.stops().contains(elevator.getCurrentFloor())) {
            return false;
        }
        DoorsOpenState open = new DoorsOpenState();
        elevator.changeState(open);
        if (elevator.getState() == open) {
            elevator.arriveAtCurrentFloor();
        }
        return true;
    }

    @Override
    public String toString() {
        return name();
    }
}
