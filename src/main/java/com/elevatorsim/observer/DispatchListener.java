package com.elevatorsim.observer;

import com.elevatorsim.elevator.Elevator;
import com.elevatorsim.model.HallCall;

/** OBSERVER pattern – Observer interface for the controller's dispatching events. */
public interface DispatchListener {

    default void onHallCallAssigned(HallCall call, Elevator elevator) { }

    default void onHallCallQueued(HallCall call) { }

    default void onHallCallServed(HallCall call, Elevator elevator, long waitTicks) { }
}
