package com.elevatorsim.observer;

import com.elevatorsim.elevator.Elevator;

/**
 * OBSERVER pattern – synchronous events on the simulation thread.
 * Observers may change their subscription or put the observed car into maintenance.
 * Maintenance can publish a nested state event before the original delivery finishes,
 * so event arguments describe the notification and the car exposes its current state.
 * Advance ticks, end maintenance and submit new requests outside these callbacks.
 */
public interface ElevatorObserver {

    default void onFloorChanged(Elevator elevator, int floor) { }

    default void onStateChanged(Elevator elevator, String oldState, String newState) { }
}
