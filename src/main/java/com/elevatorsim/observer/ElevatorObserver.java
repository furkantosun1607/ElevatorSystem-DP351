package com.elevatorsim.observer;

import com.elevatorsim.elevator.Elevator;

/** OBSERVER pattern – Observer interface for elevator events. */
public interface ElevatorObserver {

    default void onFloorChanged(Elevator elevator, int floor) { }

    default void onStateChanged(Elevator elevator, String oldState, String newState) { }
}
