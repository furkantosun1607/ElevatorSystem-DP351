package com.elevatorsim.elevator;

/**
 * STATE pattern – the State interface.
 * Every operation that behaves differently depending on what the elevator is
 * currently doing is delegated by {@link Elevator} (the Context) to its state.
 */
public interface ElevatorState {

    /** Advances the elevator by one simulation tick. */
    void onTick(Elevator elevator);

    /** Tries to add a target floor. Returns false if the state refuses it. */
    boolean addStop(Elevator elevator, int floor);

    /** Takes the elevator out of service. */
    void enterMaintenance(Elevator elevator);

    /** Puts the elevator back into service. */
    void exitMaintenance(Elevator elevator);

    /** Whether the dispatcher may assign new hall calls to this elevator. */
    default boolean isInService() {
        return true;
    }

    String name();
}
