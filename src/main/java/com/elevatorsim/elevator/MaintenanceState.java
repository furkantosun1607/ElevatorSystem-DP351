package com.elevatorsim.elevator;

/** ConcreteState: out of service. Ignores ticks and refuses new stops. */
public class MaintenanceState extends AbstractElevatorState {

    @Override
    public void onTick(Elevator elevator) {
        // Does not move while under maintenance.
    }

    @Override
    public boolean addStop(Elevator elevator, int floor) {
        return false;
    }

    @Override
    public void enterMaintenance(Elevator elevator) {
        // Already in maintenance.
    }

    @Override
    public void exitMaintenance(Elevator elevator) {
        elevator.changeState(new IdleState());
    }

    @Override
    public boolean isInService() {
        return false;
    }

    @Override
    public String name() {
        return "MAINTENANCE";
    }
}
